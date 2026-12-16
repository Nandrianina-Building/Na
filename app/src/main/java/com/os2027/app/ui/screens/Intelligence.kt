package com.os2027.app.ui.screens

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
import com.os2027.app.ui.*
import com.os2027.app.util.D
import com.os2027.app.data.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import com.os2027.app.data.ItemEntity
import com.os2027.app.data.L
import com.os2027.app.data.computeBrief
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AppButton
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.GhostButton
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.moduleOf
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// ------------------------------------------------------------------ Briefing quotidien

@Composable
fun BriefingScreen(vm: AppViewModel, onBack: () -> Unit) {
    val tasks by vm.tasks.collectAsState()
    val events by vm.events.collectAsState()
    val goals by vm.goals.collectAsState()
    val items by vm.items.collectAsState()
    val docs by vm.docs.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val today = D.today()
    val lines = computeBrief(today, tasks, events, goals, items, docs, logs)
    val groups = lines.groupBy { it.kind }
    val urgent = lines.count { it.urgent }
    val side = Modifier.padding(horizontal = 16.dp)
    fun iconOf(kind: String) = when (kind) {
        "Tâche" -> Icons.Rounded.TaskAlt
        "Événement" -> Icons.Rounded.CalendarMonth
        "Anniversaire" -> Icons.Rounded.Cake
        "Garantie" -> Icons.Rounded.Inventory2
        "Relance" -> Icons.Rounded.Work
        "Voyage" -> Icons.Rounded.Flight
        "Santé" -> Icons.Rounded.Favorite
        "Document" -> Icons.Rounded.Description
        "Habitude" -> Icons.Rounded.Repeat
        "Objectif" -> Icons.Rounded.Flag
        else -> Icons.Rounded.Schedule
    }

    Column(Modifier.fillMaxSize()) {
        PageHeader("Briefing du jour", D.longDay(today), onBack)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hero") {
                Reveal(0, side) {
                    GlassCard {
                        Text("À votre programme", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(lines.size.toString(), style = MaterialTheme.typography.displayMedium, color = Os.c.ink)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (lines.size > 1) "points aujourd'hui" else "point aujourd'hui",
                                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft,
                                modifier = Modifier.padding(bottom = 7.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Tag(if (urgent == 0) "Rien d'urgent" else "$urgent urgent${if (urgent > 1) "s" else ""}", strong = urgent > 0)
                            Tag("${groups.size} catégorie${if (groups.size > 1) "s" else ""}")
                        }
                    }
                }
            }
            if (lines.isEmpty()) {
                item(key = "empty") {
                    EmptyState("Journée dégagée", "Aucune tâche, échéance ou rappel pour aujourd'hui.", Modifier.padding(top = 12.dp))
                }
            }
            groups.entries.forEachIndexed { gi, (kind, list) ->
                item(key = kind) {
                    Reveal(1 + gi, side) {
                        OsCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(kind, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
                                Tag("${list.size}")
                            }
                            Spacer(Modifier.height(6.dp))
                            list.forEachIndexed { i, l ->
                                if (i > 0) RowDivider()
                                ListRow(iconOf(kind), l.text) { if (l.urgent) Tag("Urgent", strong = true) }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Bilans (semaine, mois, année)

@Composable
fun ReviewScreen(vm: AppViewModel, onBack: () -> Unit, onOpen: (AppPage) -> Unit, onModule: (String) -> Unit) {
    val tasks by vm.tasks.collectAsState()
    val goals by vm.goals.collectAsState()
    val projects by vm.projects.collectAsState()
    val journal by vm.journal.collectAsState()
    val tx by vm.tx.collectAsState()
    val items by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val money = moneyFormatter()
    val fmt = LocalDateFmt.current
    var mode by rememberSaveable { mutableStateOf(0) }   // 0 semaine, 1 mois, 2 année
    var offset by rememberSaveable { mutableStateOf(0) }
    var writing by rememberSaveable { mutableStateOf(false) }

    val now = LocalDate.now()
    val start: LocalDate
    val end: LocalDate
    val label: String
    when (mode) {
        0 -> {
            val monday = now.minusDays((now.dayOfWeek.value - 1).toLong()).plusWeeks(offset.toLong())
            start = monday; end = monday.plusDays(6)
            label = "Semaine du " + D.fmt(start.toEpochDay(), fmt)
        }
        1 -> {
            val first = now.withDayOfMonth(1).plusMonths(offset.toLong())
            start = first; end = first.plusMonths(1).minusDays(1)
            label = D.monthTitle(java.time.YearMonth.from(first))
        }
        else -> {
            val y = now.year + offset
            start = LocalDate.of(y, 1, 1); end = LocalDate.of(y, 12, 31)
            label = "Année $y"
        }
    }
    val s0 = start.toEpochDay()
    val e0 = end.toEpochDay()
    val ms0 = start.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    val ms1 = end.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()

    val doneTasks = tasks.count { it.done && it.doneAt != null && it.doneAt in ms0 until ms1 }
    val doneGoals = goals.count { it.status == 1 && it.updatedAt in ms0 until ms1 }
    val droppedGoals = goals.count { it.status == 2 && it.updatedAt in ms0 until ms1 }
    val doneProjects = projects.count { it.status == 2 && it.updatedAt in ms0 until ms1 }
    val txIn = tx.filter { it.day in s0..e0 }
    val income = txIn.filter { it.type == 1 }.sumOf { it.amountCents }
    val expense = txIn.filter { it.type == 0 }.sumOf { it.amountCents }
    val entries = journal.filter { it.day in s0..e0 }
    val habitChecks = logs.count { it.day in s0..e0 }
    val studyHours = items.filter { it.module == "edu" && it.day != null && it.day in s0..e0 }.sumOf { it.amountCents ?: 0L } / 100.0
    val created = items.filter { it.module != "reviews" && it.createdAt in ms0 until ms1 }
        .groupBy { it.module }.map { (k, v) -> (moduleOf(k)?.title ?: k) to v.size }

    val side = Modifier.padding(horizontal = 16.dp)
    val mood = if (entries.isEmpty()) "—" else L.MOODS[Math.round(entries.map { it.mood }.average()).toInt().coerceIn(0, 4)]
    val tiles = listOf(
        "Objectifs atteints" to doneGoals.toString() + if (mode == 2) " (+$droppedGoals abandonnés)" else "",
        "Projets terminés" to doneProjects.toString(),
        "Habitudes cochées" to habitChecks.toString(),
        "Heures d'apprentissage" to if (studyHours % 1.0 == 0.0) studyHours.toInt().toString() else String.format(java.util.Locale.FRANCE, "%.1f", studyHours),
        "Entrées de journal" to entries.size.toString() + "  " + mood,
        "Revenus" to money(income),
        "Dépenses" to money(expense),
        "Solde" to (if (income - expense < 0) "−" else "") + money(kotlin.math.abs(income - expense))
    )

    Column(Modifier.fillMaxSize()) {
        PageHeader("Bilans", label, onBack) {
            SquareIconButton(Icons.Rounded.ChevronLeft, "Période précédente", { offset -= 1 })
            Spacer(Modifier.width(8.dp))
            SquareIconButton(Icons.Rounded.ChevronRight, "Période suivante", { offset += 1 })
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "tabs") {
                Box(side) { SegmentedTabs(listOf("Semaine", "Mois", "Année"), mode, { mode = it; offset = 0 }) }
            }
            item(key = "hero") {
                Reveal(0, side) {
                    GlassCard {
                        Text("Tâches terminées", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        Text(doneTasks.toString(), style = MaterialTheme.typography.displayMedium, color = Os.c.ink)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Tag(label)
                            Tag(if (offset == 0) "Période en cours" else if (offset < 0) "Passé" else "À venir")
                        }
                    }
                }
            }
            tiles.chunked(2).forEachIndexed { ri, row ->
                item(key = "row$ri") {
                    Reveal(1 + ri, side) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { (name, value) ->
                                OsCard(Modifier.weight(1f)) {
                                    Text(name, style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft, maxLines = 2, minLines = 2)
                                    Spacer(Modifier.height(6.dp))
                                    Text(value, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
            if (created.isNotEmpty()) {
                item(key = "created") {
                    Box(side) {
                        OsCard {
                            Text("Éléments ajoutés", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                            Spacer(Modifier.height(8.dp))
                            created.forEach { (name, n) -> Stat(name, n.toString()) }
                        }
                    }
                }
            }
            item(key = "write") {
                Box(side) { AppButton("Écrire mon bilan", { writing = true }, Modifier.fillMaxWidth()) }
            }
            item(key = "saved") {
                Box(side) { SecondaryButton("Voir mes bilans écrits", { onModule("reviews") }) }
            }
        }
    }

    if (writing) {
        var good by rememberSaveable { mutableStateOf("") }
        var hard by rememberSaveable { mutableStateOf("") }
        var next by rememberSaveable { mutableStateOf("") }
        EditorSheet(
            title = label,
            onDismiss = { writing = false },
            saveEnabled = good.isNotBlank() || hard.isNotBlank() || next.isNotBlank(),
            onSave = {
                val text = buildString {
                    if (good.isNotBlank()) appendLine("Points positifs : " + good.trim())
                    if (hard.isNotBlank()) appendLine("Difficultés : " + hard.trim())
                    if (next.isNotBlank()) appendLine("Priorités suivantes : " + next.trim())
                }.trim()
                vm.save(
                    ItemEntity(
                        module = "reviews", title = label, day = s0, notes = text,
                        category = when (mode) { 0 -> "Hebdomadaire"; 1 -> "Mensuel"; else -> "Annuel" }
                    )
                )
                writing = false
                vm.toast("Bilan enregistré")
            }
        ) {
            Field(good, { good = it }, "Points positifs", singleLine = false, minLines = 2)
            Field(hard, { hard = it }, "Difficultés", singleLine = false, minLines = 2)
            Field(next, { next = it }, "Priorités de la période suivante", singleLine = false, minLines = 2)
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
    }
}

// ------------------------------------------------------------------ Chronologie de vie

@Composable
fun TimelineScreen(vm: AppViewModel, onBack: () -> Unit) {
    val tasks by vm.tasks.collectAsState()
    val events by vm.events.collectAsState()
    val goals by vm.goals.collectAsState()
    val projects by vm.projects.collectAsState()
    val journal by vm.journal.collectAsState()
    val items by vm.items.collectAsState()
    val docs by vm.docs.collectAsState()
    var filter by rememberSaveable { mutableStateOf("") }
    val side = Modifier.padding(horizontal = 16.dp)

    val rows = buildList {
        tasks.filter { it.done && it.doneAt != null }.forEach { add(TimelineRowData(D.dayOf(it.doneAt ?: 0L), "Tâche", it.title)) }
        events.forEach { e -> e.day?.let { add(TimelineRowData(it, "Événement", e.title)) } }
        goals.filter { it.status == 1 }.forEach { add(TimelineRowData(D.dayOf(it.updatedAt), "Objectif atteint", it.title)) }
        projects.forEach { p ->
            p.startDay?.let { add(TimelineRowData(it, "Projet", p.name + " (début)")) }
            if (p.status == 2) add(TimelineRowData(D.dayOf(p.updatedAt), "Projet", p.name + " (terminé)"))
        }
        journal.forEach { add(TimelineRowData(it.day, "Journal", L.MOODS[it.mood.coerceIn(0, 4)] + " " + it.content.take(60))) }
        items.filter { it.module != "habits" && it.module != "reviews" }.forEach { i ->
            i.day?.let { add(TimelineRowData(it, moduleOf(i.module)?.title ?: "Autre", i.title)) }
        }
        docs.forEach { add(TimelineRowData(D.dayOf(it.createdAt), "Document", it.title)) }
    }.sortedByDescending { it.day }
    val kinds = rows.map { it.kind }.distinct()
    val shown = rows.filter { filter.isEmpty() || it.kind == filter }.take(400)

    Column(Modifier.fillMaxSize()) {
        PageHeader("Chronologie", "${rows.size} moment${if (rows.size > 1) "s" else ""} de votre parcours", onBack)
        if (kinds.size > 1) {
            ChipRow(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                Chip("Tout", filter.isEmpty(), { filter = "" })
                kinds.forEach { k -> Chip(k, filter == k, { filter = k }) }
            }
        }
        if (shown.isEmpty()) {
            EmptyState("Chronologie vide", "Terminez des tâches, écrivez dans le journal ou ajoutez des événements : tout apparaîtra ici.", Modifier.padding(top = 24.dp))
        } else {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
            ) {
                var last = ""
                shown.forEachIndexed { idx, r ->
                    val month = D.monthTitle(java.time.YearMonth.from(D.date(r.day)))
                    if (month != last) {
                        last = month
                        item(key = "m_$month") {
                            Text(month, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = side.padding(top = 12.dp, bottom = 8.dp))
                        }
                    }
                    item(key = "r_$idx") {
                        Row(side.height(IntrinsicSize.Min)) {
                            Column(Modifier.width(44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(D.dayOfMonth(r.day).toString(), style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                                Text(D.monthShort(r.day), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                            }
                            Column(Modifier.width(24.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.size(9.dp).clip(CircleShape).background(Os.c.ink))
                                Box(Modifier.width(2.dp).weight(1f).background(Os.c.line))
                            }
                            Box(Modifier.weight(1f).padding(bottom = 10.dp)) {
                                OsCard {
                                    Tag(r.kind)
                                    Spacer(Modifier.height(6.dp))
                                    Text(r.title, style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class TimelineRowData(val day: Long, val kind: String, val title: String)
