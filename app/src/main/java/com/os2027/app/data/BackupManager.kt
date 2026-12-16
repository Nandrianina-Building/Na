package com.os2027.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.os2027.app.util.D
import com.os2027.app.util.Money
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Sauvegarde = un fichier .zip contenant :
 *  - manifest.txt   (version, date, somme de contrôle SHA-256 de la base)
 *  - os2027.db      (toute la base de données)
 *  - documents/...  (les fichiers importés)
 * La restauration vérifie la somme de contrôle avant de toucher aux données actuelles,
 * et conserve une copie de sécurité de la base précédente.
 */
object BackupManager {

    private fun sha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    fun create(ctx: Context, target: Uri) {
        val out = ctx.contentResolver.openOutputStream(target, "w")
            ?: throw IllegalStateException("Impossible d'écrire le fichier de sauvegarde")
        out.use { writeZip(ctx, it) }
    }

    /** Sauvegarde automatique : garde les 5 plus récentes dans le dossier de l'application. */
    fun createAuto(ctx: Context) {
        val dir = File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "backups")
        dir.mkdirs()
        val name = "auto-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + ".zip"
        File(dir, name).outputStream().use { writeZip(ctx, it) }
        dir.listFiles { f -> f.name.startsWith("auto-") }?.sortedByDescending { it.name }?.drop(5)?.forEach { it.delete() }
    }

    private fun writeZip(ctx: Context, os: java.io.OutputStream) {
        val db = AppDatabase.get(ctx)
        db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
        val dbFile = ctx.getDatabasePath(AppDatabase.NAME)
        val docs = File(ctx.filesDir, "documents").listFiles()?.filter { it.isFile } ?: emptyList()
        val manifest = buildString {
            appendLine("app=OS2027")
            appendLine("schema=${AppDatabase.SCHEMA}")
            appendLine("created=${System.currentTimeMillis()}")
            appendLine("documents=${docs.size}")
            appendLine("dbSha256=${sha256(dbFile)}")
        }
        ZipOutputStream(BufferedOutputStream(os)).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.txt"))
            zip.write(manifest.toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("os2027.db"))
            dbFile.inputStream().use { it.copyTo(zip) }
            zip.closeEntry()
            for (f in docs) {
                zip.putNextEntry(ZipEntry("documents/${f.name}"))
                f.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    /** Remplace les données actuelles par celles de la sauvegarde. L'application doit ensuite redémarrer. */
    fun restore(ctx: Context, source: Uri) {
        val tmp = File(ctx.cacheDir, "restore")
        tmp.deleteRecursively()
        tmp.mkdirs()
        val input = ctx.contentResolver.openInputStream(source)
            ?: throw IllegalStateException("Impossible de lire la sauvegarde")
        input.use { ins ->
            ZipInputStream(BufferedInputStream(ins)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val dest = File(tmp, entry.name)
                        if (!dest.canonicalPath.startsWith(tmp.canonicalPath + File.separator)) {
                            throw IllegalStateException("Archive invalide")
                        }
                        dest.parentFile?.mkdirs()
                        dest.outputStream().use { zip.copyTo(it) }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        }

        val manifestFile = File(tmp, "manifest.txt")
        val dbTmp = File(tmp, "os2027.db")
        if (!manifestFile.exists() || !dbTmp.exists()) {
            throw IllegalStateException("Ce fichier n'est pas une sauvegarde NahLife valide")
        }
        val m = manifestFile.readLines().mapNotNull { line ->
            val parts = line.split("=", limit = 2)
            if (parts.size == 2) parts[0] to parts[1] else null
        }.toMap()
        if (m["app"] != "OS2027") throw IllegalStateException("Ce fichier n'est pas une sauvegarde NahLife")
        if (m["schema"] != AppDatabase.SCHEMA.toString()) {
            throw IllegalStateException("Cette sauvegarde vient d'une autre version de l'application")
        }
        if (m["dbSha256"] != sha256(dbTmp)) {
            throw IllegalStateException("Sauvegarde corrompue : la somme de contrôle ne correspond pas")
        }
        val header = ByteArray(15)
        dbTmp.inputStream().use { it.read(header) }
        if (String(header) != "SQLite format 3") throw IllegalStateException("Base de données illisible")

        // Tout est vérifié : on peut remplacer les données.
        AppDatabase.close()
        val dbFile = ctx.getDatabasePath(AppDatabase.NAME)
        val safety = File(ctx.filesDir, "pre-restore")
        safety.deleteRecursively()
        safety.mkdirs()
        if (dbFile.exists()) dbFile.copyTo(File(safety, "os2027.db"), overwrite = true)
        File(dbFile.path + "-wal").delete()
        File(dbFile.path + "-shm").delete()
        dbTmp.copyTo(dbFile, overwrite = true)

        val docsDir = File(ctx.filesDir, "documents")
        docsDir.deleteRecursively()
        docsDir.mkdirs()
        File(tmp, "documents").listFiles()?.forEach { it.copyTo(File(docsDir, it.name), overwrite = true) }
        tmp.deleteRecursively()
    }

    fun restartApp(ctx: Context) {
        val intent = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            ctx.startActivity(intent)
        }
        Runtime.getRuntime().exit(0)
    }

    fun exportTransactionsCsv(ctx: Context, target: Uri, list: List<TxEntity>) {
        fun q(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
        val text = buildString {
            append('\uFEFF')
            appendLine("date;type;categorie;description;montant")
            for (t in list.sortedBy { it.day }) {
                appendLine(
                    listOf(
                        D.date(t.day).toString(),
                        if (t.type == 1) "revenu" else "depense",
                        q(t.category),
                        q(t.description),
                        Money.plain(t.amountCents)
                    ).joinToString(";")
                )
            }
        }
        val out = ctx.contentResolver.openOutputStream(target, "w")
            ?: throw IllegalStateException("Impossible d'écrire le fichier")
        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }
}
