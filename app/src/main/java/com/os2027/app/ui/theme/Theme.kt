package com.os2027.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Identité visuelle : verre dépoli sur ciel pastel. Cartes translucides, boutons noirs en pilule,
 * grande typographie sans-serif, un dégradé irisé réservé à la carte principale.
 */
enum class AccentChoice(val label: String, val light: Color, val dark: Color) {
    Encre("Encre", Color(0xFF0B0D10), Color(0xFFF2F5F7)),
    Ardoise("Ardoise", Color(0xFF3D4953), Color(0xFFC4CDD3)),
    Brume("Brume", Color(0xFF74828C), Color(0xFFA3AEB6))
}

@Immutable
class OsPalette(
    val dark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val solid: Color,        // fond opaque (feuilles, boîtes de dialogue)
    val surface: Color,      // verre : blanc translucide
    val surfaceHigh: Color,  // voile discret (pistes de progression, pastilles)
    val outline: Color,      // liseré de verre
    val line: Color,         // traits fins et bordures de champs
    val ink: Color,
    val inkSoft: Color,
    val accent: Color,
    val onAccent: Color,
    val good: Color,
    val warn: Color,
    val bad: Color,
    val purple: Color,
    val teal: Color
) {
    val bg: Color get() = bgMid
}

val LocalOs = staticCompositionLocalOf<OsPalette> { error("OsTheme manquant") }
val LocalDateFmt = compositionLocalOf { "dd/MM/yyyy" }
val LocalCurrency = compositionLocalOf { "MGA" }
val LocalHide = compositionLocalOf { false }

object Os {
    val c: OsPalette
        @Composable @ReadOnlyComposable get() = LocalOs.current
}

private val AppTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 52.sp, lineHeight = 56.sp, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 42.sp, lineHeight = 46.sp, letterSpacing = (-1).sp),
    displaySmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 27.sp, lineHeight = 33.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun OsTheme(dark: Boolean, accent: AccentChoice, content: @Composable () -> Unit) {
    val a = if (dark) accent.dark else accent.light
    val p = if (dark) {
        OsPalette(
            dark = true, bgTop = Color(0xFF090C0F), bgMid = Color(0xFF0F1418), bgBottom = Color(0xFF161D22),
            solid = Color(0xFF171D22), surface = Color(0x24FFFFFF), surfaceHigh = Color(0x1FFFFFFF),
            outline = Color(0x2EFFFFFF), line = Color(0x38FFFFFF),
            ink = Color(0xFFF2F5F7), inkSoft = Color(0xFF97A3AB),
            accent = a, onAccent = Color(0xFF0B0D10),
            good = Color(0xFFE6EAED), warn = Color(0xFFA3AEB6), bad = Color(0xFFE07A6E),
            purple = Color(0xFFF2F5F7), teal = Color(0xFF76828A)
        )
    } else {
        OsPalette(
            dark = false, bgTop = Color(0xFFB9CFD9), bgMid = Color(0xFFD9E6EB), bgBottom = Color(0xFFEEF3F5),
            solid = Color(0xFFFFFFFF), surface = Color(0xA6FFFFFF), surfaceHigh = Color(0x12000000),
            outline = Color(0xD9FFFFFF), line = Color(0x24000000),
            ink = Color(0xFF0B0D10), inkSoft = Color(0xFF5E6A72),
            accent = a, onAccent = Color(0xFFFFFFFF),
            good = Color(0xFF1F2328), warn = Color(0xFF69727B), bad = Color(0xFF9B3B32),
            purple = Color(0xFF0B0D10), teal = Color(0xFF8B979F)
        )
    }
    val container = if (dark) Color(0xFF1E2D40) else Color(0xFFE9EEF3)
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            primaryContainer = container, onPrimaryContainer = p.ink,
            secondary = p.accent, onSecondary = p.onAccent,
            secondaryContainer = container, onSecondaryContainer = p.ink,
            background = p.bgMid, onBackground = p.ink,
            surface = p.solid, onSurface = p.ink,
            surfaceVariant = container, onSurfaceVariant = p.inkSoft,
            outline = p.line, outlineVariant = p.line,
            error = p.bad, surfaceTint = p.accent
        )
    } else {
        lightColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            primaryContainer = container, onPrimaryContainer = p.ink,
            secondary = p.accent, onSecondary = p.onAccent,
            secondaryContainer = container, onSecondaryContainer = p.ink,
            background = p.bgMid, onBackground = p.ink,
            surface = p.solid, onSurface = p.ink,
            surfaceVariant = container, onSurfaceVariant = p.inkSoft,
            outline = p.line, outlineVariant = p.line,
            error = p.bad, surfaceTint = p.accent
        )
    }
    CompositionLocalProvider(LocalOs provides p) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, shapes = AppShapes, content = content)
    }
}
