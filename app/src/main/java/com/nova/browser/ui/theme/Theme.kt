package com.nova.browser.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nova.browser.data.ThemeManager

/** True when the monochrome dark scheme is active. */
val LocalNovaDark = staticCompositionLocalOf { true }

private val DarkColors = darkColorScheme(
    primary = TextHi,
    onPrimary = Ink,
    primaryContainer = Ink3,
    onPrimaryContainer = TextHi,
    secondary = TextMid,
    onSecondary = Ink,
    secondaryContainer = Ink3,
    onSecondaryContainer = TextHi,
    tertiary = TextMid,
    onTertiary = Ink,
    background = Ink,
    onBackground = TextHi,
    surface = Ink,
    onSurface = TextHi,
    surfaceVariant = Ink2,
    onSurfaceVariant = TextMid,
    surfaceContainerLowest = Ink,
    surfaceContainerLow = Ink1,
    surfaceContainer = Ink1,
    surfaceContainerHigh = Ink2,
    surfaceContainerHighest = Ink3,
    outline = Line,
    outlineVariant = LineSoft,
    error = Color(0xFFE5484D),
    onError = Color.White,
    scrim = Scrim,
)

private val LightColors = lightColorScheme(
    primary = PaperTextHi,
    onPrimary = Paper1,
    primaryContainer = Paper2,
    onPrimaryContainer = PaperTextHi,
    secondary = PaperTextMid,
    onSecondary = Paper1,
    secondaryContainer = Paper2,
    onSecondaryContainer = PaperTextHi,
    tertiary = PaperTextMid,
    onTertiary = Paper1,
    background = Paper,
    onBackground = PaperTextHi,
    surface = Paper1,
    onSurface = PaperTextHi,
    surfaceVariant = Paper2,
    onSurfaceVariant = PaperTextMid,
    surfaceContainerLowest = Paper1,
    surfaceContainerLow = Paper,
    surfaceContainer = Paper1,
    surfaceContainerHigh = Paper2,
    surfaceContainerHighest = Paper2,
    outline = PaperLine,
    outlineVariant = PaperLine,
    error = Color(0xFFD93B3B),
    onError = Color.White,
    scrim = PaperScrim,
)

val NovaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Page background: a soft top-lit gradient, near-black in dark mode. */
@Composable
fun novaScreenBrush(): Brush {
    val dark = LocalNovaDark.current
    return if (dark) {
        Brush.verticalGradient(
            0f to Color(0xFF101012),
            0.45f to Ink1,
            1f to Ink,
        )
    } else {
        Brush.verticalGradient(
            0f to Paper1,
            0.5f to Paper,
            1f to Color(0xFFF0F0F2),
        )
    }
}

/** Fade used under the top bar and above the bottom bar so content slides under. */
@Composable
fun novaTopScrim(): Brush {
    val dark = LocalNovaDark.current
    return Brush.verticalGradient(
        0f to if (dark) Color(0xF2000000) else Color(0xF2FFFFFF),
        1f to Color.Transparent,
    )
}

@Composable
fun novaBottomScrim(): Brush {
    val dark = LocalNovaDark.current
    return Brush.verticalGradient(
        0f to Color.Transparent,
        1f to if (dark) Color(0xF2000000) else Color(0xF2FFFFFF),
    )
}

/** Translucent white (dark) / black (light) wash for glass chips and rows. */
@Composable
fun novaGlass(strong: Boolean = false): Color {
    val dark = LocalNovaDark.current
    return when {
        dark && strong -> Glass10
        dark -> Glass06
        strong -> PaperGlass10
        else -> PaperGlass06
    }
}

@Composable
fun NovaTheme(
    darkTheme: Boolean = ThemeManager.mode == ThemeManager.Mode.DARK,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalNovaDark provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = NovaTypography,
            shapes = NovaShapes,
            content = content,
        )
    }
}
