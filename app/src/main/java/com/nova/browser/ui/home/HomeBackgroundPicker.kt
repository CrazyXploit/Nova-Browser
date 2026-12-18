package com.nova.browser.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nova.browser.data.HomeBackgroundManager
import com.nova.browser.ui.components.Hairline
import com.nova.browser.ui.components.NovaSheet
import com.nova.browser.ui.components.SheetHeader

@Composable
fun HomeBackgroundPicker(
    current: HomeBackgroundManager.Preset,
    onPick: (HomeBackgroundManager.Preset) -> Unit,
    onDismiss: () -> Unit,
) {
    NovaSheet(onDismiss = onDismiss) {
        SheetHeader(
            title = "Background",
            subtitle = "A faint gradient behind the home screen",
            onClose = onDismiss,
        )
        Hairline(Modifier.padding(horizontal = 22.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
            HomeBackgroundManager.Preset.entries
                .chunked(4)
                .forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        row.forEach { preset ->
                            Swatch(
                                preset = preset,
                                selected = preset == current,
                                onClick = { onPick(preset) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
        }
    }
}

@Composable
private fun Swatch(
    preset: HomeBackgroundManager.Preset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(previewBrush(preset))
                .border(
                    width = if (selected) 1.8.dp else 0.7.dp,
                    color = if (selected) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                ),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = preset.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun previewBrush(preset: HomeBackgroundManager.Preset): Brush {
    val top = when (preset) {
        HomeBackgroundManager.Preset.NOVA -> Color(0xFF15151A)
        HomeBackgroundManager.Preset.OCEAN -> Color(0xFF0E1518)
        HomeBackgroundManager.Preset.SUNSET -> Color(0xFF181312)
        HomeBackgroundManager.Preset.FOREST -> Color(0xFF101512)
        HomeBackgroundManager.Preset.MONO -> Color(0xFF141414)
        HomeBackgroundManager.Preset.COSMIC -> Color(0xFF0F0E16)
        HomeBackgroundManager.Preset.SOLID -> Color(0xFF2A2A2E)
    }
    return Brush.verticalGradient(0f to top, 1f to Color.Black)
}
