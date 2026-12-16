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

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.WIDGETS
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.GhostButton
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.ToggleRow
import com.os2027.app.ui.theme.AccentChoice
import com.os2027.app.ui.theme.Os

@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsState()
    val ctx = LocalContext.current
    val hasPin = s.pinHash.isNotEmpty()
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) vm.toast("Sans autorisation de notification, le rappel ne s'affichera pas.")
    }
    var pinSheet by remember { mutableStateOf(0) } // 1 = définir/changer, 2 = retirer
    val bioAvailable = remember { biometricAvailable(ctx) }
    val today = D.today()

    val order = s.widgetOrder.split(",").filter { id -> WIDGETS.any { it.first == id } }.let { cur ->
        cur + WIDGETS.map { it.first }.filter { it !in cur }
    }
    val off = s.widgetOff.split(",").filter { it.isNotBlank() }.toSet()

    val side = Modifier.padding(horizontal = 16.dp)
    val accents = AccentChoice.values()

    Column(Modifier.fillMaxSize()) {
        PageHeader("Réglages", "Personnalisez NahLife", onBack)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "look") {
                SettingGroup("Apparence") {
                    SegmentedTabs(listOf("Système", "Clair", "Sombre"), s.themeMode, { i -> vm.update { it.copy(themeMode = i) } })
                    Spacer(Modifier.height(14.dp))
                    SettingRow(Icons.Rounded.Palette, "Teinte principale", subtitle = accents[s.accent.coerceIn(0, accents.size - 1)].label) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            accents.forEachIndexed { i, a ->
                                val c = if (Os.c.dark) a.dark else a.light
                                Box(
                                    Modifier.size(30.dp).pressable { vm.update { it.copy(accent = i) } }.clip(CircleShape).background(c)
                                        .border(if (s.accent == i) 3.dp else 1.dp, if (s.accent == i) Os.c.inkSoft else Os.c.line, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
            item(key = "format") {
                SettingGroup("Format et devise") {
                    SettingRow(Icons.Rounded.CalendarMonth, "Format de date", subtitle = D.fmt(D.today(), s.dateFormat))
                    ChipRow(Modifier.padding(bottom = 8.dp)) {
                        L.DATE_FORMATS.forEach { f -> Chip(D.fmt(today, f), s.dateFormat == f, { vm.update { it.copy(dateFormat = f) } }) }
                    }
                    RowDivider()
                    SettingRow(Icons.Rounded.AccountBalanceWallet, "Devise", subtitle = s.currency)
                    ChipRow(Modifier.padding(bottom = 10.dp)) {
                        L.CURRENCIES.forEach { c -> Chip(c, s.currency == c, { vm.update { it.copy(currency = c) } }) }
                    }
                    Field(
                        s.currency,
                        { v -> vm.update { it.copy(currency = v.uppercase().filter { ch -> ch.isLetter() }.take(5)) } },
                        "Autre devise (code)", capitalize = false
                    )
                }
            }
            item(key = "security") {
                SettingGroup("Sécurité") {
                    SettingRow(
                        Icons.Rounded.Lock, "Code PIN",
                        subtitle = if (hasPin) "Protège l'accès à l'application" else "Aucun verrou : l'application s'ouvre librement",
                        onClick = { pinSheet = 1 }, chevron = true
                    ) { Tag(if (hasPin) "Actif" else "Inactif", strong = hasPin) }
                    if (hasPin) {
                        RowDivider()
                        SettingRow(Icons.Rounded.Close, "Retirer le code", onClick = { pinSheet = 2 }, chevron = true)
                        if (bioAvailable) {
                            RowDivider()
                            SwitchRow(
                                Icons.Rounded.Fingerprint, "Déverrouillage biométrique", s.biometric,
                                { v -> vm.update { it.copy(biometric = v) } }, "Empreinte ou visage, le code reste disponible"
                            )
                        }
                        RowDivider()
                        SettingRow(Icons.Rounded.Schedule, "Verrouiller après", subtitle = L.LOCK_OPTIONS.firstOrNull { it.second == s.lockAfterSec }?.first)
                        ChipRow(Modifier.padding(bottom = 8.dp)) {
                            L.LOCK_OPTIONS.forEach { (label, sec) ->
                                Chip(label, s.lockAfterSec == sec, { vm.update { it.copy(lockAfterSec = sec) } })
                            }
                        }
                    }
                    RowDivider()
                    SwitchRow(
                        Icons.Rounded.VisibilityOff, "Masquer les montants", s.hideAmounts,
                        { v -> vm.update { it.copy(hideAmounts = v) } }, "Les valeurs financières s'affichent en ••••"
                    )
                    RowDivider()
                    SwitchRow(
                        Icons.Rounded.PhoneAndroid, "Protéger l'aperçu et les captures", s.secureWindow,
                        { v -> vm.update { it.copy(secureWindow = v) } }, "S'applique au prochain lancement"
                    )
                }
            }
            item(key = "reminders") {
                SettingGroup("Rappels et sauvegardes") {
                    SwitchRow(
                        Icons.Rounded.Notifications, "Rappel quotidien", s.reminders,
                        { on ->
                            if (on && Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            vm.update { it.copy(reminders = on) }
                        },
                        "Tâches, échéances, anniversaires, garanties, habitudes"
                    )
                    if (s.reminders) {
                        ChipRow(Modifier.padding(vertical = 8.dp)) {
                            L.REMINDER_HOURS.forEach { h -> Chip("$h h", s.reminderHour == h, { vm.update { it.copy(reminderHour = h) } }) }
                        }
                    }
                    RowDivider()
                    SettingRow(Icons.Rounded.Backup, "Sauvegardes automatiques", subtitle = "Les 5 dernières sont gardées sur le téléphone")
                    ChipRow(Modifier.padding(bottom = 8.dp)) {
                        L.BACKUP_OPTIONS.forEach { (label, days) ->
                            Chip(label, s.autoBackupDays == days, { vm.update { it.copy(autoBackupDays = days) } })
                        }
                    }
                }
            }
            item(key = "dashboard") {
                SettingGroup("Tableau de bord") {
                    Text(
                        "Choisissez les blocs de l'accueil et leur ordre.",
                        style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, modifier = Modifier.padding(bottom = 6.dp)
                    )
                    order.forEachIndexed { i, id ->
                        if (i > 0) RowDivider()
                        val label = WIDGETS.firstOrNull { it.first == id }?.second ?: id
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                label, style = MaterialTheme.typography.bodyLarge,
                                color = if (id in off) Os.c.inkSoft else Os.c.ink, modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                enabled = i > 0,
                                onClick = {
                                    val m = order.toMutableList()
                                    m.add(i - 1, m.removeAt(i))
                                    vm.update { it.copy(widgetOrder = m.joinToString(",")) }
                                }
                            ) { Icon(Icons.Rounded.ArrowUpward, "Monter", tint = Os.c.inkSoft) }
                            IconButton(
                                enabled = i < order.size - 1,
                                onClick = {
                                    val m = order.toMutableList()
                                    m.add(i + 1, m.removeAt(i))
                                    vm.update { it.copy(widgetOrder = m.joinToString(",")) }
                                }
                            ) { Icon(Icons.Rounded.ArrowDownward, "Descendre", tint = Os.c.inkSoft) }
                            Switch(
                                checked = id !in off,
                                onCheckedChange = { on ->
                                    val next = if (on) off - id else off + id
                                    vm.update { it.copy(widgetOff = next.joinToString(",")) }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = Os.c.ink, checkedThumbColor = Os.c.solid,
                                    uncheckedTrackColor = Os.c.surfaceHigh, uncheckedThumbColor = Os.c.inkSoft,
                                    uncheckedBorderColor = Os.c.line
                                )
                            )
                        }
                    }
                }
            }
            item(key = "about") {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    NLogo(34.dp)
                    Spacer(Modifier.height(6.dp))
                    Text("NahLife · version 2", style = MaterialTheme.typography.titleSmall, color = Os.c.ink)
                    Text("Toutes vos données restent sur ce téléphone.", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                }
            }
        }
    }

    if (pinSheet != 0) PinSheet(vm, hasPin, pinSheet == 2, s.pinLength) { pinSheet = 0 }
}

@Composable
private fun PinSheet(vm: AppViewModel, hasPin: Boolean, removing: Boolean, currentLen: Int, onClose: () -> Unit) {
    var current by remember { mutableStateOf("") }
    var len by remember { mutableStateOf(if (currentLen == 6) 6 else 4) }
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    EditorSheet(
        title = when {
            removing -> "Retirer le code"
            hasPin -> "Changer le code"
            else -> "Définir un code"
        },
        onDismiss = onClose,
        saveLabel = if (removing) "Retirer le code" else "Enregistrer le code",
        saveEnabled = if (removing) current.isNotEmpty() else
            (!hasPin || current.isNotEmpty()) && pin.length == len && pin == pin2,
        onSave = {
            if ((removing || hasPin) && !vm.checkPin(current)) {
                error = "Le code actuel est incorrect."
            } else if (removing) {
                vm.removePin()
                onClose()
            } else {
                vm.setPin(pin)
                onClose()
            }
        }
    ) {
        if (removing || hasPin) PinInput(current, { current = it; error = null }, "Code actuel", 8)
        if (!removing) {
            ChipRow {
                Chip("4 chiffres", len == 4, { len = 4; pin = ""; pin2 = "" })
                Chip("6 chiffres", len == 6, { len = 6; pin = ""; pin2 = "" })
            }
            PinInput(pin, { pin = it }, "Nouveau code", len)
            PinInput(pin2, { pin2 = it }, "Confirmer le nouveau code", len)
            if (pin2.length == len && pin != pin2) {
                Text("Les deux codes ne correspondent pas.", style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
            }
        }
        if (error != null) Text(error ?: "", style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
    }
}
