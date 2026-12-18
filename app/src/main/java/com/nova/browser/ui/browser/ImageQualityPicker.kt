package com.nova.browser.ui.browser

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nova.browser.data.ImageQualityManager
import com.nova.browser.ui.components.Hairline
import com.nova.browser.ui.components.NovaCheckRow
import com.nova.browser.ui.components.NovaSheet
import com.nova.browser.ui.components.NovaToggleRow
import com.nova.browser.ui.components.SectionLabel
import com.nova.browser.ui.components.SheetHeader

@Composable
fun ImageQualityPicker(
    current: ImageQualityManager.Quality,
    dataSaver: Boolean,
    onPick: (ImageQualityManager.Quality) -> Unit,
    onToggleDataSaver: () -> Unit,
    onDismiss: () -> Unit,
) {
    val effective = if (dataSaver) ImageQualityManager.Quality.LOW else current

    NovaSheet(onDismiss = onDismiss) {
        SheetHeader(
            title = "Images",
            subtitle = if (dataSaver) "Data saver is forcing low quality" else "Quality sent to pages",
            onClose = onDismiss,
        )
        Hairline(Modifier.padding(horizontal = 22.dp))
        Column(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
            NovaToggleRow(
                title = "Data saver",
                icon = Icons.Rounded.Bolt,
                checked = dataSaver,
                onToggle = onToggleDataSaver,
            )
            SectionLabel("Quality")
            QualityRow(
                title = "High",
                subtitle = "Full resolution, sharpest images",
                quality = ImageQualityManager.Quality.HIGH,
                effective = effective,
                dataSaver = dataSaver,
                onPick = onPick,
            )
            QualityRow(
                title = "Medium",
                subtitle = "Scaled down, good for reading",
                quality = ImageQualityManager.Quality.MEDIUM,
                effective = effective,
                dataSaver = dataSaver,
                onPick = onPick,
            )
            QualityRow(
                title = "Low",
                subtitle = "Smallest payload",
                quality = ImageQualityManager.Quality.LOW,
                effective = effective,
                dataSaver = dataSaver,
                onPick = onPick,
            )
            QualityRow(
                title = "Off",
                subtitle = "Block images completely",
                quality = ImageQualityManager.Quality.OFF,
                effective = effective,
                dataSaver = dataSaver,
                onPick = onPick,
            )
            if (dataSaver) {
                Text(
                    text = "Data saver overrides the choice above until it is turned off.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun QualityRow(
    title: String,
    subtitle: String,
    quality: ImageQualityManager.Quality,
    effective: ImageQualityManager.Quality,
    dataSaver: Boolean,
    onPick: (ImageQualityManager.Quality) -> Unit,
) {
    NovaCheckRow(
        title = title,
        subtitle = subtitle,
        selected = effective == quality && !dataSaver,
        onClick = { onPick(quality) },
    )
}
