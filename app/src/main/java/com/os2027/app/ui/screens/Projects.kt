@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.input.KeyboardType
import com.os2027.app.data.L
import com.os2027.app.data.ProjectEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.theme.Os

@Composable
fun ProjectsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val projects by vm.projects.collectAsState()
    val tasks by vm.tasks.collectAsState()
    var filter by rememberSaveable { mutableStateOf(-1) }
    var edit by remember { mutableStateOf<ProjectEntity?>(null) }
    val shown = projects.filter { filter < 0 || it.status == filter }

    val side = Modifier.padding(horizontal = 16.dp)
    val pager = rememberPagerState(initialPage = 1, pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val names = listOf("À faire", "En cours", "Finis", "Arrêtés")
    val counts = (0..3).map { st -> projects.count { it.status == st } }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Projets", "${counts[1]} en cours · ${counts[2]} terminés", onBack) {
                SquareIconButton(Icons.Rounded.Add, "Nouveau projet", { edit = ProjectEntity(name = "", status = pager.currentPage) })
            }
            Box(side) {
                SegmentedTabs(
                    names.mapIndexed { i, n -> if (counts[i] > 0) "$n ${counts[i]}" else n },
                    pager.currentPage, { i -> scope.launch { pager.animateScrollToPage(i) } }
                )
            }
            Spacer(Modifier.height(12.dp))
            HorizontalPager(state = pager, modifier = Modifier.weight(1f), pageSpacing = 8.dp) { page ->
                val list = projects.filter { it.status == page }
                if (list.isEmpty()) {
                    EmptyState(
                        "Aucun projet « ${names[page].lowercase()} »",
                        "Glissez vers la gauche ou la droite pour changer de colonne, ou créez un projet.",
                        Modifier.padding(top = 24.dp), "Créer un projet"
                    ) { edit = ProjectEntity(name = "", status = page) }
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(list, key = { it.id }) { p ->
                            val linked = tasks.filter { it.projectId == p.id }
                            val done = linked.count { it.done }
                            OsCard(onClick = { edit = p }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconBubble(Icons.Rounded.Code, size = 40.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(p.name, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 2)
                                    if (p.repoUrl.isNotBlank()) Tag("GitHub")
                                }
                                if (p.description.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(p.description, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, maxLines = 3)
                                }
                                val techs = p.techs.split(",", ";").map { it.trim() }.filter { it.isNotEmpty() }
                                if (techs.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        techs.forEach { Tag(it) }
                                    }
                                }
                                if (linked.isNotEmpty()) {
                                    Spacer(Modifier.height(14.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ProgressBar(done / linked.size.toFloat(), Modifier.weight(1f), height = 8.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Text("$done/${linked.size}", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        AddFab({ edit = ProjectEntity(name = "", status = pager.currentPage) }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { p ->
        var name by remember { mutableStateOf(p.name) }
        var description by remember { mutableStateOf(p.description) }
        var status by remember { mutableStateOf(p.status) }
        var techs by remember { mutableStateOf(p.techs) }
        var repo by remember { mutableStateOf(p.repoUrl) }
        var start by remember { mutableStateOf(p.startDay) }
        EditorSheet(
            title = if (p.id == 0L) "Nouveau projet" else "Modifier le projet",
            onDismiss = { edit = null },
            saveEnabled = name.isNotBlank(),
            onSave = {
                vm.save(p.copy(name = name.trim(), description = description.trim(), status = status, techs = techs.trim(), repoUrl = repo.trim(), startDay = start))
                edit = null
            },
            onDelete = if (p.id != 0L) ({ vm.deleteProject(p.id); edit = null }) else null
        ) {
            Field(name, { name = it }, "Nom du projet")
            Field(description, { description = it }, "Description", singleLine = false, minLines = 3)
            ChipRow { L.PROJECT_STATUS.forEachIndexed { i, st -> Chip(st, status == i, { status = i }) } }
            Field(techs, { techs = it }, "Technologies utilisées")
            Field(repo, { repo = it }, "Dépôt GitHub (lien)", keyboard = KeyboardType.Uri, capitalize = false)
            DateField("Date de début", start, { start = it })
        }
    }
}

@Composable
private fun statusColor(status: Int): Color = when (status) {
    1 -> Os.c.accent
    2 -> Os.c.good
    3 -> Os.c.inkSoft
    else -> Os.c.warn
}
