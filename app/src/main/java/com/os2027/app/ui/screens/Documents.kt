package com.os2027.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.components.*
import com.os2027.app.ui.theme.*
import com.os2027.app.util.D
import com.os2027.app.data.*
import java.time.YearMonth

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.os2027.app.data.DocEntity
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import java.io.File

fun openDocument(ctx: Context, d: DocEntity) {
    val f = File(ctx.filesDir, "documents/${d.fileName}")
    if (!f.exists()) {
        Toast.makeText(ctx, "Le fichier est introuvable", Toast.LENGTH_LONG).show()
        return
    }
    try {
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", f)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, d.mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        ctx.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(ctx, "Aucune application ne peut ouvrir ce fichier", Toast.LENGTH_LONG).show()
    }
}

private fun sizeText(b: Long): String = when {
    b >= 1_048_576 -> String.format(java.util.Locale.FRANCE, "%.1f Mo", b / 1_048_576.0)
    b >= 1024 -> "${b / 1024} Ko"
    else -> "$b o"
}

@Composable
fun DocumentsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val docs by vm.docs.collectAsState()
    val ctx = LocalContext.current
    val fmt = LocalDateFmt.current
    var filter by rememberSaveable { mutableStateOf("") }
    var editId by remember { mutableStateOf<Long?>(null) }
    val editing = docs.firstOrNull { it.id == editId }
    val today = D.today()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            vm.importDocument(uri) { id -> editId = id }
        }
    }
    val categories = docs.map { it.category }.distinct()
    val shown = docs.filter { filter.isEmpty() || it.category == filter }

    val side = Modifier.padding(horizontal = 16.dp)
    val soon = docs.count { it.expiryDay != null && it.expiryDay <= today + 30 }
    val pick = {
        vm.externalLaunch = true
        picker.launch(arrayOf("*/*"))
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                PageHeader("Documents", "${docs.size} fichier${if (docs.size > 1) "s" else ""} · privés, sur ce téléphone", onBack) {
                    SquareIconButton(Icons.Rounded.Add, "Importer un document", pick)
                }
            }
            if (docs.isNotEmpty()) {
                item(key = "summary") {
                    Reveal(0, side) {
                        OsCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBubble(Icons.Rounded.Description, size = 48.dp)
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("${docs.size} document${if (docs.size > 1) "s" else ""}", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                                    Text(
                                        if (soon == 0) "Aucune échéance proche" else "$soon expire${if (soon > 1) "nt" else ""} dans 30 jours ou moins",
                                        style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                                    )
                                }
                                if (soon > 0) Tag("$soon", strong = true)
                            }
                        }
                    }
                }
            }
            if (categories.size > 1) {
                item(key = "chips") {
                    ChipRow(Modifier.padding(horizontal = 16.dp)) {
                        Chip("Tous", filter.isEmpty(), { filter = "" })
                        categories.forEach { c -> Chip(c, filter == c, { filter = c }) }
                    }
                }
            }
            if (shown.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        "Aucun document",
                        "Importez vos pièces importantes (PDF, photos, scans). Elles restent privées, dans l'application.",
                        Modifier.padding(top = 12.dp), "Importer un document"
                    ) { pick() }
                }
            } else {
                items(shown.chunked(2), key = { row -> row.first().id }) { row ->
                    Row(side, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { d ->
                            val mime = d.mime.lowercase()
                            val icon = when {
                                mime.contains("pdf") -> Icons.Rounded.PictureAsPdf
                                mime.startsWith("image") -> Icons.Rounded.Image
                                else -> Icons.Rounded.Description
                            }
                            val exp = d.expiryDay
                            OsCard(Modifier.weight(1f), onClick = { openDocument(ctx, d) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconBubble(icon, size = 40.dp)
                                    Spacer(Modifier.weight(1f))
                                    Box(
                                        Modifier.size(32.dp).pressable { editId = d.id }.clip(CircleShape).background(Os.c.surfaceHigh),
                                        contentAlignment = Alignment.Center
                                    ) { Icon(Icons.Rounded.Edit, "Modifier la fiche", tint = Os.c.ink, modifier = Modifier.size(16.dp)) }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(d.title, style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 2, minLines = 2)
                                Spacer(Modifier.height(6.dp))
                                Text(sizeText(d.sizeBytes), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                                Spacer(Modifier.height(8.dp))
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Tag(d.category)
                                    if (exp != null) {
                                        val left = exp - today
                                        when {
                                            left < 0 -> Tag("Expiré", strong = true)
                                            left <= 30 -> Tag("${left} j", strong = true)
                                            else -> Tag("→ " + D.fmt(exp, fmt))
                                        }
                                    }
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        AddFab({ pick() }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    editing?.let { d ->
        var title by remember(d.id) { mutableStateOf(d.title) }
        var category by remember(d.id) { mutableStateOf(d.category) }
        var tags by remember(d.id) { mutableStateOf(d.tags) }
        var expiry by remember(d.id) { mutableStateOf(d.expiryDay) }
        var note by remember(d.id) { mutableStateOf(d.note) }
        EditorSheet(
            title = "Fiche du document",
            onDismiss = { editId = null },
            saveEnabled = title.isNotBlank(),
            onSave = {
                vm.save(d.copy(title = title.trim(), category = category, tags = tags.trim(), expiryDay = expiry, note = note.trim()))
                editId = null
            },
            onDelete = { vm.deleteDoc(d); editId = null }
        ) {
            Field(title, { title = it }, "Titre")
            ChipRow { L.DOC_CATEGORIES.forEach { c -> Chip(c, category == c, { category = c }) } }
            Field(tags, { tags = it }, "Mots-clés (séparés par des virgules)")
            DateField("Date d'expiration", expiry, { expiry = it })
            Field(note, { note = it }, "Note", singleLine = false, minLines = 2)
            Text(d.originalName, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
    }
}
