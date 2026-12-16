package com.os2027.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.components.*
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.os2027.app.data.GoalEntity
import com.os2027.app.data.L
import com.os2027.app.data.ProjectEntity
import com.os2027.app.data.TaskEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.CheckDot
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.PickerField
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D

@Composable
fun TaskRow(task: TaskEntity, tags: List<String>, onToggle: () -> Unit, onClick: () -> Unit) {
    val today = D.today()
    val fmt = LocalDateFmt.current
    val overdue = !task.done && task.dueDay != null && task.dueDay < today
    OsCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.width(4.dp).height(38.dp).clip(RoundedCornerShape(50))
                    .background(
                        when (task.priority) {
                            2 -> Os.c.ink
                            0 -> Os.c.line
                            else -> Os.c.inkSoft.copy(alpha = 0.45f)
                        }
                    )
            )
            Spacer(Modifier.width(12.dp))
            CheckDot(task.done, onToggle)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (task.done) Os.c.inkSoft else Os.c.ink,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                    maxLines = 2
                )
                val chips = buildList {
                    if (task.dueDay != null) add((if (overdue) "En retard · " else "") + D.rel(task.dueDay, fmt))
                    addAll(tags)
                }
                if (chips.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        chips.forEachIndexed { i, c -> Tag(c, strong = i == 0 && overdue) }
                    }
                }
            }
            if (task.priority == 2 && !task.done) {
                Spacer(Modifier.width(8.dp))
                Tag("Haute", strong = true)
            }
        }
    }
}

@Composable
fun TasksScreen(vm: AppViewModel) {
    val tasks by vm.tasks.collectAsState()
    val goals by vm.goals.collectAsState()
    val projects by vm.projects.collectAsState()
    var filter by rememberSaveable { mutableStateOf(0) }
    var dayFilter by rememberSaveable { mutableStateOf(-1L) }
    var weekOffset by rememberSaveable { mutableStateOf(0) }
    var edit by remember { mutableStateOf<TaskEntity?>(null) }
    var quick by rememberSaveable { mutableStateOf("") }
    val today = D.today()

    val projectName = projects.associate { it.id to it.name }
    val goalName = goals.associate { it.id to it.title }
    fun tagsOf(t: TaskEntity): List<String> =
        listOfNotNull(t.projectId?.let { projectName[it] }, t.goalId?.let { goalName[it] })

    val openCount = tasks.count { !it.done }
    val lateCount = tasks.count { !it.done && it.dueDay != null && it.dueDay < today }
    val doneToday = tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) == today }
    val done7 = tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) >= today - 6 }
    val dueNow = tasks.count { !it.done && it.dueDay != null && it.dueDay <= today }
    val dayProgress = if (doneToday + dueNow == 0) 0f else doneToday / (doneToday + dueNow).toFloat()
    val marked = tasks.filter { !it.done }.mapNotNull { it.dueDay }.toSet()

    val visible = tasks
        .filter {
            when (filter) {
                0 -> !it.done
                1 -> it.done
                else -> true
            }
        }
        .filter { dayFilter < 0 || it.dueDay == dayFilter }
    val sections: List<Pair<String, List<TaskEntity>>> = if (filter == 0 && dayFilter < 0) {
        listOf(
            "En retard" to visible.filter { it.dueDay != null && it.dueDay < today },
            "Aujourd'hui" to visible.filter { it.dueDay == today },
            "À venir" to visible.filter { it.dueDay != null && it.dueDay > today },
            "Sans échéance" to visible.filter { it.dueDay == null }
        ).filter { it.second.isNotEmpty() }
    } else if (filter == 1) {
        listOf("Terminées" to visible.sortedByDescending { it.doneAt ?: 0L })
    } else if (dayFilter >= 0) {
        listOf(D.longDay(dayFilter) to visible)
    } else {
        listOf("Toutes les tâches" to visible)
    }

    fun addQuick() {
        if (quick.isNotBlank()) {
            vm.addQuickTask(quick)
            quick = ""
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                PageHeader("Tâches", "$openCount à faire" + if (lateCount > 0) " · $lateCount en retard" else "") {
                    SquareIconButton(Icons.Rounded.Add, "Nouvelle tâche", { edit = TaskEntity(title = "") })
                }
            }
            item(key = "summary") {
                Reveal(0, Modifier.padding(horizontal = 16.dp)) {
                    OsCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProgressRing(dayProgress, 88.dp, stroke = 9.dp) {
                                Text("${(dayProgress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (doneToday + dueNow == 0) "Journée libre" else "$doneToday sur ${doneToday + dueNow} aujourd'hui",
                                    style = MaterialTheme.typography.titleMedium, color = Os.c.ink
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth()) {
                                    MiniStat("À faire", openCount.toString(), Modifier.weight(1f))
                                    MiniStat("En retard", lateCount.toString(), Modifier.weight(1f))
                                    MiniStat("Faites 7 j", done7.toString(), Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
            item(key = "week") {
                Reveal(1, Modifier.padding(horizontal = 16.dp)) {
                    WeekStrip(
                        selected = if (dayFilter < 0) null else dayFilter,
                        onSelect = { dayFilter = it ?: -1L },
                        marked = marked,
                        weekOffset = weekOffset,
                        onWeekChange = { weekOffset = it }
                    )
                }
            }
            item(key = "quick") {
                Reveal(2, Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = quick,
                        onValueChange = { quick = it },
                        placeholder = { Text("Ajouter une tâche rapidement") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { addQuick() }),
                        trailingIcon = {
                            IconButton(onClick = { addQuick() }) { Icon(Icons.Rounded.Add, "Ajouter", tint = Os.c.ink) }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Os.c.ink,
                            unfocusedBorderColor = Os.c.outline,
                            focusedContainerColor = Os.c.surface,
                            unfocusedContainerColor = Os.c.surface,
                            cursorColor = Os.c.ink,
                            focusedTextColor = Os.c.ink,
                            unfocusedTextColor = Os.c.ink
                        )
                    )
                }
            }
            item(key = "tabs") {
                Box(Modifier.padding(horizontal = 16.dp)) {
                    SegmentedTabs(listOf("À faire", "Terminées", "Toutes"), filter, { filter = it })
                }
            }
            if (visible.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        title = if (filter == 1) "Rien de terminé pour l'instant" else if (dayFilter >= 0) "Rien ce jour-là" else "Tout est à jour",
                        hint = if (filter == 1) "Faites glisser une tâche vers la droite pour la terminer." else "Ajoutez une tâche ci-dessus ou touchez +.",
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            } else {
                sections.forEach { (title, list) ->
                    item(key = "h_$title") {
                        Text(
                            title + "  ·  " + list.size,
                            style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft,
                            modifier = Modifier.padding(start = 22.dp, top = 6.dp)
                        )
                    }
                    items(list, key = { it.id }) { t ->
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            SwipeRow(
                                rightIcon = Icons.Rounded.Check, rightLabel = if (t.done) "Rouvrir" else "Terminer",
                                onSwipeRight = { vm.toggleTask(t) },
                                leftIcon = Icons.Rounded.Schedule, leftLabel = "Demain",
                                onSwipeLeft = { vm.save(t.copy(dueDay = today + 1)) }
                            ) {
                                TaskRow(t, tagsOf(t), { vm.toggleTask(t) }, { edit = t })
                            }
                        }
                    }
                }
            }
        }
        AddFab({ edit = TaskEntity(title = "") }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { t ->
        TaskEditor(
            task = t, goals = goals, projects = projects,
            onSave = { vm.save(it); edit = null },
            onDelete = if (t.id != 0L) ({ vm.deleteTask(t.id); edit = null }) else null,
            onDismiss = { edit = null }
        )
    }
}

@Composable
private fun TaskEditor(
    task: TaskEntity,
    goals: List<GoalEntity>,
    projects: List<ProjectEntity>,
    onSave: (TaskEntity) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(task.title) }
    var notes by remember { mutableStateOf(task.notes) }
    var priority by remember { mutableStateOf(task.priority) }
    var due by remember { mutableStateOf(task.dueDay) }
    var goalId by remember { mutableStateOf(task.goalId) }
    var projectId by remember { mutableStateOf(task.projectId) }
    EditorSheet(
        title = if (task.id == 0L) "Nouvelle tâche" else "Modifier la tâche",
        onDismiss = onDismiss,
        saveEnabled = title.isNotBlank(),
        onSave = {
            onSave(task.copy(title = title.trim(), notes = notes.trim(), priority = priority, dueDay = due, goalId = goalId, projectId = projectId))
        },
        onDelete = onDelete
    ) {
        Field(title, { title = it }, "Titre")
        Field(notes, { notes = it }, "Notes", singleLine = false, minLines = 2)
        ChipRow { L.PRIORITIES.forEachIndexed { i, p -> Chip("Priorité " + p.lowercase(), priority == i, { priority = i }) } }
        DateField("Échéance", due, { due = it })
        PickerField("Objectif lié", goals.map { it.id to it.title }, goalId) { goalId = it }
        PickerField("Projet lié", projects.map { it.id to it.name }, projectId) { projectId = it }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft, maxLines = 1)
    }
}
