package com.os2027.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// ============================================================ Navigation interne

/** Onglets segmentés : la pastille noire glisse d'une option à l'autre. */
@Composable
fun SegmentedTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    if (options.isEmpty()) return
    val shape = RoundedCornerShape(50)
    BoxWithConstraints(
        modifier.fillMaxWidth().height(48.dp).clip(shape).background(Os.c.surface)
            .border(1.dp, Os.c.outline, shape).padding(4.dp)
    ) {
        val segW = maxWidth / options.size
        val x by animateDpAsState(segW * selected.coerceIn(0, options.size - 1), spring(dampingRatio = 0.8f, stiffness = 420f), label = "seg")
        Box(Modifier.offset(x = x).width(segW).fillMaxHeight().clip(shape).background(Os.c.ink))
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, o ->
                val fg by animateColorAsState(if (i == selected) Os.c.solid else Os.c.ink, tween(200), label = "segFg")
                Box(Modifier.weight(1f).fillMaxHeight().pressable { onSelect(i) }, contentAlignment = Alignment.Center) {
                    Text(o, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
                }
            }
        }
    }
}

/** Bande de la semaine : touchez un jour pour filtrer, touchez-le encore pour retirer le filtre. */
@Composable
fun WeekStrip(
    selected: Long?,
    onSelect: (Long?) -> Unit,
    marked: Set<Long>,
    weekOffset: Int,
    onWeekChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = D.today()
    val monday = today - (D.date(today).dayOfWeek.value - 1) + 7L * weekOffset
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                D.monthTitle(java.time.YearMonth.from(D.date(monday + 3))),
                style = MaterialTheme.typography.titleSmall, color = Os.c.ink, modifier = Modifier.weight(1f)
            )
            Text(
                "‹", style = MaterialTheme.typography.titleLarge, color = Os.c.ink,
                modifier = Modifier.pressable { onWeekChange(weekOffset - 1) }.padding(horizontal = 14.dp, vertical = 2.dp)
            )
            Text(
                "Auj.", style = MaterialTheme.typography.labelLarge, color = Os.c.ink,
                modifier = Modifier.pressable { onWeekChange(0); onSelect(null) }.padding(horizontal = 6.dp, vertical = 2.dp)
            )
            Text(
                "›", style = MaterialTheme.typography.titleLarge, color = Os.c.ink,
                modifier = Modifier.pressable { onWeekChange(weekOffset + 1) }.padding(horizontal = 14.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 0 until 7) {
                val d = monday + i
                val sel = selected == d
                val bg by animateColorAsState(if (sel) Os.c.ink else Os.c.surface, tween(200), label = "wkBg")
                val fg by animateColorAsState(if (sel) Os.c.solid else Os.c.ink, tween(200), label = "wkFg")
                val shape = RoundedCornerShape(18.dp)
                Column(
                    Modifier
                        .weight(1f)
                        .pressable { onSelect(if (sel) null else d) }
                        .clip(shape)
                        .background(bg)
                        .border(1.dp, if (d == today && !sel) Os.c.ink else Os.c.outline, shape)
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        D.weekdayShort(d).take(3), style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.75f), maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(D.dayOfMonth(d).toString(), style = MaterialTheme.typography.titleMedium, color = fg)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.size(5.dp).clip(CircleShape)
                            .background(if (d in marked) fg else Color.Transparent)
                    )
                }
            }
        }
    }
}

// ============================================================ Lignes et groupes

@Composable
fun IconBubble(icon: ImageVector, modifier: Modifier = Modifier, size: Dp = 42.dp) {
    Box(
        modifier.size(size).clip(CircleShape).background(Os.c.surfaceHigh).border(1.dp, Os.c.line, CircleShape),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = Os.c.ink, modifier = Modifier.size(size * 0.48f)) }
}

/** Ligne de liste : pastille d'icône, titre, sous-titre et contenu à droite. */
@Composable
fun ListRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    var m = modifier.fillMaxWidth()
    if (onClick != null) m = m.pressable(onClick)
    Row(m.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBubble(icon)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 1)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, maxLines = 1)
        }
        Spacer(Modifier.width(8.dp))
        trailing()
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(
                action, style = MaterialTheme.typography.labelLarge, color = Os.c.inkSoft,
                modifier = Modifier.pressable(onAction).padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

/** Petite étiquette : date, catégorie, technologie… */
@Composable
fun Tag(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = if (strong) Os.c.solid else Os.c.ink,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (strong) Os.c.ink else Os.c.surfaceHigh)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    )
}

/** Groupe de réglages : plusieurs lignes dans une même carte de verre. */
@Composable
fun SettingGroup(title: String?, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            Text(
                title, style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
            )
        }
        OsCard(content = content)
    }
}

@Composable
fun SettingRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    chevron: Boolean = false,
    trailing: @Composable () -> Unit = {}
) {
    var m = modifier.fillMaxWidth()
    if (onClick != null) m = m.pressable(onClick)
    Row(m.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBubble(icon, size = 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
        trailing()
        if (chevron) Icon(Icons.Rounded.ChevronRight, null, tint = Os.c.inkSoft)
    }
}

@Composable
fun SwitchRow(icon: ImageVector, title: String, checked: Boolean, onChange: (Boolean) -> Unit, subtitle: String? = null) {
    SettingRow(icon, title, subtitle = subtitle) {
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Os.c.ink, checkedThumbColor = Os.c.solid,
                uncheckedTrackColor = Os.c.surfaceHigh, uncheckedThumbColor = Os.c.inkSoft,
                uncheckedBorderColor = Os.c.line
            )
        )
    }
}

@Composable
fun RowDivider() {
    Box(Modifier.fillMaxWidth().padding(start = 50.dp).height(1.dp).background(Os.c.line.copy(alpha = 0.5f)))
}

/** Tuile de module (grille à deux colonnes). */
@Composable
fun ModuleTile(icon: ImageVector, title: String, hint: String, count: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OsCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, size = 40.dp)
            Spacer(Modifier.weight(1f))
            if (count != null) Tag(count)
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = Os.c.ink, maxLines = 1)
        Text(hint, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft, maxLines = 2, minLines = 2)
    }
}

// ============================================================ Gestes

/** Ligne à faire glisser : vers la droite pour valider, vers la gauche pour la seconde action. */
@Composable
fun SwipeRow(
    rightIcon: ImageVector,
    rightLabel: String,
    onSwipeRight: () -> Unit,
    leftIcon: ImageVector,
    leftLabel: String,
    onSwipeLeft: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    var widthPx by remember { mutableStateOf(1f) }
    val shape = RoundedCornerShape(20.dp)
    Box(modifier.fillMaxWidth().onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }) {
        val o = offset.value
        if (o != 0f) {
            Box(
                Modifier.matchParentSize().clip(shape).background(Os.c.ink),
                contentAlignment = if (o > 0f) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (o > 0f) {
                    Row(Modifier.padding(start = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(rightIcon, null, tint = Os.c.solid)
                        Spacer(Modifier.width(8.dp))
                        Text(rightLabel, style = MaterialTheme.typography.labelLarge, color = Os.c.solid)
                    }
                } else {
                    Row(Modifier.padding(end = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(leftLabel, style = MaterialTheme.typography.labelLarge, color = Os.c.solid)
                        Spacer(Modifier.width(8.dp))
                        Icon(leftIcon, null, tint = Os.c.solid)
                    }
                }
            }
        }
        Box(
            Modifier
                .offset { IntOffset(offset.value.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val v = offset.value
                            val limit = widthPx * 0.28f
                            scope.launch {
                                if (v > limit) {
                                    offset.animateTo(widthPx, tween(180))
                                    onSwipeRight()
                                    offset.snapTo(0f)
                                } else if (v < -limit) {
                                    offset.animateTo(-widthPx, tween(180))
                                    onSwipeLeft()
                                    offset.snapTo(0f)
                                } else {
                                    offset.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 400f))
                                }
                            }
                        },
                        onDragCancel = { scope.launch { offset.animateTo(0f) } },
                        onHorizontalDrag = { change, dx ->
                            change.consume()
                            scope.launch { offset.snapTo((offset.value + dx).coerceIn(-widthPx, widthPx)) }
                        }
                    )
                }
        ) { content() }
    }
}

// ============================================================ Graphiques

/** Anneau de progression animé ; le contenu (pourcentage, texte…) se place au centre. */
@Composable
fun ProgressRing(
    progress: Float,
    diameter: Dp,
    modifier: Modifier = Modifier,
    stroke: Dp = 8.dp,
    color: Color = Os.c.ink,
    content: @Composable () -> Unit = {}
) {
    val p = animatedFraction(progress)
    val track = Os.c.surfaceHigh
    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val area = Size(this.size.width - w, this.size.height - w)
            drawArc(track, 0f, 360f, false, Offset(w / 2f, w / 2f), area, style = Stroke(w))
            if (p > 0.001f) {
                drawArc(color, -90f, 360f * p, false, Offset(w / 2f, w / 2f), area, style = Stroke(w, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

/** Anneau segmenté (répartition) en nuances de gris, avec la légende en dessous. */
@Composable
fun DonutChart(
    values: List<Float>,
    labels: List<String>,
    centerTop: String,
    centerBottom: String,
    modifier: Modifier = Modifier,
    diameter: Dp = 150.dp
) {
    val total = values.sum()
    val reveal = rememberReveal(values.hashCode())
    val ink = Os.c.ink
    val shades = values.indices.map { i -> ink.copy(alpha = (1f - i * 0.17f).coerceAtLeast(0.18f)) }
    val track = Os.c.surfaceHigh
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val w = 22.dp.toPx()
                val area = Size(this.size.width - w, this.size.height - w)
                val tl = Offset(w / 2f, w / 2f)
                drawArc(track, 0f, 360f, false, tl, area, style = Stroke(w))
                if (total > 0f) {
                    var start = -90f
                    values.forEachIndexed { i, v ->
                        val sweep = 360f * (v / total) * reveal.value
                        val gap = if (values.size > 1) 3f else 0f
                        if (sweep > gap) drawArc(shades[i], start, sweep - gap, false, tl, area, style = Stroke(w, cap = StrokeCap.Butt))
                        start += 360f * (v / total) * reveal.value
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(centerTop, style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                Text(centerBottom, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, maxLines = 1)
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            labels.forEachIndexed { i, l ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(shades.getOrElse(i) { ink }))
                    Spacer(Modifier.width(8.dp))
                    Text(l, style = MaterialTheme.typography.bodySmall, color = Os.c.ink, maxLines = 1, modifier = Modifier.weight(1f))
                    if (total > 0f) {
                        Text(
                            (values[i] / total * 100f).roundToInt().toString() + " %",
                            style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft
                        )
                    }
                }
            }
        }
    }
}

/** Barre répartie en segments de gris (statuts d'un module). */
@Composable
fun SplitBar(values: List<Int>, modifier: Modifier = Modifier, height: Dp = 12.dp) {
    val total = values.sum()
    val reveal = rememberReveal(values.hashCode())
    val ink = Os.c.ink
    val track = Os.c.surfaceHigh
    Canvas(modifier.fillMaxWidth().height(height)) {
        drawRoundRect(track, Offset.Zero, this.size, androidx.compose.ui.geometry.CornerRadius(this.size.height / 2f))
        if (total > 0) {
            var x = 0f
            values.forEachIndexed { i, v ->
                if (v > 0) {
                    val w = this.size.width * (v / total.toFloat()) * reveal.value
                    drawRoundRect(
                        ink.copy(alpha = (1f - i * 0.2f).coerceAtLeast(0.2f)), Offset(x, 0f),
                        Size((w - 3f).coerceAtLeast(2f), this.size.height),
                        androidx.compose.ui.geometry.CornerRadius(this.size.height / 2f)
                    )
                    x += w
                }
            }
        }
    }
}
