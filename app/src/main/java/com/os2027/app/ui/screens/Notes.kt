package com.os2027.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import kotlinx.coroutines.launch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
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
import com.os2027.app.data.NoteEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.ToggleRow
import com.os2027.app.ui.theme.Os

@Composable
fun NotesScreen(vm: AppViewModel, onBack: () -> Unit) {
    val notes by vm.notes.collectAsState()
    var edit by remember { mutableStateOf<NoteEntity?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var archived by rememberSaveable { mutableStateOf(false) }
    val shown = notes.filter {
        it.archived == archived &&
            (query.isBlank() || it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true))
    }

    val side = Modifier.padding(horizontal = 16.dp)
    val left = shown.filterIndexed { i, _ -> i % 2 == 0 }
    val right = shown.filterIndexed { i, _ -> i % 2 == 1 }
    val activeCount = notes.count { !it.archived }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                PageHeader("Notes", "$activeCount note${if (activeCount > 1) "s" else ""}", onBack) {
                    SquareIconButton(Icons.Rounded.Add, "Nouvelle note", { edit = NoteEntity(title = "") })
                }
            }
            item(key = "search") {
                Box(side) { Field(query, { query = it }, "Rechercher dans les notes") }
            }
            item(key = "tabs") {
                Box(side) { SegmentedTabs(listOf("Actives", "Archivées"), if (archived) 1 else 0, { archived = it == 1 }) }
            }
            if (shown.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        if (archived) "Aucune note archivée" else "Aucune note",
                        if (query.isNotBlank()) "Essayez un autre mot." else "Idées, listes, références : tout ce qui ne rentre pas ailleurs."
                    )
                }
            } else {
                item(key = "grid") {
                    Row(side, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            left.forEach { n -> NoteCard(n) { edit = n } }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            right.forEach { n -> NoteCard(n) { edit = n } }
                        }
                    }
                }
            }
        }
        AddFab({ edit = NoteEntity(title = "") }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { n ->
        var title by remember { mutableStateOf(n.title) }
        var body by remember { mutableStateOf(n.body) }
        var pinned by remember { mutableStateOf(n.pinned) }
        var arch by remember { mutableStateOf(n.archived) }
        EditorSheet(
            title = if (n.id == 0L) "Nouvelle note" else "Modifier la note",
            onDismiss = { edit = null },
            saveEnabled = title.isNotBlank() || body.isNotBlank(),
            onSave = { vm.save(n.copy(title = title.trim(), body = body.trim(), pinned = pinned, archived = arch)); edit = null },
            onDelete = if (n.id != 0L) ({ vm.deleteNote(n.id); edit = null }) else null
        ) {
            Field(title, { title = it }, "Titre")
            Field(body, { body = it }, "Contenu", singleLine = false, minLines = 8)
            ToggleRow("Épingler en haut de la liste", pinned, { pinned = it })
            ToggleRow("Archiver", arch, { arch = it }, "Une note archivée n'apparaît plus dans la liste active")
        }
    }
}

@Composable
private fun NoteCard(n: NoteEntity, onClick: () -> Unit) {
    val dark = n.pinned
    val fg = if (dark) Os.c.solid else Os.c.ink
    val soft = if (dark) Os.c.solid.copy(alpha = 0.72f) else Os.c.inkSoft
    OsCard(onClick = onClick, container = if (dark) Os.c.ink else Os.c.surface, border = !dark) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                n.title.ifBlank { "Sans titre" }, style = MaterialTheme.typography.titleSmall, color = fg,
                modifier = Modifier.weight(1f), maxLines = 2
            )
            if (n.pinned) Icon(Icons.Rounded.PushPin, "Épinglée", tint = fg, modifier = Modifier.size(16.dp))
        }
        if (n.body.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(n.body, style = MaterialTheme.typography.bodySmall, color = soft, maxLines = 7)
        }
        Spacer(Modifier.height(10.dp))
        Text(D.rel(D.dayOf(n.updatedAt), "d MMM"), style = MaterialTheme.typography.labelSmall, color = soft)
    }
}
