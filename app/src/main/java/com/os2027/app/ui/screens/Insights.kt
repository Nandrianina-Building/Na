package com.os2027.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.BarChart
import com.os2027.app.ui.components.Gauge
import com.os2027.app.ui.components.IconChip
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.PeriodPill
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.Reveal
import com.os2027.app.ui.components.SmoothLineChart
import com.os2027.app.ui.components.SquareIconButton
import com.os2027.app.ui.components.TickBars
import com.os2027.app.ui.components.TrendPill
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.components.pct
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.YearMonth

private fun rating(v: Int?): String = when {
    v == null -> "Pas de données"
    v >= 80 -> "Excellent"
    v >= 60 -> "Bon"
    v >= 40 -> "Moyen"
    else -> "À renforcer"
}

private val PERIODS = listOf("Cette semaine", "Ce mois", "Cette année")

/** Toutes les statistiques sont calculées à partir des données réelles saisies. */
@Composable
fun InsightsScreen(vm: AppViewModel) {
    val tasks by vm.tasks.collectAsState()
    val goals by vm.goals.collectAsState()
    val projects by vm.projects.collectAsState()
    val journal by vm.journal.collectAsState()
    val tx by vm.tx.collectAsState()
    val items by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val money = moneyFormatter()
    val today = D.today()
    var incPeriod by rememberSaveable { mutableStateOf(0) }
    var incPick by rememberSaveable { mutableStateOf(-1) }
    var expPeriod by rememberSaveable { mutableStateOf(1) }
    var expPick by rememberSaveable { mutableStateOf(-1) }

    // ----- Score de l'année : moyenne des indicateurs pour lesquels il existe des données -----
    val open = tasks.count { !it.done }
    val done30 = tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) >= today - 29 }
    val productivity: Int? = if (done30 + open == 0) null else done30 * 100 / (done30 + open)
    val habits = items.filter { it.module == "habits" }
    val byHabit = logs.groupBy { it.itemId }.mapValues { e -> e.value.map { it.day }.toSet() }
    val habitScore: Int? = if (habits.isEmpty()) null else
        habits.map { habitRate(byHabit[it.id] ?: emptySet(), it.category == "Hebdomadaire", today) }.average().toInt()
    val liveGoals = goals.filter { it.status != 2 }
    val goalScore: Int? = if (liveGoals.isEmpty()) null else liveGoals.map { it.progress }.average().toInt()
    val parts = listOfNotNull(productivity, habitScore, goalScore)
    val score: Int? = if (parts.isEmpty()) null else parts.average().toInt()

    val incB = buildBuckets(tx, incPeriod, today)
    val expB = buildBuckets(tx, expPeriod, today)
    val incIdx = if (incPick in incB.labels.indices) incPick else incB.labels.size - 1
    val expIdx = if (expPick in expB.labels.indices) expPick else expB.labels.size - 1
    val ym = YearMonth.now()
    val catSums = tx.filter { it.type == 0 && YearMonth.from(D.date(it.day)) == ym }
        .groupBy { it.category.ifBlank { "Sans catégorie" } }
        .map { it.key to it.value.sumOf { x -> x.amountCents } }
        .sortedByDescending { it.second }
        .take(5)

    Column(Modifier.fillMaxSize()) {
        PageHeader("Analyse", "Ce que racontent vos données")
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // ---- Mes revenus : histogramme « règle » ----
            item(key = "income") {
                Reveal(0) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Mes revenus", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
                            PeriodPill(PERIODS, incPeriod, { incPeriod = it; incPick = -1 })
                        }
                        Spacer(Modifier.height(10.dp))
                        val total = incB.inc.sum()
                        Text(money(total), style = MaterialTheme.typography.displaySmall, color = Os.c.ink, maxLines = 1)
                        val d = pct(total.toDouble(), incB.prevInc.toDouble())
                        if (d != null) TrendPill(d, "vs période précédente")
                        Spacer(Modifier.height(14.dp))
                        if (tx.none { it.type == 1 }) {
                            Text("Enregistrez vos revenus dans Finances pour les voir ici.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        } else {
                            TickBars(
                                values = incB.inc.map { it / 100f },
                                labels = incB.labels,
                                selected = incIdx,
                                onSelect = { incPick = it },
                                tooltip = { i -> money(incB.inc[i]) + "\n" + incB.tips[i] }
                            )
                        }
                    }
                }
            }
            // ---- Mes dépenses : courbes ----
            item(key = "expense") {
                Reveal(1) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Mes dépenses", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
                            PeriodPill(PERIODS, expPeriod, { expPeriod = it; expPick = -1 })
                        }
                        Spacer(Modifier.height(10.dp))
                        val total = expB.exp.sum()
                        Text("−" + money(total), style = MaterialTheme.typography.displaySmall, color = Os.c.ink, maxLines = 1)
                        val d = pct(total.toDouble(), expB.prevExp.toDouble())
                        if (d != null) TrendPill(d, "vs période précédente", goodWhenUp = false)
                        Spacer(Modifier.height(16.dp))
                        if (tx.isEmpty()) {
                            Text("Enregistrez des dépenses dans Finances : les courbes apparaîtront ici.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        } else {
                            SmoothLineChart(
                                series = listOf(expB.exp.map { it / 100f }, expB.inc.map { it / 100f }),
                                colors = listOf(Os.c.ink, Os.c.inkSoft),
                                xLabels = expB.labels,
                                selected = expIdx,
                                onSelect = { expPick = it },
                                tooltip = { i -> money(expB.exp[i]) + "\n" + expB.tips[i] }
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Os.c.ink))
                                Text("  Dépenses", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                                Spacer(Modifier.width(16.dp))
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Os.c.inkSoft))
                                Text("  Revenus", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                            }
                        }
                    }
                }
            }
            // ---- Catégories ----
            item(key = "categories") {
                Reveal(2) {
                    OsCard {
                        Text("Dépenses par catégorie", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                        Spacer(Modifier.height(12.dp))
                        if (catSums.isEmpty()) {
                            Text("Aucune dépense ce mois-ci.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                catSums.forEach { (name, sum) ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier.size(40.dp).clip(CircleShape).background(Os.c.surfaceHigh).border(1.dp, Os.c.line, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(name.take(1).uppercase(), style = MaterialTheme.typography.titleSmall, color = Os.c.ink)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(name, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 1)
                                        Text("−" + money(sum), style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // ---- Jauge ----
            item(key = "gauge") {
                Reveal(3) {
                    OsCard {
                        Text("Santé de l'année", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                        Gauge(
                            progress = (score ?: 0) / 100f,
                            color = Os.c.ink,
                            label = rating(score),
                            value = if (score == null) "—" else "$score/100"
                        )
                        Row(Modifier.fillMaxWidth()) {
                            Indicator(Icons.Rounded.TaskAlt, "Productivité", productivity, Modifier.weight(1f))
                            Indicator(Icons.Rounded.Repeat, "Habitudes", habitScore, Modifier.weight(1f))
                            Indicator(Icons.Rounded.Flag, "Objectifs", goalScore, Modifier.weight(1f))
                        }
                        if (score == null) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Terminez des tâches, suivez une habitude ou fixez un objectif pour calculer votre score.",
                                style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                            )
                        }
                    }
                }
            }
            // ---- Tâches faites / restantes ----
            item(key = "tasks30") {
                Reveal(4) {
                    val total = (done30 + open).coerceAtLeast(1)
                    OsCard {
                        Text("Tâches sur 30 jours", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                        Spacer(Modifier.height(14.dp))
                        BarLine("Terminées", done30.toString(), done30 / total.toFloat(), Os.c.ink)
                        Spacer(Modifier.height(14.dp))
                        BarLine("Restantes", open.toString(), open / total.toFloat(), Os.c.inkSoft)
                    }
                }
            }
            // ---- Rythme sur 7 jours ----
            item(key = "tasks7") {
                Reveal(5) {
                    val days = (6 downTo 0).map { today - it }
                    val counts = days.map { d -> tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) == d }.toFloat() }
                    OsCard {
                        Text("Tâches terminées sur 7 jours", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                        Spacer(Modifier.height(4.dp))
                        if (tasks.isEmpty()) {
                            Text("Ajoutez des tâches pour voir votre rythme.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        } else {
                            Text("${counts.sum().toInt()} cette semaine", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                            Spacer(Modifier.height(14.dp))
                            BarChart(listOf(counts), listOf(Os.c.ink), days.map { D.weekdayShort(it) })
                        }
                    }
                }
            }
            // ---- Objectifs & projets ----
            item(key = "goalsprojects") {
                Reveal(6) {
                    OsCard {
                        Text("Objectifs et projets", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                        Spacer(Modifier.height(10.dp))
                        if (goals.isEmpty() && projects.isEmpty()) {
                            Text("Créez un objectif ou un projet pour suivre vos avancées.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        } else {
                            Row(Modifier.fillMaxWidth()) {
                                Count(goals.count { it.status == 0 }, "objectifs en cours", Modifier.weight(1f))
                                Count(goals.count { it.status == 1 }, "atteints", Modifier.weight(1f))
                                Count(goals.count { it.status == 2 }, "abandonnés", Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth()) {
                                Count(projects.count { it.status == 1 }, "projets en cours", Modifier.weight(1f))
                                Count(projects.count { it.status == 2 }, "terminés", Modifier.weight(1f))
                                Count(projects.count { it.status == 3 }, "abandonnés", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            // ---- Humeur ----
            item(key = "mood") {
                Reveal(7) {
                    val recent = journal.filter { it.day >= today - 29 }
                    OsCard {
                        Text("Humeur sur 30 jours", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                        Spacer(Modifier.height(8.dp))
                        if (recent.isEmpty()) {
                            Text("Écrivez dans le journal pour suivre votre humeur.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        } else {
                            val avg = recent.map { it.mood }.average()
                            val idx = Math.round(avg).toInt().coerceIn(0, 4)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(L.MOODS[idx], style = MaterialTheme.typography.displaySmall)
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text(L.MOOD_NAMES[idx], style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                                    Text(
                                        "${recent.size} entrée${if (recent.size > 1) "s" else ""} dans le journal",
                                        style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                                    )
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
private fun Indicator(icon: androidx.compose.ui.graphics.vector.ImageVector, name: String, value: Int?, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        IconChip(icon)
        Spacer(Modifier.height(6.dp))
        Text(name, style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft, textAlign = TextAlign.Center)
        Text(rating(value), style = MaterialTheme.typography.labelLarge, color = Os.c.ink, textAlign = TextAlign.Center)
    }
}

@Composable
private fun BarLine(label: String, value: String, progress: Float, color: Color) {
    Column {
        Row {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.titleSmall, color = Os.c.ink)
        }
        Spacer(Modifier.height(6.dp))
        ProgressBar(progress, color = color, height = 12.dp)
    }
}

@Composable
private fun Count(value: Int, label: String, modifier: Modifier) {
    Column(modifier) {
        Text(value.toString(), style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
    }
}
