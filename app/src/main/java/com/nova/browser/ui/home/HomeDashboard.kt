package com.nova.browser.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nova.browser.data.HomeBackgroundManager
import com.nova.browser.data.SpeedDialManager
import com.nova.browser.ui.components.NovaSearchField
import com.nova.browser.ui.theme.novaGlass

/**
 * Home: wordmark, one search field, top sites, three quiet numbers.
 * No cards, no borders around everything — hairlines and space do the work.
 */
@Composable
fun HomeDashboard(
    engineName: String,
    trackersBlocked: Int,
    adsBlocked: Int,
    timeSavedMs: Long,
    timeSpentMs: Long,
    dataSavedBytes: Long,
    topSites: List<SpeedDialManager.Site>,
    homeBackground: HomeBackgroundManager.Preset,
    onSearch: (String) -> Unit,
    onOpenSite: (String) -> Unit,
    onAddSite: () -> Unit,
    onLongPressSite: (SpeedDialManager.Site) -> Unit,
    onCustomizeBackground: () -> Unit,
) {
    var query by remember { mutableStateOf("") }

    HomeBackground(
        preset = homeBackground,
        customColor = HomeBackgroundManager.customColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
        ) {
            Spacer(Modifier.height(38.dp))

            Text(
                text = "Nova",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Search with $engineName",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))

            NovaSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search or type URL",
                onGo = {
                    if (query.isNotBlank()) {
                        onSearch(query)
                        query = ""
                    }
                },
                leading = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )

            Spacer(Modifier.height(30.dp))

            if (topSites.isNotEmpty()) {
                Text(
                    text = "TOP SITES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                )
                SpeedDialGrid(
                    sites = topSites.take(7),
                    onOpen = onOpenSite,
                    onAdd = onAddSite,
                    onLongPress = onLongPressSite,
                )
            } else {
                SpeedDialGrid(
                    sites = emptyList(),
                    onOpen = onOpenSite,
                    onAdd = onAddSite,
                    onLongPress = onLongPressSite,
                )
            }

            Spacer(Modifier.height(30.dp))

            StatsStrip(
                blocked = trackersBlocked + adsBlocked,
                saved = formatTimeShort(timeSavedMs),
                data = formatBytesShort(dataSavedBytes),
            )

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(novaGlass())
                    .clickable(onClick = onCustomizeBackground)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Wallpaper,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Background",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun StatsStrip(blocked: Int, saved: String, data: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(novaGlass())
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatCell(value = blocked.toString(), label = "Blocked", modifier = Modifier.weight(1f))
        StatDivider()
        StatCell(value = saved, label = "Time saved", modifier = Modifier.weight(1f))
        StatDivider()
        StatCell(value = data, label = "Data saved", modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StatCell(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .height(24.dp)
            .width(0.6.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

private fun formatTimeShort(ms: Long): String {
    if (ms <= 0) return "0m"
    val minutes = ms / 60_000
    val hours = minutes / 60
    return when {
        hours >= 1 -> "${hours}h"
        minutes >= 1 -> "${minutes}m"
        else -> "${ms / 1000}s"
    }
}

private fun formatBytesShort(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1 -> String.format("%.1f GB", gb)
        mb >= 1 -> String.format("%.0f MB", mb)
        kb >= 1 -> String.format("%.0f KB", kb)
        else -> "$bytes B"
    }
}
