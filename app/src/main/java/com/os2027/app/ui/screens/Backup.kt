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

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AppButton
import com.os2027.app.ui.components.GhostButton
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.theme.Os
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun BackupScreen(vm: AppViewModel, onBack: () -> Unit) {
    val tasks by vm.tasks.collectAsState()
    val notes by vm.notes.collectAsState()
    val docs by vm.docs.collectAsState()
    val tx by vm.tx.collectAsState()
    val goals by vm.goals.collectAsState()
    val journal by vm.journal.collectAsState()
    val projects by vm.projects.collectAsState()
    val events by vm.events.collectAsState()
    var pending by remember { mutableStateOf<Uri?>(null) }

    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) vm.createBackup(uri)
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pending = uri
    }
    val csv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) vm.exportCsv(uri)
    }

    val side = Modifier.padding(horizontal = 16.dp)
    val total = tasks.size + events.size + goals.size + projects.size + journal.size + notes.size + tx.size + docs.size

    Column(Modifier.fillMaxSize()) {
        PageHeader("Sauvegarde", "Vos données restent entre vos mains", onBack)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hero") {
                Reveal(0, side) {
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(Icons.Rounded.Backup, size = 52.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("$total élément${if (total > 1) "s" else ""} protégeables", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                                Text("Un seul fichier .zip : base de données + documents.", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Tag("${tasks.size} tâches"); Tag("${events.size} événements"); Tag("${goals.size} objectifs")
                            Tag("${projects.size} projets"); Tag("${journal.size} journal"); Tag("${notes.size} notes")
                            Tag("${tx.size} transactions"); Tag("${docs.size} documents")
                        }
                    }
                }
            }
            item(key = "create") {
                Reveal(1, side) {
                    OsCard {
                        ListRow(Icons.Rounded.FileDownload, "Créer une sauvegarde", subtitle = "Carte SD, ordinateur ou cloud de votre choix")
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "C'est aussi le moyen de transférer vos données vers un autre téléphone.",
                            style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                        )
                        Spacer(Modifier.height(14.dp))
                        AppButton("Créer la sauvegarde", {
                            vm.externalLaunch = true
                            create.launch("nahlife-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + ".zip")
                        }, Modifier.fillMaxWidth())
                    }
                }
            }
            item(key = "restore") {
                Reveal(2, side) {
                    OsCard {
                        ListRow(Icons.Rounded.Restore, "Restaurer une sauvegarde", subtitle = "Intégrité vérifiée avant tout remplacement")
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Vos données actuelles sont remplacées ; une copie de sécurité de la base précédente est conservée. L'application redémarre ensuite.",
                            style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                        )
                        Spacer(Modifier.height(14.dp))
                        SecondaryButton("Choisir un fichier…", {
                            vm.externalLaunch = true
                            restore.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                        })
                    }
                }
            }
            item(key = "csv") {
                Reveal(3, side) {
                    OsCard {
                        ListRow(Icons.Rounded.AccountBalanceWallet, "Exporter les transactions", subtitle = "Fichier CSV pour Excel ou Sheets") {
                            GhostButton("Exporter", {
                                vm.externalLaunch = true
                                csv.launch("transactions-nahlife.csv")
                            })
                        }
                    }
                }
            }
        }
    }

    pending?.let { uri ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Remplacer vos données ?") },
            text = { Text("Les données actuelles seront remplacées par celles de la sauvegarde. L'application va redémarrer.") },
            confirmButton = {
                TextButton(onClick = { pending = null; vm.restoreBackup(uri) }) { Text("Restaurer", color = Os.c.bad) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Annuler") } }
        )
    }
}
