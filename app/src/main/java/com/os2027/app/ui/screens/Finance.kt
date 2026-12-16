package com.os2027.app.ui.screens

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

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.os2027.app.data.TxEntity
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
import com.os2027.app.ui.components.PickerField
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.GhostButton
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.components.StripedBar
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.Money

@Composable
fun FinanceScreen(vm: AppViewModel, onBack: () -> Unit) {
    val tx by vm.tx.collectAsState()
    val projects by vm.projects.collectAsState()
    val s by vm.settings.collectAsState()
    val money = moneyFormatter()
    val fmt = LocalDateFmt.current
    var ymOffset by rememberSaveable { mutableStateOf(0) }
    val ym = YearMonth.now().plusMonths(ymOffset.toLong())
    var edit by remember { mutableStateOf<TxEntity?>(null) }
    var budgetOpen by rememberSaveable { mutableStateOf(false) }
    val csv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) vm.exportCsv(uri)
    }

    val month = tx.filter { YearMonth.from(D.date(it.day)) == ym }
    val income = month.filter { it.type == 1 }.sumOf { it.amountCents }
    val expense = month.filter { it.type == 0 }.sumOf { it.amountCents }
    val net = income - expense
    val cats = month.filter { it.type == 0 }
        .groupBy { it.category.ifBlank { "Sans catégorie" } }
        .map { it.key to it.value.sumOf { x -> x.amountCents } }
        .sortedByDescending { it.second }
        .take(5)

    val side = Modifier.padding(horizontal = 16.dp)
    val groups = month.groupBy { it.day }.entries.sortedByDescending { it.key }
    val budget = s.monthlyBudgetCents

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                PageHeader("Finances", "Devise : ${s.currency}", onBack) {
                    SquareIconButton(
                        if (s.hideAmounts) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        if (s.hideAmounts) "Afficher les montants" else "Masquer les montants",
                        { vm.update { it.copy(hideAmounts = !it.hideAmounts) } }
                    )
                    Spacer(Modifier.width(8.dp))
                    SquareIconButton(Icons.Rounded.FileDownload, "Exporter en CSV", {
                        vm.externalLaunch = true
                        csv.launch("transactions-nahlife.csv")
                    })
                }
            }
            item(key = "months") {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (0 downTo -11).forEach { off ->
                        val m = YearMonth.now().plusMonths(off.toLong())
                        val label = D.monthShortOf(m) + if (m.year != YearMonth.now().year) " " + (m.year % 100) else ""
                        Chip(label, ymOffset == off, { ymOffset = off })
                    }
                }
            }
            item(key = "hero") {
                Reveal(0, side) {
                    GlassCard {
                        Text("Solde de " + D.monthTitle(ym).lowercase(), style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        Text(
                            (if (net < 0) "−" else "") + money(kotlin.math.abs(net)),
                            style = MaterialTheme.typography.displaySmall, color = Os.c.ink, maxLines = 1
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                IconBubble(Icons.Rounded.ArrowDownward, size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Revenus", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                                    Text(money(income), style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 1)
                                }
                            }
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                IconBubble(Icons.Rounded.ArrowUpward, size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Dépenses", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                                    Text(money(expense), style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
            item(key = "limit") {
                Reveal(1, side) {
                    OsCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Limite mensuelle", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
                            GhostButton(if (budget > 0) "Modifier" else "Fixer", { budgetOpen = true })
                        }
                        if (budget > 0) {
                            Spacer(Modifier.height(8.dp))
                            StripedBar(expense / budget.toFloat(), if (expense > budget) Os.c.bad else Os.c.ink)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                money(expense) + " dépensés sur " + money(budget),
                                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                            )
                        } else {
                            Text(
                                "Définissez un plafond pour suivre vos dépenses du mois.",
                                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                            )
                        }
                    }
                }
            }
            if (cats.isNotEmpty()) {
                item(key = "donut") {
                    Reveal(2, side) {
                        OsCard {
                            Text("Répartition des dépenses", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                            Spacer(Modifier.height(14.dp))
                            DonutChart(
                                values = cats.map { it.second / 100f },
                                labels = cats.map { it.first },
                                centerTop = "Total",
                                centerBottom = money(expense)
                            )
                        }
                    }
                }
            }
            if (month.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        "Aucune transaction ce mois-ci",
                        "Notez chaque revenu et chaque dépense pour voir où va votre argent.",
                        actionLabel = "Ajouter une transaction"
                    ) { edit = TxEntity(day = D.today()) }
                }
            } else {
                groups.forEach { (day, list) ->
                    item(key = "d$day") {
                        Column(side) {
                            Row(Modifier.padding(start = 6.dp, bottom = 8.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    D.rel(day, fmt), style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft,
                                    modifier = Modifier.weight(1f)
                                )
                                val dayNet = list.sumOf { if (it.type == 1) it.amountCents else -it.amountCents }
                                Text(
                                    (if (dayNet < 0) "−" else "+") + money(kotlin.math.abs(dayNet)),
                                    style = MaterialTheme.typography.labelLarge, color = Os.c.inkSoft
                                )
                            }
                            OsCard {
                                list.forEachIndexed { i, t ->
                                    if (i > 0) RowDivider()
                                    Row(
                                        Modifier.fillMaxWidth().pressable { edit = t }.padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            Modifier.size(42.dp).clip(CircleShape).background(Os.c.surfaceHigh).border(1.dp, Os.c.line, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                (t.category.ifBlank { if (t.type == 1) "R" else "D" }).take(1).uppercase(),
                                                style = MaterialTheme.typography.titleSmall, color = Os.c.ink
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                t.description.ifBlank { t.category.ifBlank { if (t.type == 1) "Revenu" else "Dépense" } },
                                                style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 1
                                            )
                                            Text(
                                                t.category.ifBlank { if (t.type == 1) "Revenu" else "Dépense" },
                                                style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, maxLines = 1
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            (if (t.type == 1) "+" else "−") + money(t.amountCents),
                                            style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        AddFab({ edit = TxEntity(day = D.today()) }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    if (budgetOpen) {
        var text by remember { mutableStateOf(if (s.monthlyBudgetCents > 0) Money.plain(s.monthlyBudgetCents) else "") }
        EditorSheet(
            title = "Limite de dépenses mensuelle",
            onDismiss = { budgetOpen = false },
            saveEnabled = text.isBlank() || Money.parse(text) != null,
            onSave = {
                vm.update { it.copy(monthlyBudgetCents = Money.parse(text) ?: 0L) }
                budgetOpen = false
            }
        ) {
            Field(text, { text = it }, "Montant maximum par mois (${s.currency})", keyboard = KeyboardType.Decimal, capitalize = false)
            Text("Laissez vide pour retirer la limite.", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
    }

    edit?.let { t ->
        var type by remember { mutableStateOf(t.type) }
        var amount by remember { mutableStateOf(if (t.id == 0L) "" else Money.plain(t.amountCents)) }
        var category by remember { mutableStateOf(t.category) }
        var description by remember { mutableStateOf(t.description) }
        var day by remember { mutableStateOf(t.day) }
        var projectId by remember { mutableStateOf(t.projectId) }
        val cents = Money.parse(amount)
        EditorSheet(
            title = if (t.id == 0L) "Nouvelle transaction" else "Modifier la transaction",
            onDismiss = { edit = null },
            saveEnabled = cents != null && cents > 0,
            onSave = {
                vm.save(t.copy(type = type, amountCents = cents ?: 0L, category = category.trim(), description = description.trim(), day = day, projectId = projectId))
                edit = null
            },
            onDelete = if (t.id != 0L) ({ vm.deleteTx(t.id); edit = null }) else null
        ) {
            ChipRow {
                Chip("Dépense", type == 0, { type = 0 })
                Chip("Revenu", type == 1, { type = 1 })
            }
            Field(amount, { amount = it }, "Montant (${s.currency})", keyboard = KeyboardType.Decimal, capitalize = false)
            Field(category, { category = it }, "Catégorie")
            ChipRow { (if (type == 1) L.INCOME else L.EXPENSE).forEach { c -> Chip(c, category == c, { category = c }) } }
            Field(description, { description = it }, "Description")
            DateField("Date", day, { if (it != null) day = it }, allowClear = false)
            PickerField("Projet lié", projects.map { it.id to it.name }, projectId) { projectId = it }
        }
    }
}
