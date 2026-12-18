package com.nova.browser.ui.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.browser.data.DownloadEntity
import com.nova.browser.data.DownloadManagerHelper
import com.nova.browser.ui.browser.BrowserViewModel
import com.nova.browser.ui.components.EmptyBlock
import com.nova.browser.ui.components.NovaScreenHeader
import com.nova.browser.ui.theme.novaGlass
import com.nova.browser.ui.theme.novaScreenBrush
import kotlinx.coroutines.delay

@Composable
fun DownloadsScreen(
    onBack: () -> Unit,
    vm: BrowserViewModel = hiltViewModel(),
) {
    val downloads by vm.downloads.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var live by remember { mutableStateOf<Map<Long, DownloadManagerHelper.DownloadStatus>>(emptyMap()) }

    LaunchedEffect(downloads) {
        while (true) {
            val map = mutableMapOf<Long, DownloadManagerHelper.DownloadStatus>()
            downloads.forEach { dl ->
                DownloadManagerHelper.query(context, dl.id)?.let { map[dl.id] = it }
            }
            live = map
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(novaScreenBrush()),
    ) {
        NovaScreenHeader(
            title = "Downloads",
            onBack = onBack,
            trailing = {
                Text(
                    text = downloads.size.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 8.dp),
                )
            },
        )

        if (downloads.isEmpty()) {
            EmptyBlock(
                title = "No downloads",
                message = "Files you download from pages land here.",
                icon = Icons.Rounded.Download,
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(downloads, key = { it.id }) { dl ->
                    DownloadRow(
                        dl = dl,
                        live = live[dl.id],
                        onClick = { vm.openDownload(dl.id) },
                        onDelete = { vm.removeDownload(dl.id) },
                    )
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun DownloadRow(
    dl: DownloadEntity,
    live: DownloadManagerHelper.DownloadStatus?,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val total = live?.totalBytes?.takeIf { it > 0 } ?: dl.contentLength
    val done = live?.downloadedBytes ?: dl.downloadedBytes
    val status = live?.status ?: dl.status
    val fraction = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
    val active = status == "DOWNLOADING" || status == "QUEUED" || status == "PENDING"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 22.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(novaGlass()),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = dl.fileName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildStatusText(status, done, total),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        if (active && total > 0) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 48.dp, end = 44.dp)
                    .height(1.6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.outlineVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceAtLeast(0.02f))
                        .height(1.6.dp)
                        .background(MaterialTheme.colorScheme.onSurface),
                )
            }
        }
    }
}

private fun buildStatusText(status: String, downloaded: Long, total: Long): String {
    val pct = if (total > 0) ((downloaded * 100) / total).coerceIn(0, 100) else 0
    return when (status) {
        "COMPLETE" -> "Complete  ·  ${formatBytes(total)}"
        "DOWNLOADING" -> if (total > 0) "$pct%  ·  ${formatBytes(downloaded)} of ${formatBytes(total)}"
        else "Downloading"
        "QUEUED", "PENDING" -> "Queued"
        "PAUSED" -> "Paused  ·  $pct%"
        "FAILED" -> "Failed"
        else -> status.lowercase().replaceFirstChar { it.uppercase() }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "—"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1 -> String.format("%.2f GB", gb)
        mb >= 1 -> String.format("%.1f MB", mb)
        kb >= 1 -> String.format("%.0f KB", kb)
        else -> "$bytes B"
    }
}
