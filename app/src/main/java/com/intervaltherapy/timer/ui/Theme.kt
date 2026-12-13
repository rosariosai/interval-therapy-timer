package com.intervaltherapy.timer.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.intervaltherapy.timer.R
import com.intervaltherapy.timer.data.Palette

// ---- Brand colours (from the design system) ---------------------------------------------------
val BrandTeal = Color(0xFF2A9D8F)
val SoftSand = Color(0xFFF7F5F0)
val ExerciseGreen = Color(0xFF4CAF50)
val PauseCoral = Color(0xFFE76F51)

/** Phase colours and card surfaces that Material 3 has no slot for. */
@Immutable
class ExtraColors(
    val exercise: Color,
    val exerciseSurface: Color,
    val exerciseText: Color,
    val pause: Color,
    val pauseSurface: Color,
    val pauseText: Color,
    val card: Color,
    val cardInner: Color,
    val brandTeal: Color,
    val isDark: Boolean,
    /** Accent for thin icons and outlines on the page background; same as [brandTeal] unless that is too pale. */
    val accentInk: Color = brandTeal,
)

private val LightExtras = ExtraColors(
    exercise = ExerciseGreen,
    exerciseSurface = Color(0xFFE8F5E9),
    exerciseText = Color(0xFF005313),
    pause = PauseCoral,
    pauseSurface = Color(0xFFFFEDE9),
    pauseText = Color(0xFF83260E),
    card = Color.White,
    cardInner = Color(0xFFF2F1EC),
    brandTeal = BrandTeal,
    isDark = false,
)

private val DarkExtras = ExtraColors(
    exercise = ExerciseGreen,
    exerciseSurface = Color(0xFF0D2612),
    exerciseText = Color(0xFFC8FFC0),
    pause = PauseCoral,
    pauseSurface = Color(0xFF2E120B),
    pauseText = Color(0xFFFFDAD2),
    card = Color(0xFF1E2523),
    cardInner = Color(0xFF273330),
    brandTeal = Color(0xFF51BCAD),
    isDark = true,
)

val LocalExtras = staticCompositionLocalOf { LightExtras }

private val LightScheme = lightColorScheme(
    primary = BrandTeal,
    onPrimary = Color(0xFF00201C),
    primaryContainer = Color(0xFF8CF5E4),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = Color(0xFF006A60),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDEFEB),
    onSecondaryContainer = Color(0xFF00201C),
    background = SoftSand,
    onBackground = Color(0xFF171D1B),
    surface = SoftSand,
    onSurface = Color(0xFF171D1B),
    surfaceVariant = Color(0xFFDFE4E1),
    onSurfaceVariant = Color(0xFF424846),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F1EC),
    surfaceContainer = Color(0xFFE4E2DD),
    surfaceContainerHigh = Color(0xFFDFE4E1),
    outline = Color(0xFF737876),
    outlineVariant = Color(0xFFC8C6C2),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF51BCAD),
    onPrimary = Color(0xFF00201C),
    primaryContainer = Color(0xFF005048),
    onPrimaryContainer = Color(0xFFB4FFF2),
    secondary = Color(0xFF8CF5E4),
    onSecondary = Color(0xFF00201C),
    secondaryContainer = Color(0xFF273330),
    onSecondaryContainer = Color(0xFFB4FFF2),
    background = Color(0xFF121716),
    onBackground = Color(0xFFE4E2DD),
    surface = Color(0xFF121716),
    onSurface = Color(0xFFE4E2DD),
    surfaceVariant = Color(0xFF273330),
    onSurfaceVariant = Color(0xFFA7ACAA),
    surfaceContainerLowest = Color(0xFF0C100F),
    surfaceContainerLow = Color(0xFF171D1B),
    surfaceContainer = Color(0xFF1E2523),
    surfaceContainerHigh = Color(0xFF273330),
    outline = Color(0xFF8C9290),
    outlineVariant = Color(0xFF3D4947),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)


// ---- Colour sets from the Stitch redesign (2026-12-13): Lazio, Roma, Sunlit Linen, Nordic Mist ----
private fun c(hex: Long) = Color(0xFF000000 or hex)

/** One colour set in one brightness. Order follows the Material tokens in the spec. */
private class Tokens(
    val primary: Long, val onPrimary: Long, val primaryContainer: Long, val onPrimaryContainer: Long,
    val secondary: Long, val onSecondary: Long, val secondaryContainer: Long, val onSecondaryContainer: Long,
    val background: Long, val onBackground: Long, val surfaceVariant: Long, val onSurfaceVariant: Long,
    val card: Long, val cardInner: Long, val outline: Long, val outlineVariant: Long, val accent: Long,
)

private fun schemeOf(t: Tokens, dark: Boolean): ColorScheme {
    val error = if (dark) c(0xFFB4AB) else c(0xBA1A1A)
    val onError = if (dark) c(0x690005) else Color.White
    return if (dark) darkColorScheme(
        primary = c(t.primary), onPrimary = c(t.onPrimary), primaryContainer = c(t.primaryContainer), onPrimaryContainer = c(t.onPrimaryContainer),
        secondary = c(t.secondary), onSecondary = c(t.onSecondary), secondaryContainer = c(t.secondaryContainer), onSecondaryContainer = c(t.onSecondaryContainer),
        background = c(t.background), onBackground = c(t.onBackground), surface = c(t.background), onSurface = c(t.onBackground),
        surfaceVariant = c(t.surfaceVariant), onSurfaceVariant = c(t.onSurfaceVariant),
        surfaceContainerLowest = c(t.card), surfaceContainerLow = c(t.cardInner), surfaceContainer = c(t.surfaceVariant), surfaceContainerHigh = c(t.surfaceVariant),
        outline = c(t.outline), outlineVariant = c(t.outlineVariant), error = error, onError = onError,
    ) else lightColorScheme(
        primary = c(t.primary), onPrimary = c(t.onPrimary), primaryContainer = c(t.primaryContainer), onPrimaryContainer = c(t.onPrimaryContainer),
        secondary = c(t.secondary), onSecondary = c(t.onSecondary), secondaryContainer = c(t.secondaryContainer), onSecondaryContainer = c(t.onSecondaryContainer),
        background = c(t.background), onBackground = c(t.onBackground), surface = c(t.background), onSurface = c(t.onBackground),
        surfaceVariant = c(t.surfaceVariant), onSurfaceVariant = c(t.onSurfaceVariant),
        surfaceContainerLowest = c(t.card), surfaceContainerLow = c(t.cardInner), surfaceContainer = c(t.surfaceVariant), surfaceContainerHigh = c(t.surfaceVariant),
        outline = c(t.outline), outlineVariant = c(t.outlineVariant), error = error, onError = onError,
    )
}

private val LazioLight = Tokens(0x87D8F7, 0x0B2A44, 0x15366F, 0xFFFFFF, 0x15366F, 0xFFFFFF, 0xD9E8F7, 0x0B2A44, 0xF2F8FC, 0x12212E, 0xE1EEF7, 0x3D4E5E, 0xFFFFFF, 0xF5FAFD, 0x15366F, 0xBDD2E4, 0x15366F)
private val LazioDark = Tokens(0x87D8F7, 0x0B2A44, 0x15366F, 0xE8F4FC, 0xAFC6FF, 0x092E67, 0x1D2F45, 0xD8E6F5, 0x09141F, 0xE6EFF7, 0x1D2B38, 0xB8C7D6, 0x13202E, 0x1A2A3B, 0x87D8F7, 0x2D4257, 0x87D8F7)
private val RomaLight = Tokens(0x8E1F2F, 0xFFFFFF, 0x6E1624, 0xFBF3E4, 0x795900, 0xFFFFFF, 0xEFE3CE, 0x2A1410, 0xFBF3E4, 0x2A1410, 0xF2E5CE, 0x57413D, 0xFFFFFF, 0xFDF8EE, 0x8E1F2F, 0xDEC9B8, 0x8E1F2F)
private val RomaDark = Tokens(0xF09CA6, 0x4A0913, 0x8E1F2F, 0xFBF3E4, 0xF0BC42, 0x3A2900, 0x3B2D2A, 0xF5E6D8, 0x1A100E, 0xF5E6D8, 0x33221F, 0xD4BEB9, 0x261916, 0x30201C, 0xF09CA6, 0x4D3733, 0xF0BC42)
private val LinenLight = Tokens(0x6E4E2E, 0xFFFFFF, 0xF3E3D0, 0x3B2510, 0x845400, 0xFFFFFF, 0xEDE2D4, 0x2D2116, 0xFAF5EC, 0x201A14, 0xEFE6D8, 0x4F453C, 0xFFFFFF, 0xFBF7F0, 0x6E4E2E, 0xD5C6B4, 0x6E4E2E)
private val LinenDark = Tokens(0xE6BE94, 0x3E260D, 0x593B1D, 0xFCEAD6, 0xF2BC6B, 0x422A00, 0x352C24, 0xEDE0D4, 0x17120D, 0xEDE0D6, 0x2C241D, 0xCFC2B6, 0x221B15, 0x2C231C, 0xE6BE94, 0x4A3F35, 0xF2BC6B)
private val MistLight = Tokens(0x2B4560, 0xFFFFFF, 0xDCE7F3, 0x13293F, 0x3E6184, 0xFFFFFF, 0xE4ECF4, 0x182B3E, 0xF2F5F9, 0x151C24, 0xE3EAF2, 0x434C56, 0xFFFFFF, 0xF7FAFC, 0x2B4560, 0xC2CDD9, 0x2B4560)
private val MistDark = Tokens(0xAFC9EA, 0x142D47, 0x2B4560, 0xE2ECF7, 0x94B7DB, 0x0F2A44, 0x212D3B, 0xD8E4F0, 0x0C141B, 0xDBE3EE, 0x1C2632, 0xB8C4D0, 0x15202B, 0x1D2A38, 0xAFC9EA, 0x354352, 0xAFC9EA)

private fun tokensFor(p: Palette, dark: Boolean): Tokens? = when (p) {
    Palette.TEAL -> null
    Palette.LAZIO -> if (dark) LazioDark else LazioLight
    Palette.ROMA -> if (dark) RomaDark else RomaLight
    Palette.LINEN -> if (dark) LinenDark else LinenLight
    Palette.MIST -> if (dark) MistDark else MistLight
}

/** Phase colours of the redesign (shared by every set except the original Classic one). */
private fun phaseExtras(dark: Boolean, t: Tokens) = ExtraColors(
    exercise = if (dark) c(0x4CAF50) else c(0x2E8B3C),
    exerciseSurface = if (dark) c(0x0F2612) else c(0xEBF5EB),
    exerciseText = if (dark) c(0xC8F7CE) else c(0x0C3B14),
    pause = if (dark) c(0xF07352) else c(0xE05A36),
    pauseSurface = if (dark) c(0x29130D) else c(0xFDF0EC),
    pauseText = if (dark) c(0xFFDCD2) else c(0x5C1D0C),
    card = c(t.card), cardInner = c(t.cardInner), brandTeal = c(t.primary), isDark = dark, accentInk = c(t.accent),
)

private fun schemeFor(p: Palette, dark: Boolean): ColorScheme =
    tokensFor(p, dark)?.let { schemeOf(it, dark) } ?: if (dark) DarkScheme else LightScheme

private fun extrasFor(p: Palette, dark: Boolean): ExtraColors =
    tokensFor(p, dark)?.let { phaseExtras(dark, it) } ?: if (dark) DarkExtras else LightExtras

/** Two swatch colours (fill, accent) of a set, shown in the colour chooser. */
fun paletteSwatch(p: Palette): Pair<Color, Color> = when (p) {
    Palette.TEAL -> BrandTeal to c(0x006A60)
    Palette.LAZIO -> c(0x87D8F7) to c(0x15366F)
    Palette.ROMA -> c(0x8E1F2F) to c(0xF0BC42)
    Palette.LINEN -> c(0x6E4E2E) to c(0xC88A2E)
    Palette.MIST -> c(0x2B4560) to c(0x3E6184)
}

// ---- Typography: Poppins ----------------------------------------------------------------------
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

private fun style(size: Int, line: Int, weight: FontWeight, spacing: Double = 0.0) = TextStyle(
    fontFamily = Poppins,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = spacing.sp,
)

private val AppTypography = Typography(
    displayLarge = style(64, 72, FontWeight.Bold, -1.0),
    displayMedium = style(44, 52, FontWeight.Bold, -0.5),
    displaySmall = style(32, 38, FontWeight.Bold, -0.25),
    headlineLarge = style(28, 36, FontWeight.SemiBold, -0.25),
    headlineMedium = style(24, 30, FontWeight.SemiBold),
    headlineSmall = style(22, 28, FontWeight.SemiBold),
    titleLarge = style(20, 26, FontWeight.SemiBold),
    titleMedium = style(16, 24, FontWeight.SemiBold, 0.1),
    titleSmall = style(15, 20, FontWeight.SemiBold, 0.1),
    bodyLarge = style(16, 24, FontWeight.Normal, 0.15),
    bodyMedium = style(14, 20, FontWeight.Normal, 0.25),
    bodySmall = style(13, 18, FontWeight.Normal, 0.3),
    labelLarge = style(15, 20, FontWeight.SemiBold, 0.1),
    labelMedium = style(13, 18, FontWeight.Medium, 0.3),
    labelSmall = style(12, 16, FontWeight.Medium, 0.3),
)

/** Poppins with tabular figures, so digits never jitter while counting. */
fun timerStyle(sizeSp: Int, weight: FontWeight = FontWeight.Bold) = TextStyle(
    fontFamily = Poppins,
    fontSize = sizeSp.sp,
    lineHeight = (sizeSp * 1.1f).sp,
    fontWeight = weight,
    fontFeatureSettings = "tnum",
)

@Composable
fun AppTheme(dark: Boolean, palette: Palette = Palette.TEAL, content: @Composable () -> Unit) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalExtras provides extrasFor(palette, dark)) {
        MaterialTheme(
            colorScheme = schemeFor(palette, dark),
            typography = AppTypography,
            content = content,
        )
    }
}
