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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppTab
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.Hit
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.theme.Os

@Composable
fun SearchScreen(vm: AppViewModel, onBack: () -> Unit, onOpen: (AppPage) -> Unit, onTab: (AppTab) -> Unit, onModule: (String) -> Unit) {
    var q by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<Hit>>(emptyList()) }
    val focus = remember { FocusRequester() }
    val shape = RoundedCornerShape(50)

    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(q) {
        delay(250)
        hits = vm.search(q)
    }
    val kinds = hits.map { it.kind }.distinct()
    val shown = hits.filter { kind.isEmpty() || it.kind == kind }

    Column(Modifier.fillMaxSize()) {
        PageHeader("Recherche", "Tâches, notes, projets, documents, journal…", onBack)
        Row(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(shape).background(Os.c.surface)
                .border(1.dp, Os.c.outline, shape).padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, null, tint = Os.c.inkSoft)
            Spacer(Modifier.width(10.dp))
            androidx.compose.foundation.text.BasicTextField(
                value = q,
                onValueChange = { q = it; kind = "" },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Os.c.ink),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Os.c.ink),
                modifier = Modifier.weight(1f).padding(vertical = 16.dp).focusRequester(focus),
                decorationBox = { inner ->
                    if (q.isEmpty()) Text("Que cherchez-vous ?", style = MaterialTheme.typography.bodyLarge, color = Os.c.inkSoft)
                    inner()
                }
            )
            if (q.isNotEmpty()) {
                Box(
                    Modifier.size(36.dp).pressable { q = "" }.clip(CircleShape).background(Os.c.surfaceHigh),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Close, "Effacer", tint = Os.c.ink, modifier = Modifier.size(18.dp)) }
            }
        }
        if (kinds.size > 1) {
            Spacer(Modifier.height(10.dp))
            ChipRow(Modifier.padding(horizontal = 16.dp)) {
                Chip("Tout ${hits.size}", kind.isEmpty(), { kind = "" })
                kinds.forEach { k -> Chip("$k ${hits.count { it.kind == k }}", kind == k, { kind = k }) }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (q.isBlank()) {
            EmptyState("Tout retrouver en un geste", "Tapez un mot : la recherche parcourt toutes vos données, hors ligne.", Modifier.padding(top = 24.dp))
        } else if (shown.isEmpty()) {
            EmptyState("Aucun résultat", "Essayez un autre mot, ou une partie du mot.", Modifier.padding(top = 24.dp))
        } else {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(shown) { _, h ->
                    OsCard(onClick = {
                        if (h.module != null) onModule(h.module) else {
                            h.page?.let(onOpen)
                            h.tab?.let(onTab)
                        }
                    }) {
                        ListRow(
                            icon = when (h.kind) {
                                "Tâche" -> Icons.Rounded.TaskAlt
                                "Événement" -> Icons.Rounded.CalendarMonth
                                "Objectif" -> Icons.Rounded.Flag
                                "Projet" -> Icons.Rounded.Code
                                "Note" -> Icons.Rounded.StickyNote2
                                "Journal" -> Icons.Rounded.MenuBook
                                "Transaction" -> Icons.Rounded.AccountBalanceWallet
                                "Document" -> Icons.Rounded.Description
                                else -> Icons.Rounded.Search
                            },
                            title = h.title,
                            subtitle = h.detail.ifBlank { null }
                        ) { Tag(h.kind) }
                    }
                }
            }
        }
    }
}
