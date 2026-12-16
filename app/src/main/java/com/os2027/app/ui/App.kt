package com.os2027.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import com.os2027.app.ui.components.GlassBackground
import com.os2027.app.ui.components.pressable
import com.os2027.app.ui.screens.*
import com.os2027.app.ui.theme.AccentChoice
import com.os2027.app.ui.theme.LocalCurrency
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.LocalHide
import com.os2027.app.ui.theme.Os
import com.os2027.app.ui.theme.OsTheme
import kotlinx.coroutines.delay

@Composable
fun AppRoot(vm: AppViewModel, activity: FragmentActivity) {
    val s by vm.settings.collectAsState()
    val locked by vm.locked.collectAsState()
    val ctx = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val dark = when (s.themeMode) {
        1 -> false
        2 -> true
        else -> systemDark
    }
    val accents = AccentChoice.values()
    val accent = accents[s.accent.coerceIn(0, accents.size - 1)]

    LaunchedEffect(Unit) {
        vm.messages.collect { Toast.makeText(ctx, it, Toast.LENGTH_LONG).show() }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            vm.checkInactivity()
        }
    }

    OsTheme(dark, accent) {
        val view = LocalView.current
        SideEffect {
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
        CompositionLocalProvider(
            LocalDateFmt provides s.dateFormat,
            LocalCurrency provides s.currency,
            LocalHide provides s.hideAmounts
        ) {
            GlassBackground(Modifier.fillMaxSize()) {
                if (!s.onboarded) OnboardingScreen(vm) else MainShell(vm)
                if (locked && s.onboarded) LockScreen(vm, activity)
            }
        }
    }
}

private data class NavTarget(val route: String, val forward: Boolean)

/**
 * Navigation : une vraie pile de retour (« tab:Home|page:Goals|module:edu »).
 * Chaque écran quitté est mémorisé par un SaveableStateHolder : à son retour, sa position de défilement
 * (LazyListState) et ses états rememberSaveable (filtres, onglets, mois affiché…) sont restaurés.
 * La pile est conservée lors des rotations et des recréations de l'activité.
 */
@Composable
private fun MainShell(vm: AppViewModel) {
    var stackText by rememberSaveable { mutableStateOf("tab:Home") }
    var forward by rememberSaveable { mutableStateOf(true) }
    val holder = rememberSaveableStateHolder()

    val stack = stackText.split("|")
    val top = stack.last()
    val isTab = top.startsWith("tab:")

    fun setStack(list: List<String>, fwd: Boolean) {
        stackText = list.joinToString("|")
        forward = fwd
    }

    val push: (String) -> Unit = { r -> if (r != top) setStack(stack + r, true) }
    val pop: () -> Unit = { if (stack.size > 1) setStack(stack.dropLast(1), false) }
    val goTab: (AppTab) -> Unit = { t ->
        val r = "tab:" + t.name
        if (r != top || stack.size > 1) setStack(listOf(r), true)
    }
    val open: (AppPage) -> Unit = { p -> push("page:" + p.name) }
    val openModule: (String) -> Unit = { k -> push("module:$k") }

    BackHandler(enabled = stack.size > 1 || top != "tab:Home") {
        if (stack.size > 1) pop() else goTab(AppTab.Home)
    }

    val activeTab = runCatching { AppTab.valueOf(stack.first().removePrefix("tab:")) }.getOrDefault(AppTab.Home)

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = NavTarget(top, forward),
            contentKey = { it.route },
            transitionSpec = {
                val bothTabs = initialState.route.startsWith("tab:") && targetState.route.startsWith("tab:")
                val ease = FastOutSlowInEasing
                when {
                    bothTabs ->
                        (fadeIn(tween(240, delayMillis = 70)) + scaleIn(initialScale = 0.98f, animationSpec = tween(240, delayMillis = 70))) togetherWith
                            fadeOut(tween(110))
                    targetState.forward ->
                        (slideInHorizontally(tween(340, easing = ease)) { it / 5 } + fadeIn(tween(340))) togetherWith
                            (slideOutHorizontally(tween(340, easing = ease)) { -it / 8 } + fadeOut(tween(220)))
                    else ->
                        (slideInHorizontally(tween(340, easing = ease)) { -it / 8 } + fadeIn(tween(340))) togetherWith
                            (slideOutHorizontally(tween(340, easing = ease)) { it / 5 } + fadeOut(tween(220)))
                }
            },
            label = "nav"
        ) { target ->
            val targetIsTab = target.route.startsWith("tab:")
            Box(
                Modifier
                    .fillMaxSize()
                    .then(
                        if (targetIsTab) Modifier.statusBarsPadding().navigationBarsPadding().padding(bottom = 78.dp)
                        else Modifier.systemBarsPadding()
                    )
            ) {
                holder.SaveableStateProvider(target.route) {
                    Destination(target.route, vm, open, openModule, goTab, pop)
                }
            }
        }

        AnimatedVisibility(
            visible = isTab,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(240)),
            exit = slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(160))
        ) {
            FloatingNav(activeTab) { goTab(it) }
        }
    }
}

@Composable
private fun Destination(
    route: String,
    vm: AppViewModel,
    open: (AppPage) -> Unit,
    openModule: (String) -> Unit,
    goTab: (AppTab) -> Unit,
    back: () -> Unit
) {
    val kind = route.substringBefore(':')
    val arg = route.substringAfter(':', "")
    when (kind) {
        "tab" -> when (runCatching { AppTab.valueOf(arg) }.getOrDefault(AppTab.Home)) {
            AppTab.Home -> HomeScreen(vm, open, goTab, openModule)
            AppTab.Tasks -> TasksScreen(vm)
            AppTab.Calendar -> CalendarScreen(vm)
            AppTab.Insights -> InsightsScreen(vm)
            AppTab.Profile -> ProfileScreen(vm, open, openModule)
        }
        "module" -> ModuleScreen(vm, arg, back)
        else -> when (runCatching { AppPage.valueOf(arg) }.getOrDefault(AppPage.Notes)) {
            AppPage.Notes -> NotesScreen(vm, back)
            AppPage.Journal -> JournalScreen(vm, back)
            AppPage.Goals -> GoalsScreen(vm, back)
            AppPage.Projects -> ProjectsScreen(vm, back)
            AppPage.Finance -> FinanceScreen(vm, back)
            AppPage.Documents -> DocumentsScreen(vm, back)
            AppPage.Search -> SearchScreen(vm, back, open, goTab, openModule)
            AppPage.Backup -> BackupScreen(vm, back)
            AppPage.Settings -> SettingsScreen(vm, back)
            AppPage.Habits -> HabitsScreen(vm, back)
            AppPage.Briefing -> BriefingScreen(vm, back)
            AppPage.Review -> ReviewScreen(vm, back, open, openModule)
            AppPage.Timeline -> TimelineScreen(vm, back)
            AppPage.Module -> NotesScreen(vm, back)
        }
    }
}

@Composable
private fun FloatingNav(tab: AppTab, onTab: (AppTab) -> Unit) {
    val items: List<Triple<AppTab, ImageVector, String>> = listOf(
        Triple(AppTab.Home, Icons.Rounded.Home, "Accueil"),
        Triple(AppTab.Tasks, Icons.Rounded.TaskAlt, "Tâches"),
        Triple(AppTab.Calendar, Icons.Rounded.CalendarMonth, "Agenda"),
        Triple(AppTab.Insights, Icons.Rounded.Insights, "Analyse"),
        Triple(AppTab.Profile, Icons.Rounded.Person, "Profil")
    )
    val shape = RoundedCornerShape(30.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .shadow(10.dp, shape, ambientColor = Os.c.ink.copy(alpha = 0.10f), spotColor = Os.c.ink.copy(alpha = 0.14f))
            .clip(shape)
            .background(Os.c.solid.copy(alpha = if (Os.c.dark) 0.96f else 0.94f))
            .border(1.dp, Os.c.outline, shape)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        items.forEach { (t, icon, label) ->
            val sel = tab == t
            val tint by animateColorAsState(if (sel) Os.c.ink else Os.c.inkSoft.copy(alpha = 0.7f), tween(220), label = "navTint")
            val lift by animateFloatAsState(if (sel) 1.14f else 1f, tween(260, easing = FastOutSlowInEasing), label = "navLift")
            Column(
                Modifier.weight(1f).pressable { onTab(t) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    icon, label, tint = tint,
                    modifier = Modifier.size(24.dp).graphicsLayer { scaleX = lift; scaleY = lift }
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}
