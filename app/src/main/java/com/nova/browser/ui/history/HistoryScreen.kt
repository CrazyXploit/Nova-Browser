package com.nova.browser.ui.history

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.browser.data.HistoryEntity
import com.nova.browser.ui.browser.BrowserViewModel
import com.nova.browser.ui.components.EmptyBlock
import com.nova.browser.ui.components.NovaScreenHeader
import com.nova.browser.ui.components.NovaSearchField
import com.nova.browser.ui.components.SectionLabel
import com.nova.browser.ui.theme.novaGlass
import com.nova.browser.ui.theme.novaScreenBrush
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenUrl: (String) -> Unit,
    vm: BrowserViewModel = hiltViewModel(),
) {
    val history by vm.history.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    val filtered = remember(history, query) {
        if (query.isBlank()) history
        else history.filter {
            it.url.contains(query, true) || it.title.contains(query, true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(novaScreenBrush()),
    ) {
        NovaScreenHeader(
            title = "History",
            onBack = onBack,
            trailing = {
                Text(
                    text = filtered.size.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 8.dp),
                )
            },
        )

        NovaSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Search history",
            leading = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
            },
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
        )

        if (filtered.isEmpty()) {
            EmptyBlock(
                title = if (query.isBlank()) "Nothing here yet" else "No matches",
                message = if (query.isBlank()) "Pages you open will show up here."
                else "Try a different word.",
                icon = Icons.Rounded.History,
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                var lastBucket = ""
                filtered.forEach { item ->
                    val bucket = timeBucket(item.visitedAt)
                    if (bucket != lastBucket) {
                        lastBucket = bucket
                        item { SectionLabel(bucket, Modifier.padding(horizontal = 22.dp)) }
                    }
                    item(key = item.id) {
                        HistoryRow(
                            item = item,
                            onClick = { onOpenUrl(item.url) },
                            onDelete = { vm.removeHistory(item.id) },
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    item: HistoryEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(novaGlass()),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = (item.title.firstOrNull { it.isLetterOrDigit() } ?: '?')
                    .uppercaseChar().toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .padding(vertical = 6.dp),
        ) {
            Text(
                text = item.title.ifBlank { item.url },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${hostOf(item.url)}  ·  ${clock(item.visitedAt)}",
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
}

private fun hostOf(url: String): String = url
    .removePrefix("https://")
    .removePrefix("http://")
    .substringBefore('/')
    .removePrefix("www.")
    .ifBlank { url }

private fun clock(timestamp: Long): String =
    DateTimeFormatter.ofPattern("HH:mm").format(
        Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()),
    )

private fun timeBucket(timestamp: Long): String {
    val zone = ZoneId.systemDefault()
    val day = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)
    return when {
        day == today -> "Today"
        day == today.minusDays(1) -> "Yesterday"
        day.year == today.year -> day.format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))
        else -> day.format(DateTimeFormatter.ofPattern("d MMMM yyyy"))
    }
}
