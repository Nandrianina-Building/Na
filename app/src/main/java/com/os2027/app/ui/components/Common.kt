@file:OptIn(ExperimentalMaterial3Api::class)

package com.os2027.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.theme.LocalCurrency
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.LocalHide
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import com.os2027.app.util.Money

// ---------------------------------------------------------------- Structure

@Composable
fun PageHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            SquareIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Retour", onBack, Modifier.padding(end = 10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineLarge, color = Os.c.ink)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
            }
        }
        actions()
    }
}

@Composable
fun OsCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    container: Color = Os.c.surface,
    border: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    var m = modifier.fillMaxWidth()
    if (onClick != null) m = m.pressable(onClick)
    m = m.clip(shape).background(container)
    if (border) m = m.border(BorderStroke(1.dp, Os.c.outline), shape)
    Column(m.padding(16.dp), content = content)
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = Os.c.inkSoft,
        modifier = modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
fun EmptyState(
    title: String,
    hint: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = Os.c.ink, textAlign = TextAlign.Center)
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(8.dp))
            AppButton(actionLabel, onAction)
        }
    }
}

// ---------------------------------------------------------------- Boutons et puces

@Composable
fun AppButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = Os.c.accent,
            contentColor = Os.c.onAccent,
            disabledContainerColor = Os.c.surfaceHigh,
            disabledContentColor = Os.c.inkSoft
        )
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, danger: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = if (danger) Os.c.bad else Os.c.ink,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    )
}

@Composable
fun AddFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = Os.c.accent,
        contentColor = Os.c.onAccent,
        shape = CircleShape
    ) { Icon(Icons.Rounded.Add, "Ajouter") }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val bg by animateColorAsState(if (selected) Os.c.accent else Os.c.surface, tween(200), label = "chipBg")
    val fg by animateColorAsState(if (selected) Os.c.onAccent else Os.c.ink, tween(200), label = "chipFg")
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = fg,
        modifier = modifier
            .pressable(onClick)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, if (selected) Os.c.accent else Os.c.outline, RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}
@Composable
fun ChipRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun CheckDot(done: Boolean, onClick: () -> Unit) {
    val fill by animateColorAsState(if (done) Os.c.accent else Color.Transparent, tween(180), label = "dot")
    val tick by animateFloatAsState(if (done) 1f else 0f, spring(0.55f, 500f), label = "tick")
    Box(
        Modifier
            .size(26.dp)
            .pressable(onClick)
            .clip(CircleShape)
            .background(fill)
            .border(2.dp, if (done) Os.c.accent else Os.c.inkSoft.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Rounded.Check, null, tint = Os.c.onAccent,
            modifier = Modifier.size(16.dp).graphicsLayer { scaleX = tick; scaleY = tick; alpha = tick.coerceIn(0f, 1f) }
        )
    }
}
@Composable
fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, hint: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink)
            if (hint != null) Text(hint, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Os.c.accent, checkedThumbColor = Os.c.onAccent)
        )
    }
}

// ---------------------------------------------------------------- Champs

@Composable
fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboard: KeyboardType = KeyboardType.Text,
    capitalize: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboard,
            capitalization = if (capitalize) KeyboardCapitalization.Sentences else KeyboardCapitalization.None
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Os.c.ink,
            unfocusedBorderColor = Os.c.line,
            focusedLabelColor = Os.c.ink,
            cursorColor = Os.c.accent,
            focusedTextColor = Os.c.ink,
            unfocusedTextColor = Os.c.ink
        )
    )
}

@Composable
private fun PickerBox(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit, trailing: @Composable () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, Os.c.line, shape)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink)
        }
        trailing()
    }
}

@Composable
fun DateField(label: String, day: Long?, onChange: (Long?) -> Unit, allowClear: Boolean = true) {
    var open by remember { mutableStateOf(false) }
    val fmt = LocalDateFmt.current
    PickerBox(
        label = label,
        value = if (day == null) "Non définie" else D.fmt(day, fmt),
        onClick = { open = true }
    ) {
        if (day != null && allowClear) {
            IconButton(onClick = { onChange(null) }) { Icon(Icons.Rounded.Close, "Effacer", tint = Os.c.inkSoft) }
        } else {
            Icon(Icons.Rounded.Event, null, tint = Os.c.inkSoft, modifier = Modifier.padding(end = 8.dp))
        }
    }
    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = D.dayToMillis(day ?: D.today()))
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onChange(D.millisToDay(it)) }
                    open = false
                }) { Text("Valider") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Annuler") } }
        ) { DatePicker(state = state) }
    }
}

@Composable
fun PickerField(label: String, options: List<Pair<Long, String>>, selected: Long?, onSelect: (Long?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second ?: "Aucun"
    Box {
        PickerBox(label = label, value = current, onClick = { open = true }) {
            Icon(Icons.Rounded.ArrowDropDown, null, tint = Os.c.inkSoft, modifier = Modifier.padding(end = 8.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Aucun") }, onClick = { onSelect(null); open = false })
            options.forEach { (id, name) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { onSelect(id); open = false })
            }
        }
    }
}

// ---------------------------------------------------------------- Feuille d'édition

@Composable
fun EditorSheet(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    saveLabel: String = "Enregistrer",
    onDelete: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var confirm by remember { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Os.c.solid,
        contentColor = Os.c.ink
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Os.c.ink)
            content()
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppButton(saveLabel, onSave, Modifier.weight(1f), enabled = saveEnabled)
                if (onDelete != null) {
                    Spacer(Modifier.width(8.dp))
                    GhostButton("Supprimer", { confirm = true }, danger = true)
                }
            }
        }
    }
    if (confirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Supprimer définitivement ?") },
            text = { Text("Cette action ne peut pas être annulée.") },
            confirmButton = {
                TextButton(onClick = { confirm = false; onDelete() }) { Text("Supprimer", color = Os.c.bad) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Annuler") } }
        )
    }
}

// ---------------------------------------------------------------- Graphiques

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = Os.c.accent, height: Dp = 8.dp) {
    val p = animatedFraction(progress)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Os.c.surfaceHigh)
    ) {
        Box(
            Modifier
                .fillMaxWidth(p)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}
@Composable
fun Ring(
    progress: Float,
    diameter: Dp,
    stroke: Dp,
    track: Color,
    color: Color,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val inset = w / 2f
            val area = Size(this.size.width - w, this.size.height - w)
            drawArc(
                color = track, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = area, style = Stroke(width = w)
            )
            drawArc(
                color = color, startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f), useCenter = false,
                topLeft = Offset(inset, inset), size = area, style = Stroke(width = w, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

@Composable
fun BarChart(
    series: List<List<Float>>,
    colors: List<Color>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    height: Dp = 120.dp
) {
    if (labels.isEmpty() || series.isEmpty()) return
    val max = (series.flatten().maxOrNull() ?: 0f).coerceAtLeast(1f)
    val n = labels.size
    val baseline = Os.c.line
    val reveal = rememberReveal(series.flatten().hashCode())
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val groupW = this.size.width / n
            val barW = (groupW * 0.64f) / series.size
            drawRoundRect(
                color = baseline, topLeft = Offset(0f, this.size.height - 2f),
                size = Size(this.size.width, 2f), cornerRadius = CornerRadius(1f, 1f)
            )
            series.forEachIndexed { si, values ->
                values.forEachIndexed { i, v ->
                    if (v > 0f) {
                        val h = (((v / max) * (this.size.height - 4f)) * reveal.value).coerceAtLeast(4f)
                        val x = i * groupW + groupW * 0.18f + si * barW
                        drawRoundRect(
                            color = colors[si], topLeft = Offset(x, this.size.height - 2f - h),
                            size = Size(barW - 3f, h), cornerRadius = CornerRadius(7f, 7f)
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            labels.forEach {
                Text(
                    it, Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft
                )
            }
        }
    }
}
// ---------------------------------------------------------------- Montants

@Composable
fun moneyFormatter(): (Long) -> String {
    val currency = LocalCurrency.current
    val hide = LocalHide.current
    return { cents -> if (hide) "•••• $currency" else Money.format(cents, currency) }
}

// ---------------------------------------------------------------- Verre et ciel

/** Fond : ciel givré monochrome avec de légers nuages. */
@Composable
fun GlassBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    val c = Os.c
    Box(modifier.background(Brush.verticalGradient(listOf(c.bgTop, c.bgMid, c.bgBottom)))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val a = if (c.dark) 0.06f else 0.65f
            fun cloud(cx: Float, cy: Float, r: Float, alpha: Float) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White.copy(alpha = alpha), Color.Transparent), center = Offset(cx, cy), radius = r),
                    radius = r, center = Offset(cx, cy)
                )
            }
            cloud(w * 0.10f, h * 0.06f, w * 0.65f, a)
            cloud(w * 1.00f, h * 0.20f, w * 0.55f, a * 0.8f)
            cloud(w * 0.30f, h * 0.48f, w * 0.70f, a * 0.40f)
            cloud(w * 0.95f, h * 0.78f, w * 0.60f, a * 0.45f)
        }
        content()
    }
}
/** Grande carte de verre avec un voile satiné argenté. */
@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(30.dp)
    val dark = Os.c.dark
    Box(modifier.fillMaxWidth().clip(shape).background(Os.c.surface).border(1.dp, Os.c.outline, shape)) {
        Canvas(Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            fun blob(cx: Float, cy: Float, r: Float, color: Color, alpha: Float) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), center = Offset(cx, cy), radius = r),
                    radius = r, center = Offset(cx, cy)
                )
            }
            blob(w * 0.90f, h * 0.80f, h * 0.85f, Color.White, if (dark) 0.20f else 0.95f)
            blob(w * 0.74f, h * 0.55f, h * 0.70f, Color(0xFFB2C2CB), if (dark) 0.30f else 0.80f)
            blob(w * 0.97f, h * 0.30f, h * 0.55f, Color(0xFFE6ECEF), if (dark) 0.20f else 0.90f)
            blob(w * 0.62f, h * 1.00f, h * 0.65f, Color(0xFF8499A5), if (dark) 0.35f else 0.50f)
            val silk = Path()
            silk.moveTo(w * 0.42f, h)
            silk.cubicTo(w * 0.62f, h * 0.50f, w * 0.82f, h * 0.95f, w, h * 0.28f)
            drawPath(silk, Color.White.copy(alpha = if (dark) 0.25f else 0.75f), style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round))
            val silk2 = Path()
            silk2.moveTo(w * 0.52f, h)
            silk2.cubicTo(w * 0.70f, h * 0.62f, w * 0.86f, h * 1.0f, w, h * 0.50f)
            drawPath(silk2, Color.White.copy(alpha = if (dark) 0.15f else 0.45f), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
        Column(Modifier.padding(22.dp), content = content)
    }
}
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = Os.c.ink,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Os.c.surface)
            .border(1.dp, Os.c.outline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp)
    )
}

/** Bouton rond avec icône et libellé dessous (raccourcis). */
@Composable
fun CircleAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        Modifier.width(76.dp).pressable(onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(58.dp).clip(CircleShape).background(Os.c.surface).border(1.dp, Os.c.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icon, label, tint = Os.c.ink) }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = Os.c.ink, textAlign = TextAlign.Center, maxLines = 2)
    }
}
// ---------------------------------------------------------------- Style « tableau de bord financier »

fun pct(current: Double, previous: Double): Double? =
    if (previous <= 0.0) null else (current - previous) / previous * 100.0

@Composable
fun SquareIconButton(icon: ImageVector, desc: String, onClick: () -> Unit, modifier: Modifier = Modifier, badge: Boolean = false) {
    Box(
        modifier
            .size(44.dp)
            .pressable(onClick)
            .clip(CircleShape)
            .background(Os.c.surface)
            .border(1.dp, Os.c.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, desc, tint = Os.c.ink, modifier = Modifier.size(21.dp))
        if (badge) {
            Box(Modifier.align(Alignment.TopEnd).padding(11.dp).size(8.dp).clip(CircleShape).background(Os.c.ink))
        }
    }
}
@Composable
fun IconChip(icon: ImageVector) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(Os.c.surface).border(1.dp, Os.c.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = Os.c.ink, modifier = Modifier.size(19.dp)) }
}
@Composable
fun TrendPill(delta: Double, suffix: String, goodWhenUp: Boolean = true) {
    val up = delta >= 0
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (up) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward, null,
            tint = Os.c.ink, modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(String.format(Locale.FRANCE, "%.1f%%", abs(delta)), style = MaterialTheme.typography.labelMedium, color = Os.c.ink)
        Spacer(Modifier.width(6.dp))
        Text(suffix, style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft, maxLines = 1)
    }
}
@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    delta: Double? = null,
    suffix: String = "",
    goodWhenUp: Boolean = true,
    note: String? = null,
    onClick: (() -> Unit)? = null
) {
    OsCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconChip(icon)
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, maxLines = 2, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = Os.c.ink, maxLines = 1)
        Spacer(Modifier.height(8.dp))
        if (delta != null) {
            TrendPill(delta, suffix, goodWhenUp)
        } else if (note != null) {
            Text(note, style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
        }
    }
}

@Composable
fun PeriodPill(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    Box {
        Row(
            Modifier.clip(shape).border(1.dp, Os.c.line, shape).clickable { open = true }
                .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(options[selected], style = MaterialTheme.typography.labelLarge, color = Os.c.ink)
            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = Os.c.ink, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { i, o ->
                DropdownMenuItem(text = { Text(o) }, onClick = { onSelect(i); open = false })
            }
        }
    }
}

/** Barre de progression épaisse sur fond rayé, comme la limite de dépenses mensuelle. */
@Composable
fun StripedBar(progress: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 24.dp) {
    val stripe = Os.c.line
    val p = animatedFraction(progress)
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(Os.c.surfaceHigh)) {
        Canvas(Modifier.fillMaxSize()) {
            val h = this.size.height
            var x = -h
            while (x < this.size.width) {
                drawLine(stripe, Offset(x, h), Offset(x + h, 0f), strokeWidth = 2f)
                x += 12f
            }
        }
        Box(Modifier.fillMaxWidth(p).fillMaxHeight().clip(RoundedCornerShape(50)).background(color))
    }
}
/** Jauge en arc (score sur 100). */
@Composable
fun Gauge(progress: Float, color: Color, label: String, value: String, modifier: Modifier = Modifier) {
    val track = Os.c.surfaceHigh
    val p = animatedFraction(progress)
    Box(modifier.fillMaxWidth().height(176.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(250.dp, 176.dp)) {
            val stroke = 30.dp.toPx()
            val d = this.size.width - stroke
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            val arc = Size(d, d)
            drawArc(track, 160f, 220f, false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            if (p > 0.001f) {
                drawArc(color, 160f, 220f * p, false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Column(Modifier.padding(top = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
            Text(value, style = MaterialTheme.typography.headlineLarge, color = Os.c.ink)
        }
    }
}
private fun niceMax(v: Float): Float {
    if (v <= 0f) return 4f
    val mag = 10f.pow(floor(log10(v.toDouble())).toFloat())
    val n = v / mag
    val nice = when {
        n <= 1f -> 1f
        n <= 2f -> 2f
        n <= 4f -> 4f
        n <= 8f -> 8f
        else -> 10f
    }
    return nice * mag
}

private fun axisLabel(v: Float): String = when {
    v >= 1_000_000f -> String.format(Locale.FRANCE, "%.1fM", v / 1_000_000f)
    v >= 1000f -> (v / 1000f).roundToInt().toString() + "k"
    else -> v.roundToInt().toString()
}

/** Courbes lissées (tracé progressif) avec axe, grille pointillée et infobulle sur le point sélectionné. */
@Composable
fun SmoothLineChart(
    series: List<List<Float>>,
    colors: List<Color>,
    xLabels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    tooltip: (Int) -> String,
    modifier: Modifier = Modifier,
    height: Dp = 160.dp
) {
    val n = xLabels.size
    if (n < 2 || series.isEmpty()) return
    val maxV = niceMax(series.flatten().maxOrNull() ?: 0f)
    val sel = selected.coerceIn(0, n - 1)
    val grid = Os.c.line
    val ink = Os.c.ink
    val tipBg = Os.c.ink
    val tipFg = Os.c.solid
    val dotBg = Os.c.solid
    val reveal = rememberReveal(series.flatten().hashCode())
    fun yOf(v: Float, h: Float): Float = h - (v / maxV) * h * 0.92f - h * 0.04f

    Row(modifier.fillMaxWidth()) {
        Column(Modifier.height(height).padding(end = 8.dp), verticalArrangement = Arrangement.SpaceBetween) {
            for (i in 4 downTo 0) {
                Text(axisLabel(maxV * i / 4f), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
            }
        }
        Column(Modifier.weight(1f)) {
            BoxWithConstraints(Modifier.fillMaxWidth().height(height)) {
                val w = maxWidth
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(n) {
                            detectTapGestures { o -> onSelect((o.x / size.width * (n - 1)).roundToInt().coerceIn(0, n - 1)) }
                        }
                        .pointerInput(n) {
                            detectHorizontalDragGestures { change, _ ->
                                onSelect((change.position.x / size.width * (n - 1)).roundToInt().coerceIn(0, n - 1))
                            }
                        }
                ) {
                    val cw = this.size.width
                    val ch = this.size.height
                    val r = reveal.value
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    for (i in 0..4) {
                        val y = ch * i / 4f
                        drawLine(grid, Offset(0f, y), Offset(cw, y), strokeWidth = 1f, pathEffect = dash)
                    }
                    series.forEachIndexed { si, vals ->
                        val pts = vals.mapIndexed { i, v -> Offset(cw * i / (n - 1).toFloat(), yOf(v, ch)) }
                        val path = Path()
                        path.moveTo(pts[0].x, pts[0].y)
                        for (i in 1 until pts.size) {
                            val a = pts[i - 1]
                            val b = pts[i]
                            val mx = (a.x + b.x) / 2f
                            path.cubicTo(mx, a.y, mx, b.y, b.x, b.y)
                        }
                        if (si == 0) {
                            val fill = Path()
                            fill.addPath(path)
                            fill.lineTo(cw, ch)
                            fill.lineTo(0f, ch)
                            fill.close()
                            drawPath(fill, Brush.verticalGradient(listOf(colors[si].copy(alpha = 0.12f * r), Color.Transparent)))
                        }
                        val measure = PathMeasure()
                        measure.setPath(path, false)
                        val part = Path()
                        measure.getSegment(0f, measure.length * r, part, true)
                        drawPath(part, colors[si], style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    if (r > 0.98f) {
                        val sx = cw * sel / (n - 1).toFloat()
                        drawLine(ink.copy(alpha = 0.55f), Offset(sx, 0f), Offset(sx, ch), strokeWidth = 2f)
                        series.forEachIndexed { si, vals ->
                            val y = yOf(vals[sel], ch)
                            drawCircle(dotBg, 7.dp.toPx(), Offset(sx, y))
                            drawCircle(colors[si], 4.5.dp.toPx(), Offset(sx, y))
                        }
                    }
                }
                val top = series.maxOf { it[sel] }
                val tipY = (height * (1f - (top / maxV) * 0.92f - 0.04f) - 56.dp).coerceAtLeast(0.dp)
                val tipX = (w * (sel / (n - 1).toFloat()) - 55.dp).coerceIn(0.dp, (w - 110.dp).coerceAtLeast(0.dp))
                Text(
                    tooltip(sel),
                    style = MaterialTheme.typography.labelSmall,
                    color = tipFg,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .offset(x = tipX, y = tipY)
                        .graphicsLayer { alpha = reveal.value }
                        .clip(RoundedCornerShape(12.dp))
                        .background(tipBg)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                xLabels.forEach {
                    Text(
                        it, Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft, maxLines = 1
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Animations et identité

/** Appui tactile avec léger effet de rebond. À placer EN PREMIER dans la chaîne de modificateurs. */
fun Modifier.pressable(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, spring(dampingRatio = 0.65f, stiffness = 600f), label = "press")
    this.graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

/** Valeur animée qui part de 0 à la première apparition. */
@Composable
fun animatedFraction(target: Float): Float {
    var goal by remember { mutableStateOf(0f) }
    LaunchedEffect(target) { goal = target.coerceIn(0f, 1f) }
    val v by animateFloatAsState(goal, tween(750, easing = FastOutSlowInEasing), label = "fraction")
    return v
}

/** Animation 0 → 1 relancée à chaque changement de [key] ; lue seulement pendant le dessin. */
@Composable
fun rememberReveal(key: Any?): Animatable<Float, AnimationVector1D> {
    val a = remember { Animatable(0f) }
    LaunchedEffect(key) {
        a.snapTo(0f)
        a.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    return a
}

/** Apparition échelonnée (fondu + légère montée) des premiers blocs d'un écran. */
@Composable
fun Reveal(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var shown by rememberSaveable { mutableStateOf(index > 7) }
    LaunchedEffect(Unit) {
        if (!shown) {
            delay(70L * index)
            shown = true
        }
    }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(420, easing = FastOutSlowInEasing), label = "reveal")
    Box(modifier.graphicsLayer { alpha = a; translationY = (1f - a) * 28f }) { content() }
}

/** Logo NahLife : un N d'un seul trait. */
@Composable
fun NLogo(size: Dp, modifier: Modifier = Modifier, color: Color = Os.c.ink) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val p = Path()
        p.moveTo(w * 0.24f, w * 0.80f)
        p.lineTo(w * 0.24f, w * 0.20f)
        p.lineTo(w * 0.76f, w * 0.80f)
        p.lineTo(w * 0.76f, w * 0.20f)
        drawPath(p, color, style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Panneau blanc à grand arrondi supérieur (liste principale de l'accueil). */
@Composable
fun SheetPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Os.c.solid.copy(alpha = if (Os.c.dark) 0.92f else 0.95f))
            .border(1.dp, Os.c.outline, shape)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.width(44.dp).height(4.dp).clip(RoundedCornerShape(50)).background(Os.c.line))
        Spacer(Modifier.height(12.dp))
        content()
    }
}

/** Histogramme « règle » : une barre noire pour la période choisie, tout le reste en gris (toucher ou glisser). */
@Composable
fun TickBars(
    values: List<Float>,
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    tooltip: (Int) -> String,
    modifier: Modifier = Modifier,
    height: Dp = 64.dp
) {
    val n = labels.size
    if (n == 0 || values.size != n) return
    val maxV = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)
    val sel = selected.coerceIn(0, n - 1)
    val reveal = rememberReveal(values.hashCode())
    val ink = Os.c.ink
    val soft = Os.c.inkSoft
    val perDay = 5
    val fracSel = 0.22f + 0.78f * (values[sel] / maxV)
    Column(modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(height + 44.dp)) {
            val w = maxWidth
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(height)
                    .align(Alignment.BottomStart)
                    .pointerInput(n) {
                        detectTapGestures { o -> onSelect((o.x / size.width * n).toInt().coerceIn(0, n - 1)) }
                    }
                    .pointerInput(n) {
                        detectHorizontalDragGestures { change, _ ->
                            onSelect((change.position.x / size.width * n).toInt().coerceIn(0, n - 1))
                        }
                    }
            ) {
                val ticks = n * perDay
                val slot = this.size.width / ticks
                val barW = slot * 0.46f
                val hh = this.size.height
                for (t in 0 until ticks) {
                    val pos = (t + 0.5f) / perDay - 0.5f
                    val i0 = floor(pos).toInt().coerceIn(0, n - 1)
                    val i1 = (i0 + 1).coerceAtMost(n - 1)
                    val f = (pos - i0).coerceIn(0f, 1f)
                    val v = values[i0] * (1f - f) + values[i1] * f
                    val frac = 0.22f + 0.78f * (v / maxV)
                    val center = (t / perDay == sel) && (t % perDay == perDay / 2)
                    val h = hh * frac * reveal.value * (if (center) 1f else 0.8f)
                    val bw = if (center) barW * 2.2f else barW
                    val x = t * slot + (slot - bw) / 2f
                    drawRoundRect(
                        color = if (center) ink else soft.copy(alpha = 0.30f),
                        topLeft = Offset(x, hh - h), size = Size(bw, h),
                        cornerRadius = CornerRadius(bw / 2f, bw / 2f)
                    )
                }
            }
            val tipX = (w * ((sel + 0.5f) / n) - 46.dp).coerceIn(0.dp, (w - 92.dp).coerceAtLeast(0.dp))
            val tipY = (height * (1f - fracSel) - 2.dp).coerceAtLeast(0.dp)
            Text(
                tooltip(sel),
                style = MaterialTheme.typography.labelSmall,
                color = Os.c.solid,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset(x = tipX, y = tipY)
                    .graphicsLayer { alpha = reveal.value }
                    .clip(RoundedCornerShape(12.dp))
                    .background(ink)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            labels.forEachIndexed { i, l ->
                Text(
                    l, Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == sel) Os.c.ink else Os.c.inkSoft,
                    fontWeight = if (i == sel) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}
