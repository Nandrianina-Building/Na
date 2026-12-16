@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.os2027.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.input.KeyboardType
import com.os2027.app.data.HabitLogEntity
import com.os2027.app.data.ItemEntity
import com.os2027.app.data.NoteEntity
import com.os2027.app.data.TxEntity
import com.os2027.app.ui.components.*
import com.os2027.app.util.Money
import androidx.compose.material.icons.rounded.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.os2027.app.data.EventEntity
import com.os2027.app.data.GoalEntity
import com.os2027.app.data.JournalEntity
import com.os2027.app.data.L
import com.os2027.app.data.TaskEntity
import com.os2027.app.data.computeBrief
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppTab
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.HUB_MODULES
import com.os2027.app.ui.WIDGETS
import com.os2027.app.ui.components.AppButton
import com.os2027.app.ui.components.CheckDot
import com.os2027.app.ui.components.CircleAction
import com.os2027.app.ui.components.GlassCard
import com.os2027.app.ui.components.IconChip
import com.os2027.app.ui.components.NLogo
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PeriodPill
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.Reveal
import com.os2027.app.ui.components.SheetPanel
import com.os2027.app.ui.components.SmoothLineChart
import com.os2027.app.ui.components.SquareIconButton
import com.os2027.app.ui.components.StatCard
import com.os2027.app.ui.components.StripedBar
import com.os2027.app.ui.components.TrendPill
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.components.pct
import com.os2027.app.ui.components.pressable
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpen: (AppPage) -> Unit,
    onTab: (AppTab) -> Unit,
    onModule: (String) -> Unit
) {
    val s by vm.settings.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val events by vm.events.collectAsState()
    val goals by vm.goals.collectAsState()
    val journal by vm.journal.collectAsState()
    val items by vm.items.collectAsState()
    val docs by vm.docs.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val today = D.today()
    val known = WIDGETS.map { it.first }
    val stored = s.widgetOrder.split(",").filter { it in known }
    val order = stored + known.filter { it !in stored }
    val off = s.widgetOff.split(",").toSet()
    val urgent = computeBrief(today, tasks, events, goals, items, docs, logs).any { it.urgent }
    val widgets = order.filter { it !in off }
    var quickType by rememberSaveable { mutableStateOf(-1) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            HomeHeader(s.name, urgent, { onTab(AppTab.Profile) }, { onOpen(AppPage.Briefing) })
        }
        item(key = "hero") {
            Reveal(0) { HeroPager(vm, s.name, tasks, events, items, logs, today) }
        }
        item(key = "quick") {
            Reveal(1) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    CircleAction(Icons.Rounded.TaskAlt, "Tâche") { quickType = 0 }
                    CircleAction(Icons.Rounded.StickyNote2, "Note") { quickType = 1 }
                    CircleAction(Icons.Rounded.AccountBalanceWallet, "Dépense") { quickType = 2 }
                    CircleAction(Icons.Rounded.CalendarMonth, "Événement") { quickType = 3 }
                    CircleAction(Icons.Rounded.MenuBook, "Journal") { onOpen(AppPage.Journal) }
                    CircleAction(Icons.Rounded.WbSunny, "Briefing") { onOpen(AppPage.Briefing) }
                }
            }
        }
        item(key = "panel") {
            Reveal(2) { AgendaPanel(vm, tasks, events, today, { onOpen(AppPage.Search) }, { onTab(AppTab.Profile) }, { onTab(AppTab.Tasks) }) }
        }
        widgets.forEachIndexed { i, id ->
            item(key = id) {
                Reveal(3 + i) {
                    when (id) {
                        "overview" -> Overview(vm, tasks, today, { onTab(AppTab.Tasks) }, { onOpen(AppPage.Finance) })
                        "spending" -> SpendingWidget(vm) { onOpen(AppPage.Finance) }
                        "budget" -> BudgetWidget(vm) { onOpen(AppPage.Finance) }
                        "habits" -> HabitsWidget(vm) { onOpen(AppPage.Habits) }
                        "events" -> EventsWidget(events, today) { onTab(AppTab.Calendar) }
                        "goals" -> GoalsWidget(goals) { onOpen(AppPage.Goals) }
                        "journal" -> JournalWidget(journal.firstOrNull { it.day == today }) { onOpen(AppPage.Journal) }
                        "shortcuts" -> Shortcuts(onOpen, onModule)
                        else -> {}
                    }
                }
            }
        }
    }
    if (quickType >= 0) QuickAddSheet(vm, quickType) { quickType = -1 }
}

@Composable
private fun HomeHeader(name: String, urgent: Boolean, onProfile: () -> Unit, onBell: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        NLogo(30.dp)
        Spacer(Modifier.width(8.dp))
        Text("NahLife", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
        SquareIconButton(Icons.Rounded.Notifications, "Briefing du jour", onBell, badge = urgent)
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier.size(44.dp).pressable(onProfile).clip(CircleShape).background(Os.c.ink),
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.trim().firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleMedium, color = Os.c.solid
            )
        }
    }
}

/** Cartes à faire glisser : année, journée, budget, habitudes. */
@Composable
private fun HeroPager(
    vm: AppViewModel,
    name: String,
    tasks: List<TaskEntity>,
    events: List<EventEntity>,
    items: List<ItemEntity>,
    logs: List<HabitLogEntity>,
    today: Long
) {
    val hour = LocalTime.now().hour
    val hello = when {
        hour < 5 -> "Bonne nuit"
        hour < 12 -> "Bonjour"
        hour < 18 -> "Bon après-midi"
        else -> "Bonsoir"
    }
    val pager = rememberPagerState(pageCount = { 4 })
    Column {
        Text("Votre vue d'ensemble", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        Text(
            if (name.isBlank()) hello else "$hello, $name",
            style = MaterialTheme.typography.headlineLarge, color = Os.c.ink
        )
        Spacer(Modifier.height(16.dp))
        HorizontalPager(state = pager, pageSpacing = 12.dp, modifier = Modifier.fillMaxWidth()) { page ->
            when (page) {
                0 -> YearPage(tasks, events, today)
                1 -> DayPage(tasks, today)
                2 -> BudgetPage(vm)
                else -> HabitPage(items, logs, today)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(4) { i ->
                val active = pager.currentPage == i
                val w by animateDpAsState(if (active) 22.dp else 7.dp, tween(250), label = "heroDot")
                Box(
                    Modifier.padding(horizontal = 3.dp).height(7.dp).width(w).clip(CircleShape)
                        .background(if (active) Os.c.ink else Os.c.line)
                )
            }
        }
    }
}

@Composable
private fun PageBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, right: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.clip(RoundedCornerShape(50)).background(Os.c.surface).border(1.dp, Os.c.outline, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(icon, null, tint = Os.c.ink, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = Os.c.ink)
        }
        Spacer(Modifier.weight(1f))
        Text(right, style = MaterialTheme.typography.labelLarge, color = Os.c.inkSoft)
    }
}

@Composable
private fun YearPage(tasks: List<TaskEntity>, events: List<EventEntity>, today: Long) {
    val now = LocalDate.now()
    val start = LocalDate.of(2027, 1, 1)
    val before = now.isBefore(start)
    val big: String
    val unit: String
    val progress: Float
    if (before) {
        val left = ChronoUnit.DAYS.between(now, start)
        big = left.toString()
        unit = if (left == 1L) "jour avant 2027" else "jours avant 2027"
        progress = (1f - left / 365f).coerceIn(0f, 1f)
    } else {
        val doy = now.dayOfYear
        val len = now.lengthOfYear()
        big = doy.toString()
        unit = "jour sur $len en ${now.year}"
        progress = doy / len.toFloat()
    }
    val dueToday = tasks.count { !it.done && it.dueDay != null && it.dueDay <= today }
    val eventsToday = events.count { it.day == today }
    GlassCard(Modifier.height(214.dp)) {
        PageBadge(Icons.Rounded.CalendarMonth, "2027", "${(progress * 100).toInt()} %")
        Spacer(Modifier.height(22.dp))
        Text("Votre année", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(big, style = MaterialTheme.typography.displayMedium, color = Os.c.ink)
            Spacer(Modifier.width(8.dp))
            Text(unit, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, modifier = Modifier.padding(bottom = 7.dp))
        }
        Spacer(Modifier.height(8.dp))
        ProgressBar(progress, color = Os.c.ink, height = 5.dp, modifier = Modifier.fillMaxWidth(0.55f))
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("Aujourd'hui", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                Text(
                    if (dueToday == 0) "Rien d'urgent" else "$dueToday tâche${if (dueToday > 1) "s" else ""}",
                    style = MaterialTheme.typography.titleSmall, color = Os.c.ink
                )
            }
            Column(Modifier.weight(1f)) {
                Text("Agenda", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                Text(
                    if (eventsToday == 0) "Aucun événement" else "$eventsToday événement${if (eventsToday > 1) "s" else ""}",
                    style = MaterialTheme.typography.titleSmall, color = Os.c.ink
                )
            }
        }
    }
}

@Composable
private fun DayPage(tasks: List<TaskEntity>, today: Long) {
    val doneToday = tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) == today }
    val due = tasks.filter { !it.done && it.dueDay != null && it.dueDay <= today }
    val total = doneToday + due.size
    val progress = if (total == 0) 0f else doneToday / total.toFloat()
    GlassCard(Modifier.height(214.dp)) {
        PageBadge(Icons.Rounded.TaskAlt, "Journée", "$doneToday / $total")
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(progress, 104.dp, stroke = 10.dp) {
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (total == 0) "Journée libre" else "$doneToday sur $total terminées",
                    style = MaterialTheme.typography.titleMedium, color = Os.c.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    due.firstOrNull()?.let { "Prochaine : " + it.title } ?: "Aucune tâche en attente",
                    style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, maxLines = 2
                )
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun BudgetPage(vm: AppViewModel) {
    val s by vm.settings.collectAsState()
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    val ym = YearMonth.now()
    val spent = tx.filter { it.type == 0 && YearMonth.from(D.date(it.day)) == ym }.sumOf { it.amountCents }
    val budget = s.monthlyBudgetCents
    val progress = if (budget > 0) (spent / budget.toFloat()).coerceIn(0f, 1f) else 0f
    GlassCard(Modifier.height(214.dp)) {
        PageBadge(Icons.Rounded.AccountBalanceWallet, "Budget", D.monthTitle(ym).substringBefore(' '))
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(progress, 104.dp, stroke = 10.dp) {
                Text(if (budget > 0) "${(progress * 100).toInt()}%" else "—", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text("Dépensé ce mois", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                Text(money(spent), style = MaterialTheme.typography.titleLarge, color = Os.c.ink, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (budget > 0) "sur une limite de " + money(budget) else "Aucune limite fixée (Finances)",
                    style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, maxLines = 2
                )
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun HabitPage(items: List<ItemEntity>, logs: List<HabitLogEntity>, today: Long) {
    val habits = items.filter { it.module == "habits" }
    val byHabit = logs.groupBy { it.itemId }.mapValues { e -> e.value.map { it.day }.toSet() }
    val doneToday = habits.count { today in (byHabit[it.id] ?: emptySet()) }
    val best = habits.maxOfOrNull { habitStreak(byHabit[it.id] ?: emptySet(), it.category == "Hebdomadaire", today) } ?: 0
    val progress = if (habits.isEmpty()) 0f else doneToday / habits.size.toFloat()
    GlassCard(Modifier.height(214.dp)) {
        PageBadge(Icons.Rounded.Repeat, "Habitudes", "$doneToday / ${habits.size}")
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(progress, 104.dp, stroke = 10.dp) {
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (habits.isEmpty()) "Aucune habitude" else "$doneToday sur ${habits.size} faites",
                    style = MaterialTheme.typography.titleMedium, color = Os.c.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (best > 0) "Meilleure série : $best d'affilée" else "Cochez une habitude pour lancer une série",
                    style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, maxLines = 2
                )
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

/** Panneau blanc avec onglets : aujourd'hui, à venir, en retard. */
@Composable
private fun AgendaPanel(
    vm: AppViewModel,
    tasks: List<TaskEntity>,
    events: List<EventEntity>,
    today: Long,
    onSearch: () -> Unit,
    onModules: () -> Unit,
    onAllTasks: () -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(0) }
    val fmt = LocalDateFmt.current
    val open = tasks.filter { !it.done && it.dueDay != null }
    val sortTasks = compareBy<TaskEntity>({ it.dueDay ?: 0L }, { -it.priority })
    val todayTasks = open.filter { it.dueDay == today }.sortedWith(sortTasks)
    val todayEvents = events.filter { it.day == today }
    val nextTasks = open.filter { it.dueDay != null && it.dueDay > today && it.dueDay <= today + 7 }.sortedWith(sortTasks)
    val nextEvents = events.filter { it.day != null && it.day > today && it.day <= today + 7 }
    val lateTasks = open.filter { it.dueDay != null && it.dueDay < today }.sortedWith(sortTasks)
    val counts = listOf(todayTasks.size + todayEvents.size, nextTasks.size + nextEvents.size, lateTasks.size)

    SheetPanel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).pressable(onModules).clip(CircleShape).background(Os.c.surfaceHigh),
                contentAlignment = Alignment.Center
            ) { androidx.compose.material3.Icon(Icons.Rounded.FilterList, "Modules", tint = Os.c.ink, modifier = Modifier.size(19.dp)) }
            Text(
                "Ma journée", style = MaterialTheme.typography.titleMedium, color = Os.c.ink,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
            )
            Box(
                Modifier.size(38.dp).pressable(onSearch).clip(CircleShape).background(Os.c.surfaceHigh),
                contentAlignment = Alignment.Center
            ) { androidx.compose.material3.Icon(Icons.Rounded.Search, "Rechercher", tint = Os.c.ink, modifier = Modifier.size(19.dp)) }
        }
        Spacer(Modifier.height(14.dp))
        SegmentedTabs(
            listOf("Aujourd'hui ${counts[0]}", "À venir ${counts[1]}", "En retard ${counts[2]}"),
            tab, { tab = it }
        )
        Spacer(Modifier.height(14.dp))
        AnimatedContent(targetState = tab, label = "agendaTab") { t ->
            val evs = when (t) { 0 -> todayEvents; 1 -> nextEvents; else -> emptyList() }
            val tks = when (t) { 0 -> todayTasks; 1 -> nextTasks; else -> lateTasks }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (evs.isEmpty() && tks.isEmpty()) {
                    Text(
                        when (t) {
                            0 -> "Rien de prévu aujourd'hui."
                            1 -> "Rien dans les 7 prochains jours."
                            else -> "Aucune tâche en retard. Bravo !"
                        },
                        style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)
                    )
                }
                evs.forEach { e ->
                    ListRow(
                        Icons.Rounded.CalendarMonth, e.title,
                        subtitle = listOfNotNull("Événement", D.rel(e.day, fmt), e.location.ifBlank { null }).joinToString(" · ")
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(e.startMin?.let { D.minutesToText(it) } ?: "Journée", style = MaterialTheme.typography.titleSmall, color = Os.c.ink)
                            Text("Agenda", style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                        }
                    }
                }
                tks.take(6).forEach { task ->
                    ListRow(Icons.Rounded.TaskAlt, task.title, subtitle = "Tâche · " + D.rel(task.dueDay, fmt)) {
                        CheckDot(false) { vm.toggleTask(task) }
                    }
                }
                if (tks.size > 6) {
                    Text(
                        "Voir les ${tks.size - 6} autres", style = MaterialTheme.typography.labelLarge, color = Os.c.ink,
                        modifier = Modifier.align(Alignment.CenterHorizontally).pressable(onAllTasks).padding(8.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** Ajout rapide : tâche, note, dépense ou événement, sans quitter l'accueil. */
@Composable
private fun QuickAddSheet(vm: AppViewModel, initialType: Int, onClose: () -> Unit) {
    val s by vm.settings.collectAsState()
    var type by remember { mutableStateOf(initialType) }
    var title by remember { mutableStateOf("") }
    var due by remember { mutableStateOf<Long?>(null) }
    var priority by remember { mutableStateOf(1) }
    var body by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var income by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf("") }
    var day by remember { mutableStateOf<Long?>(D.today()) }
    var time by remember { mutableStateOf("") }
    val cents = Money.parse(amount)
    val timeOk = time.isBlank() || D.parseTime(time) != null
    val canSave = when (type) {
        0 -> title.isNotBlank()
        1 -> title.isNotBlank() || body.isNotBlank()
        2 -> cents != null && cents > 0
        else -> title.isNotBlank() && timeOk
    }
    EditorSheet(
        title = "Ajout rapide",
        onDismiss = onClose,
        saveEnabled = canSave,
        saveLabel = "Ajouter",
        onSave = {
            when (type) {
                0 -> vm.save(TaskEntity(title = title.trim(), dueDay = due, priority = priority))
                1 -> vm.save(NoteEntity(title = title.trim(), body = body.trim()))
                2 -> vm.save(
                    TxEntity(
                        type = if (income) 1 else 0, amountCents = cents ?: 0L, category = category.trim(),
                        description = title.trim(), day = D.today()
                    )
                )
                else -> vm.save(EventEntity(title = title.trim(), day = day, startMin = D.parseTime(time)))
            }
            vm.toast("Ajouté")
            onClose()
        }
    ) {
        SegmentedTabs(listOf("Tâche", "Note", "Dépense", "Agenda"), type, { type = it })
        when (type) {
            0 -> {
                Field(title, { title = it }, "Que faut-il faire ?")
                DateField("Échéance", due, { due = it })
                ChipRow { L.PRIORITIES.forEachIndexed { i, p -> Chip("Priorité " + p.lowercase(), priority == i, { priority = i }) } }
            }
            1 -> {
                Field(title, { title = it }, "Titre")
                Field(body, { body = it }, "Contenu", singleLine = false, minLines = 4)
            }
            2 -> {
                ChipRow {
                    Chip("Dépense", !income, { income = false })
                    Chip("Revenu", income, { income = true })
                }
                Field(amount, { amount = it }, "Montant (${s.currency})", keyboard = KeyboardType.Decimal, capitalize = false)
                ChipRow { (if (income) L.INCOME else L.EXPENSE).forEach { c -> Chip(c, category == c, { category = c }) } }
                Field(title, { title = it }, "Description (facultatif)")
            }
            else -> {
                Field(title, { title = it }, "Titre de l'événement")
                DateField("Date", day, { day = it })
                Field(time, { time = it }, "Heure (HH:mm, facultatif)", keyboard = KeyboardType.Number, capitalize = false)
                if (!timeOk) Text("Format attendu : 14:30", style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
            }
        }
    }
}

@Composable
private fun Overview(vm: AppViewModel, tasks: List<TaskEntity>, today: Long, onTasks: () -> Unit, onFinance: () -> Unit) {
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    val open = tasks.count { !it.done }
    val overdue = tasks.count { !it.done && it.dueDay != null && it.dueDay < today }
    fun doneBetween(from: Long, to: Long) =
        tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) in from..to }
    val done7 = doneBetween(today - 6, today)
    val prev7 = doneBetween(today - 13, today - 7)
    val ym = YearMonth.now()
    fun spent(m: YearMonth) = tx.filter { it.type == 0 && YearMonth.from(D.date(it.day)) == m }.sumOf { it.amountCents }
    val exp = spent(ym)
    val expPrev = spent(ym.minusMonths(1))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                Icons.Rounded.TaskAlt, "Tâches à faire", open.toString(), Modifier.weight(1f),
                note = if (overdue > 0) "$overdue en retard" else "Rien en retard", onClick = onTasks
            )
            StatCard(
                Icons.Rounded.CheckCircle, "Terminées en 7 jours", done7.toString(), Modifier.weight(1f),
                delta = pct(done7.toDouble(), prev7.toDouble()), suffix = "vs semaine passée",
                note = if (done7 == 0) "Aucune pour l'instant" else null, onClick = onTasks
            )
        }
        StatCard(
            Icons.Rounded.AccountBalanceWallet, "Dépenses du mois", money(exp), Modifier,
            delta = pct(exp.toDouble(), expPrev.toDouble()), suffix = "vs mois dernier", goodWhenUp = false,
            note = if (exp == 0L) "Aucune dépense ce mois-ci" else null, onClick = onFinance
        )
    }
}

@Composable
private fun SpendingWidget(vm: AppViewModel, onOpen: () -> Unit) {
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    var period by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf(-1) }
    val today = D.today()
    val nowYm = YearMonth.now()

    fun sum(type: Int, from: Long, to: Long) = tx.filter { it.type == type && it.day in from..to }.sumOf { it.amountCents }
    fun sumMonth(type: Int, m: YearMonth) = tx.filter { it.type == type && YearMonth.from(D.date(it.day)) == m }.sumOf { it.amountCents }

    val labels: List<String>
    val tips: List<String>
    val exp: List<Long>
    val inc: List<Long>
    val prevTotal: Long
    when (period) {
        0 -> {
            val days = (6 downTo 0).map { today - it }
            labels = days.map { D.weekdayShort(it) }
            tips = days.map { D.fmt(it, "d MMM") }
            exp = days.map { sum(0, it, it) }
            inc = days.map { sum(1, it, it) }
            prevTotal = sum(0, today - 13, today - 7)
        }
        1 -> {
            val ends = (0..5).map { today - 25 + 5L * it }
            labels = ends.map { D.dayOfMonth(it).toString() }
            tips = ends.map { "jusqu'au " + D.fmt(it, "d MMM") }
            exp = ends.map { sum(0, it - 4, it) }
            inc = ends.map { sum(1, it - 4, it) }
            prevTotal = sum(0, today - 59, today - 30)
        }
        else -> {
            val months = (11 downTo 0).map { nowYm.minusMonths(it.toLong()) }
            labels = months.map { D.monthShortOf(it).take(1).uppercase() }
            tips = months.map { D.monthShortOf(it) + " " + it.year }
            exp = months.map { sumMonth(0, it) }
            inc = months.map { sumMonth(1, it) }
            prevTotal = (12..23).sumOf { sumMonth(0, nowYm.minusMonths(it.toLong())) }
        }
    }
    val total = exp.sum()
    val delta = pct(total.toDouble(), prevTotal.toDouble())
    val idx = if (picked in labels.indices) picked else labels.size - 1

    OsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dépenses", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
            PeriodPill(listOf("Cette semaine", "Ce mois", "Cette année"), period, { period = it; picked = -1 })
        }
        Spacer(Modifier.height(8.dp))
        Text(money(total), style = MaterialTheme.typography.headlineMedium, color = Os.c.ink, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        if (delta != null) TrendPill(delta, "vs période précédente", goodWhenUp = false)
        Spacer(Modifier.height(16.dp))
        if (tx.isEmpty()) {
            Text(
                "Enregistrez vos revenus et dépenses : la courbe apparaîtra ici.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
            Spacer(Modifier.height(12.dp))
            AppButton("Ajouter une transaction", onOpen, Modifier.fillMaxWidth())
        } else {
            SmoothLineChart(
                series = listOf(exp.map { it / 100f }, inc.map { it / 100f }),
                colors = listOf(Os.c.purple, Os.c.teal),
                xLabels = labels,
                selected = idx,
                onSelect = { picked = it },
                tooltip = { i -> money(exp[i]) + "\n" + tips[i] }
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Os.c.purple))
                Text("  Dépenses", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                Spacer(Modifier.width(16.dp))
                Box(Modifier.size(8.dp).clip(CircleShape).background(Os.c.teal))
                Text("  Revenus", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
            }
        }
    }
}

@Composable
private fun BudgetWidget(vm: AppViewModel, onOpen: () -> Unit) {
    val s by vm.settings.collectAsState()
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    val ym = YearMonth.now()
    val spent = tx.filter { it.type == 0 && YearMonth.from(D.date(it.day)) == ym }.sumOf { it.amountCents }
    val budget = s.monthlyBudgetCents
    OsCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconChip(Icons.Rounded.AccountBalanceWallet)
            Spacer(Modifier.width(10.dp))
            Text("Limite de dépenses mensuelle", style = MaterialTheme.typography.titleSmall, color = Os.c.ink)
        }
        Spacer(Modifier.height(14.dp))
        if (budget > 0) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(money(spent), style = MaterialTheme.typography.titleLarge, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 1)
                Text(money(budget), style = MaterialTheme.typography.titleLarge, color = Os.c.ink, maxLines = 1)
            }
            Spacer(Modifier.height(10.dp))
            StripedBar(spent / budget.toFloat(), if (spent > budget) Os.c.bad else Os.c.purple)
            Spacer(Modifier.height(6.dp))
            Text(
                if (spent > budget) "Limite dépassée de " + money(spent - budget) else "Il reste " + money(budget - spent),
                style = MaterialTheme.typography.bodySmall, color = if (spent > budget) Os.c.bad else Os.c.inkSoft
            )
        } else {
            Text(
                "Fixez un plafond mensuel pour suivre vos dépenses. Touchez ici pour le définir.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        }
    }
}

@Composable
private fun WidgetCard(title: String, action: String?, onAction: () -> Unit, content: @Composable () -> Unit) {
    OsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
            if (action != null) {
                Text(
                    action, style = MaterialTheme.typography.labelLarge, color = Os.c.ink,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Os.c.surfaceHigh)
                        .clickable(onClick = onAction)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun HabitsWidget(vm: AppViewModel, onAll: () -> Unit) {
    val items by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val today = D.today()
    val habits = items.filter { it.module == "habits" }
    val done = logs.filter { it.day == today }.map { it.itemId }.toSet()
    WidgetCard("Habitudes", "Toutes", onAll) {
        if (habits.isEmpty()) {
            Text("Aucune habitude suivie pour l'instant.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                habits.take(5).forEach { h ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CheckDot(h.id in done) { vm.toggleHabit(h.id, today, h.id in done) }
                        Spacer(Modifier.width(12.dp))
                        Text(h.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun EventsWidget(events: List<EventEntity>, today: Long, onAll: () -> Unit) {
    val upcoming = events.filter { it.day != null && it.day >= today && it.day <= today + 30 }.take(4)
    val undated = events.count { it.day == null }
    WidgetCard("À venir", "Agenda", onAll) {
        if (upcoming.isEmpty()) {
            Text("Aucun événement dans les 30 prochains jours.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                upcoming.forEach { e ->
                    val day = e.day ?: today
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            Modifier.width(50.dp).clip(RoundedCornerShape(14.dp)).background(Os.c.surfaceHigh).padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(D.dayOfMonth(day).toString(), style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                            Text(D.monthShort(day), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1)
                            val meta = listOfNotNull(
                                e.startMin?.let { D.minutesToText(it) },
                                e.location.ifBlank { null },
                                if (e.planned) "prévisionnel" else null
                            ).joinToString(" · ")
                            if (meta.isNotEmpty()) Text(meta, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                        }
                    }
                }
            }
        }
        if (undated > 0) {
            Spacer(Modifier.height(10.dp))
            Text(
                "$undated événement${if (undated > 1) "s" else ""} sans date à planifier",
                style = MaterialTheme.typography.bodySmall, color = Os.c.warn
            )
        }
    }
}

@Composable
private fun GoalsWidget(goals: List<GoalEntity>, onAll: () -> Unit) {
    val active = goals.filter { it.status == 0 }.take(3)
    WidgetCard("Objectifs en cours", "Tous", onAll) {
        if (active.isEmpty()) {
            Text("Aucun objectif en cours. Fixez-en un pour suivre votre progression.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                active.forEach { g ->
                    Column {
                        Row {
                            Text(g.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 1)
                            Text("${g.progress}%", style = MaterialTheme.typography.labelLarge, color = Os.c.inkSoft)
                        }
                        Spacer(Modifier.height(6.dp))
                        ProgressBar(g.progress / 100f, color = Os.c.purple, height = 10.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalWidget(entry: JournalEntity?, onOpen: () -> Unit) {
    WidgetCard("Journal du jour", if (entry == null) "Écrire" else "Ouvrir", onOpen) {
        if (entry == null) {
            Text("Pas encore d'entrée aujourd'hui. Notez votre humeur et ce qui compte.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Row(verticalAlignment = Alignment.Top) {
                Text(L.MOODS[entry.mood.coerceIn(0, 4)], style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Text(
                    entry.content.ifBlank { L.MOOD_NAMES[entry.mood.coerceIn(0, 4)] },
                    style = MaterialTheme.typography.bodyMedium, color = Os.c.ink, maxLines = 3
                )
            }
        }
    }
}

@Composable
private fun Shortcuts(onOpen: (AppPage) -> Unit, onModule: (String) -> Unit) {
    OsCard {
        Text("Modules", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CircleAction(Icons.Rounded.Flag, "Objectifs") { onOpen(AppPage.Goals) }
            CircleAction(Icons.Rounded.Code, "Projets") { onOpen(AppPage.Projects) }
            CircleAction(Icons.Rounded.Repeat, "Habitudes") { onOpen(AppPage.Habits) }
            CircleAction(Icons.Rounded.MenuBook, "Journal") { onOpen(AppPage.Journal) }
            CircleAction(Icons.Rounded.StickyNote2, "Notes") { onOpen(AppPage.Notes) }
            CircleAction(Icons.Rounded.AccountBalanceWallet, "Finances") { onOpen(AppPage.Finance) }
            CircleAction(Icons.Rounded.Description, "Documents") { onOpen(AppPage.Documents) }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HUB_MODULES.forEach { m -> CircleAction(m.icon, m.title) { onModule(m.key) } }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CircleAction(Icons.Rounded.WbSunny, "Briefing") { onOpen(AppPage.Briefing) }
            CircleAction(Icons.Rounded.Assessment, "Bilans") { onOpen(AppPage.Review) }
            CircleAction(Icons.Rounded.Timeline, "Chronologie") { onOpen(AppPage.Timeline) }
        }
    }
}

