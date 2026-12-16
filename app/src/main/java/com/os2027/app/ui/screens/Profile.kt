package com.os2027.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.components.*
import com.os2027.app.ui.theme.*
import com.os2027.app.util.D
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.HUB_MODULES
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.components.SquareIconButton
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os

private data class Tile(val icon: androidx.compose.ui.graphics.vector.ImageVector, val title: String, val hint: String, val count: Int, val onClick: () -> Unit)

@Composable
private fun TileGrid(tiles: List<Tile>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { t ->
                    ModuleTile(t.icon, t.title, t.hint, if (t.count > 0) t.count.toString() else null, t.onClick, Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ProfileScreen(vm: AppViewModel, onOpen: (AppPage) -> Unit, onModule: (String) -> Unit) {
    val s by vm.settings.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val goals by vm.goals.collectAsState()
    val projects by vm.projects.collectAsState()
    val journal by vm.journal.collectAsState()
    val notes by vm.notes.collectAsState()
    val tx by vm.tx.collectAsState()
    val docs by vm.docs.collectAsState()
    val items by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    var editing by remember { mutableStateOf(false) }
    val fmt = LocalDateFmt.current
    val today = D.today()
    val side = Modifier.padding(horizontal = 16.dp)

    val habits = items.filter { it.module == "habits" }
    val byHabit = logs.groupBy { it.itemId }.mapValues { e -> e.value.map { it.day }.toSet() }
    val bestStreak = habits.maxOfOrNull { habitStreak(byHabit[it.id] ?: emptySet(), it.category == "Hebdomadaire", today) } ?: 0
    fun countOf(key: String) = items.count { it.module == key }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            PageHeader("Profil") {
                if (s.pinHash.isNotEmpty()) {
                    SquareIconButton(Icons.Rounded.Lock, "Verrouiller", { vm.lock() })
                    Spacer(Modifier.width(8.dp))
                }
                SquareIconButton(Icons.Rounded.Settings, "Réglages", { onOpen(AppPage.Settings) })
            }
        }
        item(key = "hero") {
            Reveal(0, side) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(72.dp).clip(CircleShape).background(Os.c.ink),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                (s.name.trim().firstOrNull()?.uppercase() ?: "?"),
                                style = MaterialTheme.typography.headlineMedium, color = Os.c.solid
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name.ifBlank { "Votre nom" }, style = MaterialTheme.typography.headlineSmall, color = Os.c.ink, maxLines = 1)
                            val line = listOfNotNull(s.city.ifBlank { null }, s.birth?.let { D.fmt(it, fmt) }).joinToString(" · ")
                            if (line.isNotEmpty()) Text(line, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, maxLines = 1)
                            if (s.languages.isNotBlank()) Text(s.languages, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, maxLines = 1)
                        }
                    }
                    if (s.bio.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(s.bio, style = MaterialTheme.typography.bodyMedium, color = Os.c.ink, maxLines = 3)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        HeroStat(tasks.count { it.done }.toString(), "tâches faites", Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(34.dp).background(Os.c.line))
                        HeroStat(goals.count { it.status == 1 }.toString(), "objectifs atteints", Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(34.dp).background(Os.c.line))
                        HeroStat(bestStreak.toString(), "meilleure série", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppButton("Modifier le profil", { editing = true }, Modifier.weight(1f))
                        SecondaryButton("Réglages", { onOpen(AppPage.Settings) }, Modifier.weight(1f))
                    }
                }
            }
        }
        item(key = "tools") {
            Reveal(1) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    CircleAction(Icons.Rounded.Search, "Recherche") { onOpen(AppPage.Search) }
                    CircleAction(Icons.Rounded.WbSunny, "Briefing") { onOpen(AppPage.Briefing) }
                    CircleAction(Icons.Rounded.Assessment, "Bilans") { onOpen(AppPage.Review) }
                    CircleAction(Icons.Rounded.Timeline, "Chronologie") { onOpen(AppPage.Timeline) }
                    CircleAction(Icons.Rounded.Backup, "Sauvegarde") { onOpen(AppPage.Backup) }
                }
            }
        }
        item(key = "s1") {
            Column(side, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Organisation")
                TileGrid(
                    listOf(
                        Tile(Icons.Rounded.Flag, "Objectifs", "Annuels, mensuels, long terme", goals.size) { onOpen(AppPage.Goals) },
                        Tile(Icons.Rounded.Code, "Projets", "Avancement et tâches liées", projects.size) { onOpen(AppPage.Projects) },
                        Tile(Icons.Rounded.Repeat, "Habitudes", "Séries et régularité", habits.size) { onOpen(AppPage.Habits) }
                    )
                )
            }
        }
        item(key = "s2") {
            Column(side, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Écrire et mémoriser")
                TileGrid(
                    listOf(
                        Tile(Icons.Rounded.MenuBook, "Journal", "Humeur et notes du jour", journal.size) { onOpen(AppPage.Journal) },
                        Tile(Icons.Rounded.StickyNote2, "Notes", "Idées, listes, références", notes.count { !it.archived }) { onOpen(AppPage.Notes) }
                    )
                )
            }
        }
        item(key = "s3") {
            Column(side, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Argent et papiers")
                TileGrid(
                    listOf(
                        Tile(Icons.Rounded.AccountBalanceWallet, "Finances", "Revenus, dépenses, limite", tx.size) { onOpen(AppPage.Finance) },
                        Tile(Icons.Rounded.Description, "Documents", "Fichiers classés, expirations", docs.size) { onOpen(AppPage.Documents) }
                    )
                )
            }
        }
        item(key = "s4") {
            Column(side, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Vie personnelle et parcours")
                TileGrid(HUB_MODULES.map { m -> Tile(m.icon, m.title, m.hint, countOf(m.key)) { onModule(m.key) } })
            }
        }
    }

    if (editing) {
        var name by remember { mutableStateOf(s.name) }
        var birth by remember { mutableStateOf(s.birth) }
        var phone by remember { mutableStateOf(s.phone) }
        var email by remember { mutableStateOf(s.email) }
        var city by remember { mutableStateOf(s.city) }
        var langs by remember { mutableStateOf(s.languages) }
        var interests by remember { mutableStateOf(s.interests) }
        var skills by remember { mutableStateOf(s.skills) }
        var bio by remember { mutableStateOf(s.bio) }
        EditorSheet(
            title = "Mon profil",
            onDismiss = { editing = false },
            saveEnabled = name.isNotBlank(),
            onSave = {
                vm.update {
                    it.copy(
                        name = name.trim(), birth = birth, phone = phone.trim(), email = email.trim(),
                        city = city.trim(), languages = langs.trim(), interests = interests.trim(),
                        skills = skills.trim(), bio = bio.trim()
                    )
                }
                editing = false
            }
        ) {
            Field(name, { name = it }, "Prénom et nom")
            DateField("Date de naissance", birth, { birth = it })
            Field(phone, { phone = it }, "Téléphone", keyboard = KeyboardType.Phone, capitalize = false)
            Field(email, { email = it }, "E-mail", keyboard = KeyboardType.Email, capitalize = false)
            Field(city, { city = it }, "Ville ou adresse")
            Field(langs, { langs = it }, "Langues parlées")
            Field(interests, { interests = it }, "Centres d'intérêt")
            Field(skills, { skills = it }, "Compétences")
            Field(bio, { bio = it }, "Présentation", singleLine = false, minLines = 3)
        }
    }
}

@Composable
private fun ModuleRow(icon: ImageVector, title: String, hint: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Os.c.surface)
            .border(1.dp, Os.c.outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Os.c.surfaceHigh),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = Os.c.ink) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Os.c.inkSoft)
    }
}

@Composable
private fun HeroStat(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft, maxLines = 1)
    }
}
