package com.os2027.app.ui

import android.app.Application
import android.net.Uri
import android.os.SystemClock
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.os2027.app.MainActivity
import com.os2027.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class AppViewModel(private val app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private val store = SettingsStore(app)

    val settings = MutableStateFlow(store.load())
    val locked = MutableStateFlow(settings.value.pinHash.isNotEmpty())
    val messages = MutableSharedFlow<String>(extraBufferCapacity = 16)

    /** À activer avant d'ouvrir un sélecteur de fichier pour ne pas verrouiller au retour. */
    var externalLaunch = false
    private var backgroundedAt = 0L

    private fun <T> Flow<List<T>>.hot(): StateFlow<List<T>> =
        stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tasks = dao.observeTasks().hot()
    val events = dao.observeEvents().hot()
    val goals = dao.observeGoals().hot()
    val journal = dao.observeJournal().hot()
    val notes = dao.observeNotes().hot()
    val projects = dao.observeProjects().hot()
    val tx = dao.observeTx().hot()
    val docs = dao.observeDocs().hot()
    val items = dao.observeItems().hot()
    val habitLogs = dao.observeHabitLogs().hot()

    init {
        Scheduler.apply(app, settings.value)
    }

    fun toast(msg: String) {
        messages.tryEmit(msg)
    }

    fun update(block: (AppSettings) -> AppSettings) {
        val old = settings.value
        val next = block(old)
        store.save(next)
        settings.value = next
        if (old.reminders != next.reminders || old.reminderHour != next.reminderHour || old.autoBackupDays != next.autoBackupDays) {
            Scheduler.apply(app, next)
        }
    }

    private fun now() = System.currentTimeMillis()

    // ---------- Verrouillage ----------
    fun lock() {
        if (settings.value.pinHash.isNotEmpty()) locked.value = true
    }

    fun onBackgrounded() {
        backgroundedAt = SystemClock.elapsedRealtime()
    }

    fun onForegrounded() {
        if (externalLaunch) {
            externalLaunch = false
            return
        }
        val s = settings.value
        if (s.pinHash.isEmpty() || locked.value || s.lockAfterSec < 0) return
        if (SystemClock.elapsedRealtime() - backgroundedAt >= s.lockAfterSec * 1000L) locked.value = true
    }

    fun checkInactivity() {
        val s = settings.value
        if (s.pinHash.isEmpty() || locked.value || s.lockAfterSec <= 0) return
        if (SystemClock.elapsedRealtime() - MainActivity.lastInteraction > s.lockAfterSec * 1000L) locked.value = true
    }

    fun tryUnlock(pin: String): Boolean {
        val s = settings.value
        val ok = Pin.verify(pin, s.pinSalt, s.pinHash)
        if (ok) unlock()
        return ok
    }

    fun unlock() {
        MainActivity.lastInteraction = SystemClock.elapsedRealtime()
        locked.value = false
    }

    fun checkPin(pin: String): Boolean {
        val s = settings.value
        return Pin.verify(pin, s.pinSalt, s.pinHash)
    }

    fun setPin(pin: String) {
        val salt = Pin.newSalt()
        update { it.copy(pinSalt = salt, pinHash = Pin.hash(pin, salt), pinLength = pin.length) }
    }

    fun removePin() {
        update { it.copy(pinHash = "", pinSalt = "", biometric = false) }
        locked.value = false
    }

    // ---------- Tâches ----------
    fun save(t: TaskEntity) {
        viewModelScope.launch { dao.upsertTask(t.copy(updatedAt = now())) }
    }

    fun addQuickTask(title: String) {
        viewModelScope.launch { dao.upsertTask(TaskEntity(title = title.trim())) }
    }

    fun toggleTask(t: TaskEntity) {
        viewModelScope.launch {
            val d = !t.done
            dao.upsertTask(t.copy(done = d, doneAt = if (d) now() else null, updatedAt = now()))
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch { dao.deleteTask(id) }
    }

    // ---------- Événements ----------
    fun save(e: EventEntity) {
        viewModelScope.launch { dao.upsertEvent(e.copy(updatedAt = now())) }
    }

    fun deleteEvent(id: Long) {
        viewModelScope.launch { dao.deleteEvent(id) }
    }

    // ---------- Objectifs ----------
    fun save(g: GoalEntity) {
        viewModelScope.launch { dao.upsertGoal(g.copy(updatedAt = now())) }
    }

    fun deleteGoal(id: Long) {
        viewModelScope.launch {
            dao.clearTaskGoal(id)
            dao.deleteGoal(id)
        }
    }

    // ---------- Journal ----------
    fun save(j: JournalEntity) {
        viewModelScope.launch { dao.upsertJournal(j.copy(updatedAt = now())) }
    }

    fun deleteJournal(id: Long) {
        viewModelScope.launch { dao.deleteJournal(id) }
    }

    // ---------- Notes ----------
    fun save(n: NoteEntity) {
        viewModelScope.launch { dao.upsertNote(n.copy(updatedAt = now())) }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { dao.deleteNote(id) }
    }

    // ---------- Projets ----------
    fun save(p: ProjectEntity) {
        viewModelScope.launch { dao.upsertProject(p.copy(updatedAt = now())) }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            dao.clearTaskProject(id)
            dao.clearTxProject(id)
            dao.deleteProject(id)
        }
    }

    // ---------- Finances ----------
    fun save(t: TxEntity) {
        viewModelScope.launch { dao.upsertTx(t.copy(updatedAt = now())) }
    }

    fun deleteTx(id: Long) {
        viewModelScope.launch { dao.deleteTx(id) }
    }

    // ---------- Éléments génériques et habitudes ----------
    fun save(i: ItemEntity) {
        viewModelScope.launch { dao.upsertItem(i.copy(updatedAt = now())) }
    }

    fun deleteItem(i: ItemEntity) {
        viewModelScope.launch {
            if (i.module == "habits") dao.clearHabitLogs(i.id)
            dao.deleteItem(i.id)
        }
    }

    fun toggleHabit(itemId: Long, day: Long, currentlyDone: Boolean) {
        viewModelScope.launch {
            if (currentlyDone) dao.removeHabitLog(itemId, day) else dao.addHabitLog(HabitLogEntity(itemId, day))
        }
    }

    // ---------- Documents ----------
    fun save(d: DocEntity) {
        viewModelScope.launch { dao.upsertDoc(d.copy(updatedAt = now())) }
    }

    fun deleteDoc(d: DocEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            File(app.filesDir, "documents/${d.fileName}").delete()
            dao.deleteDoc(d.id)
        }
    }

    /** Copie le fichier choisi dans le stockage privé de l'application puis crée sa fiche. */
    fun importDocument(uri: Uri, onDone: (Long) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resolver = app.contentResolver
                var name = "document"
                var size = 0L
                resolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val ni = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (ni >= 0) name = c.getString(ni) ?: name
                        val si = c.getColumnIndex(OpenableColumns.SIZE)
                        if (si >= 0 && !c.isNull(si)) size = c.getLong(si)
                    }
                }
                val dir = File(app.filesDir, "documents")
                dir.mkdirs()
                val stored = "${System.currentTimeMillis()}_" + name.replace(Regex("[^A-Za-z0-9._-]"), "_")
                val out = File(dir, stored)
                val input = resolver.openInputStream(uri) ?: throw IllegalStateException("Fichier illisible")
                input.use { ins -> out.outputStream().use { ins.copyTo(it) } }
                val mime = resolver.getType(uri) ?: "application/octet-stream"
                val title = name.substringBeforeLast('.', name)
                val id = dao.upsertDoc(
                    DocEntity(
                        title = title, fileName = stored, originalName = name, mime = mime,
                        sizeBytes = if (size > 0) size else out.length()
                    )
                )
                withContext(Dispatchers.Main) { onDone(id) }
            } catch (e: Exception) {
                toast("Import impossible : ${e.message}")
            }
        }
    }

    // ---------- Recherche globale ----------
    suspend fun search(query: String): List<Hit> {
        val q = query.trim().replace("%", "").replace("_", "")
        if (q.isEmpty()) return emptyList()
        val like = "%$q%"
        return buildList {
            dao.searchTasks(like).forEach { add(Hit("Tâche", it.title, it.notes.take(90), tab = AppTab.Tasks)) }
            dao.searchEvents(like).forEach { add(Hit("Événement", it.title, it.location.ifEmpty { it.notes }.take(90), tab = AppTab.Calendar)) }
            dao.searchGoals(like).forEach { add(Hit("Objectif", it.title, it.description.take(90), page = AppPage.Goals)) }
            dao.searchProjects(like).forEach { add(Hit("Projet", it.name, it.description.take(90), page = AppPage.Projects)) }
            dao.searchNotes(like).forEach { add(Hit("Note", it.title, it.body.take(90), page = AppPage.Notes)) }
            dao.searchJournal(like).forEach { add(Hit("Journal", com.os2027.app.util.D.longDay(it.day), it.content.take(90), page = AppPage.Journal)) }
            dao.searchTx(like).forEach { add(Hit("Transaction", it.description.ifEmpty { it.category }, it.category, page = AppPage.Finance)) }
            dao.searchItems(like).forEach {
                val def = moduleOf(it.module)
                add(Hit(def?.title ?: "Élément", it.title, it.subtitle.ifEmpty { it.notes }.take(90), page = AppPage.Module, module = it.module))
            }
            dao.searchDocs(like).forEach { add(Hit("Document", it.title, it.category, page = AppPage.Documents)) }
        }
    }

    // ---------- Sauvegarde ----------
    fun createBackup(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                BackupManager.create(app, uri)
                toast("Sauvegarde créée")
            } catch (e: Exception) {
                toast("Échec de la sauvegarde : ${e.message}")
            }
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                BackupManager.restore(app, uri)
                withContext(Dispatchers.Main) { BackupManager.restartApp(app) }
            } catch (e: Exception) {
                toast("Restauration impossible : ${e.message}")
            }
        }
    }

    fun exportCsv(uri: Uri) {
        val list = tx.value
        viewModelScope.launch(Dispatchers.IO) {
            try {
                BackupManager.exportTransactionsCsv(app, uri, list)
                toast("Export CSV terminé")
            } catch (e: Exception) {
                toast("Export impossible : ${e.message}")
            }
        }
    }
}
