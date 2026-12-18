package com.nova.browser.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.nova.browser.data.HomeBackgroundManager
import com.nova.browser.ui.theme.LocalNovaDark

/**
 * Home wallpaper. Every preset is a near-black monochrome gradient with at most
 * a faint tint, so the chrome on top stays legible.
 */
@Composable
fun HomeBackground(
    preset: HomeBackgroundManager.Preset,
    customColor: Long,
    content: @Composable () -> Unit,
) {
    val dark = LocalNovaDark.current
    val brush = if (dark) darkBrush(preset, customColor) else lightBrush(preset)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush),
    ) {
        content()
    }
}

private fun darkBrush(
    preset: HomeBackgroundManager.Preset,
    customColor: Long,
): Brush {
    val top: Color = when (preset) {
        HomeBackgroundManager.Preset.NOVA -> Color(0xFF15151A)
        HomeBackgroundManager.Preset.OCEAN -> Color(0xFF0E1518)
        HomeBackgroundManager.Preset.SUNSET -> Color(0xFF181312)
        HomeBackgroundManager.Preset.FOREST -> Color(0xFF101512)
        HomeBackgroundManager.Preset.MONO -> Color(0xFF141414)
        HomeBackgroundManager.Preset.COSMIC -> Color(0xFF0F0E16)
        HomeBackgroundManager.Preset.SOLID -> Color(customColor).copy(alpha = 0.22f)
    }
    val mid: Color = when (preset) {
        HomeBackgroundManager.Preset.SOLID -> Color.Black
        else -> Color(0xFF0A0A0B)
    }
    return Brush.verticalGradient(
        0f to top,
        0.55f to mid,
        1f to Color.Black,
    )
}

private fun lightBrush(preset: HomeBackgroundManager.Preset): Brush = Brush.verticalGradient(
    0f to Color(0xFFF4F4F6),
    0.6f to Color(0xFFFAFAFA),
    1f to Color(0xFFFFFFFF),
)
