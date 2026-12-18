package com.nova.browser.ui.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nova.browser.data.MediaSniffer
import com.nova.browser.ui.components.EmptyBlock
import com.nova.browser.ui.components.Hairline
import com.nova.browser.ui.components.NovaSheet
import com.nova.browser.ui.components.SheetHeader
import com.nova.browser.ui.theme.novaGlass

@Composable
fun MediaPanel(
    visible: Boolean,
    items: List<MediaSniffer.MediaItem>,
    onPlay: (MediaSniffer.MediaItem) -> Unit,
    onDownload: (MediaSniffer.MediaItem) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return

    var filter by remember { mutableStateOf<MediaSniffer.MediaKind?>(null) }
    val shown = remember(items, filter) {
        if (filter == null) items else items.filter { it.kind == filter }
    }

    NovaSheet(onDismiss = onDismiss) {
        SheetHeader(
            title = "Media",
            subtitle = if (items.isEmpty()) "Nothing sniffed on this page yet"
            else "${items.size} file${if (items.size == 1) "" else "s"} on this page",
            onClose = onDismiss,
        )
        Hairline(Modifier.padding(horizontal = 22.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterPill(
                label = "All",
                count = items.size,
                selected = filter == null,
                onClick = { filter = null },
            )
            MediaSniffer.MediaKind.entries.forEach { kind ->
                val count = items.count { it.kind == kind }
                if (count > 0) {
                    FilterPill(
                        label = kindLabel(kind),
                        count = count,
                        selected = filter == kind,
                        onClick = { filter = kind },
                    )
                }
            }
        }

        if (shown.isEmpty()) {
            EmptyBlock(
                title = "No media found",
                message = "Play a video or open an image, then check back here.",
                icon = Icons.Rounded.PlayArrow,
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .padding(bottom = 18.dp),
            ) {
                items(shown, key = { it.url }) { item ->
                    MediaRow(
                        item = item,
                        onPlay = { onPlay(item) },
                        onDownload = { onDownload(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) MaterialTheme.colorScheme.onSurface else novaGlass())
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$label $count",
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MediaRow(
    item: MediaSniffer.MediaItem,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
) {
    val meta = listOfNotNull(
        item.kindLabel,
        item.displaySize.takeIf { it != "—" },
        item.displayDuration.takeIf { it.isNotBlank() },
        item.displayDimensions.takeIf { it.isNotBlank() },
    ).joinToString("  ·  ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
            .padding(horizontal = 22.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(novaGlass()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = item.fileName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onDownload),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = "Download",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

private fun kindLabel(kind: MediaSniffer.MediaKind): String = when (kind) {
    MediaSniffer.MediaKind.IMAGE -> "Images"
    MediaSniffer.MediaKind.GIF -> "GIFs"
    MediaSniffer.MediaKind.VIDEO -> "Video"
    MediaSniffer.MediaKind.AUDIO -> "Audio"
    MediaSniffer.MediaKind.STREAM -> "Streams"
    MediaSniffer.MediaKind.DOCUMENT -> "Docs"
    MediaSniffer.MediaKind.OTHER -> "Files"
}
