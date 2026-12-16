package com.os2027.app.ui.screens

import androidx.compose.material.icons.Icons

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
import androidx.compose.ui.text.style.TextAlign
import com.os2027.app.data.HabitLogEntity
import com.os2027.app.data.ItemEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.CheckDot
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.theme.Os

/** Série en cours : jours consécutifs (habitude quotidienne) ou semaines consécutives (hebdomadaire). */
fun habitStreak(days: Set<Long>, weekly: Boolean, today: Long): Int {
    var streak = 0
    if (!weekly) {
        var d = if (today in days) today else today - 1
        while (d in days) { streak++; d-- }
    } else {
        fun weekOf(d: Long) = Math.floorDiv(d + 3, 7L)
        val weeks = days.map { weekOf(it) }.toSet()
        var w = if (weekOf(today) in weeks) weekOf(today) else weekOf(today) - 1
        while (w in weeks) { streak++; w-- }
    }
    return streak
}

fun habitRate(days: Set<Long>, weekly: Boolean, today: Long): Int {
    return if (!weekly) {
        val hit = (0 until 30).count { (today - it) in days }
        hit * 100 / 30
    } else {
        fun weekOf(d: Long) = Math.floorDiv(d + 3, 7L)
        val weeks = days.map { weekOf(it) }.toSet()
        val hit = (0 until 4).count { (weekOf(today) - it) in weeks }
        hit * 100 / 4
    }
}

@Composable
fun HabitsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val allItems by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    var edit by remember { mutableStateOf<ItemEntity?>(null) }
    val today = D.today()
    val habits = allItems.filter { it.module == "habits" }
    val byHabit = logs.groupBy { it.itemId }.mapValues { e -> e.value.map { it.day }.toSet() }

    val side = Modifier.padding(horizontal = 16.dp)
    val doneToday = habits.count { today in (byHabit[it.id] ?: emptySet()) }
    val best = habits.maxOfOrNull { habitStreak(byHabit[it.id] ?: emptySet(), it.category == "Hebdomadaire", today) } ?: 0
    val progress = if (habits.isEmpty()) 0f else doneToday / habits.size.toFloat()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                PageHeader("Habitudes", if (habits.isEmpty()) "Rien de suivi" else "$doneToday sur ${habits.size} faites aujourd'hui", onBack) {
                    SquareIconButton(Icons.Rounded.Add, "Nouvelle habitude", { edit = ItemEntity(module = "habits", title = "", category = "Quotidienne") })
                }
            }
            if (habits.isNotEmpty()) {
                item(key = "hero") {
                    Reveal(0, side) {
                        GlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ProgressRing(progress, 100.dp, stroke = 10.dp) {
                                    Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                                }
                                Spacer(Modifier.width(18.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Aujourd'hui", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                                    Text("$doneToday / ${habits.size}", style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
                                    Spacer(Modifier.height(8.dp))
                                    Tag(if (best > 0) "Meilleure série : $best" else "Pas encore de série", strong = best > 0)
                                }
                            }
                        }
                    }
                }
            } else {
                item(key = "empty") {
                    EmptyState(
                        "Aucune habitude",
                        "Choisissez un geste simple à répéter. La régularité compte plus que l'intensité.",
                        Modifier.padding(top = 12.dp), "Créer une habitude"
                    ) { edit = ItemEntity(module = "habits", title = "", category = "Quotidienne") }
                }
            }
            items(habits, key = { it.id }) { h ->
                val days = byHabit[h.id] ?: emptySet()
                val weekly = h.category == "Hebdomadaire"
                val streak = habitStreak(days, weekly, today)
                Box(side) {
                    OsCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CheckDot(today in days) { vm.toggleHabit(h.id, today, today in days) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f).pressable { edit = h }) {
                                Text(h.title, style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 2)
                                Text(
                                    (if (weekly) "Hebdomadaire" else "Quotidienne") + " · " + habitRate(days, weekly, today) + " % de réussite",
                                    style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                                )
                            }
                            if (streak > 0) Tag(streak.toString() + (if (weekly) " sem." else " j"), strong = true)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            (6 downTo 0).map { today - it }.forEach { d ->
                                val on = d in days
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(D.weekdayShort(d).take(1).uppercase(), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        Modifier.size(32.dp).pressable { vm.toggleHabit(h.id, d, on) }.clip(CircleShape)
                                            .background(if (on) Os.c.ink else Os.c.surfaceHigh)
                                            .border(1.dp, if (d == today) Os.c.ink else Os.c.line, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            D.dayOfMonth(d).toString(), style = MaterialTheme.typography.labelSmall,
                                            color = if (on) Os.c.solid else Os.c.ink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        AddFab({ edit = ItemEntity(module = "habits", title = "", category = "Quotidienne") }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { h ->
        var title by remember { mutableStateOf(h.title) }
        var category by remember { mutableStateOf(h.category.ifEmpty { "Quotidienne" }) }
        var notes by remember { mutableStateOf(h.notes) }
        EditorSheet(
            title = if (h.id == 0L) "Nouvelle habitude" else "Modifier l'habitude",
            onDismiss = { edit = null },
            saveEnabled = title.isNotBlank(),
            onSave = { vm.save(h.copy(title = title.trim(), category = category, notes = notes.trim())); edit = null },
            onDelete = if (h.id != 0L) ({ vm.deleteItem(h); edit = null }) else null
        ) {
            Field(title, { title = it }, "Habitude (ex. lire 20 minutes)")
            ChipRow {
                Chip("Quotidienne", category == "Quotidienne", { category = "Quotidienne" })
                Chip("Hebdomadaire", category == "Hebdomadaire", { category = "Hebdomadaire" })
            }
            Field(notes, { notes = it }, "Notes", singleLine = false, minLines = 2)
        }
    }
}
