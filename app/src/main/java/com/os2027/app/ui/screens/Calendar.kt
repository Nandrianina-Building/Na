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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.components.*
import com.os2027.app.ui.theme.*
import com.os2027.app.ui.*
import com.os2027.app.util.D
import com.os2027.app.data.*
import kotlinx.coroutines.delay
import java.time.YearMonth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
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
import androidx.compose.ui.text.style.TextAlign
import com.os2027.app.data.EventEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.components.ToggleRow
import com.os2027.app.ui.theme.Os

@Composable
fun CalendarScreen(vm: AppViewModel) {
    val events by vm.events.collectAsState()
    val tasks by vm.tasks.collectAsState()
    var monthOffset by rememberSaveable { mutableStateOf(0) }
    val month = YearMonth.now().plusMonths(monthOffset.toLong())
    var selected by rememberSaveable { mutableStateOf(D.today()) }
    var edit by remember { mutableStateOf<EventEntity?>(null) }

    val eventDays = events.mapNotNull { it.day }.toSet()
    val taskDays = tasks.filter { !it.done }.mapNotNull { it.dueDay }.toSet()
    val dayEvents = events.filter { it.day == selected }.sortedBy { it.startMin ?: -1 }
    val dayTasks = tasks.filter { !it.done && it.dueDay == selected }
    val undated = events.filter { it.day == null }

    val side = Modifier.padding(horizontal = 16.dp)
    val dayCount = dayEvents.size + dayTasks.size

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                PageHeader("Agenda", D.monthTitle(month)) {
                    SquareIconButton(Icons.Rounded.ChevronLeft, "Mois précédent", { monthOffset -= 1 })
                    Spacer(Modifier.width(8.dp))
                    SquareIconButton(Icons.Rounded.ChevronRight, "Mois suivant", { monthOffset += 1 })
                }
            }
            item(key = "grid") {
                Reveal(0, side) {
                    OsCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${eventDays.count { D.date(it).let { d -> java.time.YearMonth.from(d) == month } }} événement(s) ce mois-ci",
                                style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, modifier = Modifier.weight(1f)
                            )
                            Text(
                                "Aujourd'hui", style = MaterialTheme.typography.labelLarge, color = Os.c.solid,
                                modifier = Modifier
                                    .pressable { monthOffset = 0; selected = D.today() }
                                    .clip(RoundedCornerShape(50)).background(Os.c.ink)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        MonthGrid(month, selected, eventDays, taskDays) { selected = it }
                    }
                }
            }
            item(key = "dayHeader") {
                Row(side.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(D.longDay(selected), style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
                    Tag(if (dayCount == 0) "Libre" else "$dayCount élément${if (dayCount > 1) "s" else ""}", strong = dayCount > 0)
                }
            }
            if (dayCount == 0) {
                item(key = "dayEmpty") {
                    Text(
                        "Rien de prévu ce jour-là. Touchez + pour ajouter un événement.",
                        style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, modifier = side
                    )
                }
            }
            items(dayEvents, key = { "e${it.id}" }) { e ->
                TimelineRow(e.startMin?.let { D.minutesToText(it) } ?: "Journée", filled = true, modifier = side) {
                    EventRow(e) { edit = e }
                }
            }
            items(dayTasks, key = { "t${it.id}" }) { t ->
                TimelineRow("Échéance", filled = false, modifier = side) {
                    OsCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.title, style = MaterialTheme.typography.titleSmall, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 2)
                            Tag("Tâche")
                        }
                    }
                }
            }
            if (undated.isNotEmpty()) {
                item(key = "undatedHeader") {
                    Text("À planifier, sans date", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = side.padding(top = 8.dp))
                }
                items(undated, key = { "u${it.id}" }) { e ->
                    Box(side) { EventRow(e) { edit = e } }
                }
            }
        }
        AddFab({ edit = EventEntity(title = "", day = selected) }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { e ->
        EventEditor(
            event = e,
            onSave = { vm.save(it); edit = null },
            onDelete = if (e.id != 0L) ({ vm.deleteEvent(e.id); edit = null }) else null,
            onDismiss = { edit = null }
        )
    }
}

@Composable
private fun EventRow(e: EventEntity, onClick: () -> Unit) {
    OsCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(e.title, style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 2)
                val meta = listOfNotNull(
                    if (e.startMin != null) D.minutesToText(e.startMin) else "Journée",
                    e.location.ifBlank { null }
                ).joinToString(" · ")
                Text(meta, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
            }
            if (e.planned || e.day == null) Tag(if (e.day == null) "Date inconnue" else "Prévisionnel", strong = e.day == null)
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    selected: Long,
    eventDays: Set<Long>,
    taskDays: Set<Long>,
    onPick: (Long) -> Unit
) {
    val offset = month.atDay(1).dayOfWeek.value - 1
    val total = month.lengthOfMonth()
    val rows = (offset + total + 6) / 7
    val today = D.today()
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            listOf("L", "M", "M", "J", "V", "S", "D").forEach {
                Text(
                    it, Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c - offset + 1
                    Box(Modifier.weight(1f).height(50.dp), contentAlignment = Alignment.Center) {
                        if (idx in 1..total) {
                            val day = month.atDay(idx).toEpochDay()
                            val sel = day == selected
                            val isToday = day == today
                            var m = Modifier.size(44.dp).clip(CircleShape).background(if (sel) Os.c.accent else Color.Transparent)
                            if (isToday && !sel) m = m.border(1.5.dp, Os.c.accent, CircleShape)
                            Column(
                                m.clickable { onPick(day) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    idx.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (sel) Os.c.onAccent else Os.c.ink
                                )
                                Row(Modifier.height(6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (day in eventDays) Dot(if (sel) Os.c.onAccent else Os.c.accent)
                                    if (day in taskDays) Dot(if (sel) Os.c.onAccent else Os.c.warn)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(Modifier.size(5.dp).clip(CircleShape).background(color))
}

@Composable
private fun EventEditor(
    event: EventEntity,
    onSave: (EventEntity) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(event.title) }
    var day by remember { mutableStateOf(event.day) }
    var planned by remember { mutableStateOf(event.planned) }
    var time by remember { mutableStateOf(D.minutesToText(event.startMin)) }
    var location by remember { mutableStateOf(event.location) }
    var notes by remember { mutableStateOf(event.notes) }
    val timeOk = time.isBlank() || D.parseTime(time) != null
    EditorSheet(
        title = if (event.id == 0L) "Nouvel événement" else "Modifier l'événement",
        onDismiss = onDismiss,
        saveEnabled = title.isNotBlank() && timeOk,
        onSave = {
            onSave(
                event.copy(
                    title = title.trim(), day = day, planned = planned && day != null,
                    startMin = D.parseTime(time), location = location.trim(), notes = notes.trim()
                )
            )
        },
        onDelete = onDelete
    ) {
        Field(title, { title = it }, "Titre")
        DateField("Date (laissez vide si inconnue)", day, { day = it })
        if (day != null) ToggleRow("Date prévisionnelle", planned, { planned = it }, "À confirmer plus tard")
        Field(time, { time = it }, "Heure (HH:mm, facultatif)", keyboard = androidx.compose.ui.text.input.KeyboardType.Number, capitalize = false)
        if (!timeOk) Text("Format attendu : 14:30", style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
        Field(location, { location = it }, "Lieu")
        Field(notes, { notes = it }, "Notes", singleLine = false, minLines = 2)
    }
}

@Composable
private fun TimelineRow(time: String, filled: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    Row(modifier.height(IntrinsicSize.Min)) {
        Text(
            time, style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft,
            modifier = Modifier.width(52.dp).padding(top = 18.dp), maxLines = 1
        )
        Column(Modifier.width(18.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.size(10.dp).clip(CircleShape).background(if (filled) Os.c.ink else Color.Transparent)
                    .border(2.dp, Os.c.ink, CircleShape)
            )
            Box(Modifier.width(2.dp).weight(1f).background(Os.c.line))
        }
        Box(Modifier.weight(1f).padding(start = 8.dp, bottom = 10.dp)) { content() }
    }
}
