package com.os2027.app.ui.screens

import androidx.compose.material.icons.Icons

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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.os2027.app.data.JournalEntity
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.theme.Os

@Composable
fun JournalScreen(vm: AppViewModel, onBack: () -> Unit) {
    val entries by vm.journal.collectAsState()
    var edit by remember { mutableStateOf<JournalEntity?>(null) }
    val today = D.today()
    val todayEntry = entries.firstOrNull { it.day == today }

    val side = Modifier.padding(horizontal = 16.dp)
    val byDay = entries.groupBy { it.day }
    val week = (6 downTo 0).map { today - it }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                PageHeader("Journal", "${entries.size} entrée${if (entries.size > 1) "s" else ""}", onBack) {
                    SquareIconButton(Icons.Rounded.Add, "Nouvelle entrée", { edit = JournalEntity(day = today) })
                }
            }
            item(key = "week") {
                Reveal(0, side) {
                    OsCard {
                        Text("Cette semaine", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            week.forEach { d ->
                                val e = byDay[d]?.firstOrNull()
                                Column(
                                    Modifier.pressable { edit = e ?: JournalEntity(day = d) },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        D.weekdayShort(d).take(1).uppercase(), style = MaterialTheme.typography.labelSmall,
                                        color = if (d == today) Os.c.ink else Os.c.inkSoft
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        Modifier.size(38.dp).clip(CircleShape)
                                            .background(if (e != null) Os.c.surfaceHigh else Color.Transparent)
                                            .border(if (d == today) 2.dp else 1.dp, if (d == today) Os.c.ink else Os.c.line, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (e != null) Text(L.MOODS[e.mood.coerceIn(0, 4)], style = MaterialTheme.typography.titleMedium)
                                        else Text("+", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item(key = "today") {
                Reveal(1, side) {
                    GlassCard {
                        Text("Comment allez-vous aujourd'hui ?", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            L.MOODS.forEachIndexed { i, emoji ->
                                val selected = todayEntry?.mood == i
                                val bg by animateColorAsState(if (selected) Os.c.ink else Os.c.surface, tween(200), label = "mood")
                                Box(
                                    Modifier.size(52.dp).pressable {
                                        val base = todayEntry ?: JournalEntity(day = today)
                                        vm.save(base.copy(mood = i))
                                    }.clip(CircleShape).background(bg).border(1.dp, Os.c.outline, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { Text(emoji, style = MaterialTheme.typography.titleLarge) }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        AppButton(
                            if (todayEntry == null) "Écrire l'entrée du jour" else "Continuer l'entrée du jour",
                            { edit = todayEntry ?: JournalEntity(day = today) }, Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            if (entries.isEmpty()) {
                item(key = "empty") {
                    EmptyState("Votre journal est vide", "Quelques lignes par jour suffisent pour garder la trace de votre année.")
                }
            }
            items(entries, key = { it.id }) { e ->
                Row(side.height(IntrinsicSize.Min)) {
                    Column(Modifier.width(46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(D.dayOfMonth(e.day).toString(), style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                        Text(D.monthShort(e.day), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                    }
                    Box(Modifier.padding(horizontal = 10.dp).width(2.dp).fillMaxHeight().background(Os.c.line))
                    OsCard(Modifier.weight(1f), onClick = { edit = e }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(L.MOODS[e.mood.coerceIn(0, 4)], style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                D.longDay(e.day), style = MaterialTheme.typography.titleSmall, color = Os.c.ink,
                                modifier = Modifier.weight(1f), maxLines = 1
                            )
                        }
                        if (e.content.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(e.content, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, maxLines = 4)
                        }
                    }
                }
            }
        }
    }

    edit?.let { e ->
        var day by remember { mutableStateOf(e.day) }
        var mood by remember { mutableStateOf(e.mood) }
        var content by remember { mutableStateOf(e.content) }
        EditorSheet(
            title = if (e.id == 0L) "Nouvelle entrée" else "Modifier l'entrée",
            onDismiss = { edit = null },
            onSave = { vm.save(e.copy(day = day, mood = mood, content = content.trim())); edit = null },
            onDelete = if (e.id != 0L) ({ vm.deleteJournal(e.id); edit = null }) else null
        ) {
            DateField("Jour", day, { if (it != null) day = it }, allowClear = false)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                L.MOODS.forEachIndexed { i, emoji ->
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(if (mood == i) Os.c.accent.copy(alpha = 0.3f) else Os.c.surfaceHigh)
                            .clickable { mood = i },
                        contentAlignment = Alignment.Center
                    ) { Text(emoji, style = MaterialTheme.typography.headlineSmall) }
                }
            }
            Field(content, { content = it }, "Ce qui compte aujourd'hui", singleLine = false, minLines = 6)
        }
    }
}
