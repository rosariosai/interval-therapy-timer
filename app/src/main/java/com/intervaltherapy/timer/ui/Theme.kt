package com.intervaltherapy.timer.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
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
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalExtras provides if (dark) DarkExtras else LightExtras) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
