package com.nova.browser.ui.browser

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nova.browser.ui.theme.novaGlass

/**
 * Chrome-style top bar: one translucent pill holding the site chip and the
 * page actions, with the tab count and overflow menu outside it.
 */
@Composable
fun UrlBar(
    url: String,
    loading: Boolean,
    progress: Int,
    isIncognito: Boolean,
    isBookmarked: Boolean,
    trackersBlocked: Int,
    onBarClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onShieldClick: () -> Unit,
    onMoreClick: () -> Unit,
    onTabsClick: () -> Unit,
    tabCount: Int,
) {
    val fill by animateFloatAsState(
        targetValue = (progress.coerceIn(0, 100) / 100f),
        animationSpec = tween(220),
        label = "url_progress",
    )
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val isEmpty = url.isBlank()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(RoundedCornerShape(50))
                .background(novaGlass(strong = true))
                .border(
                    width = 0.8.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(50),
                )
                .clickable(onClick = onBarClick),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    isIncognito -> Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = "Incognito",
                        tint = muted,
                        modifier = Modifier.size(14.dp),
                    )
                    isEmpty -> Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = muted,
                        modifier = Modifier.size(14.dp),
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Secure",
                        tint = muted,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Spacer(Modifier.width(9.dp))
                Text(
                    text = if (isEmpty) "Search or type URL" else url,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isEmpty) muted else onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (trackersBlocked > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onShieldClick)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Blocked",
                            tint = muted,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = trackersBlocked.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = muted,
                        )
                    }
                    Spacer(Modifier.width(2.dp))
                }
                if (!isEmpty) {
                    BarIcon(
                        icon = if (isBookmarked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        description = "Bookmark",
                        tint = if (isBookmarked) onSurface else muted,
                        onClick = onBookmarkClick,
                    )
                }
                BarIcon(
                    icon = if (loading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                    description = if (loading) "Stop" else "Reload",
                    tint = muted,
                    onClick = onRefreshClick,
                )
            }

            // Hairline progress along the bottom edge of the pill.
            if (loading || (progress in 1..99)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(fill.coerceIn(0.02f, 1f))
                        .height(1.6.dp)
                        .background(onSurface),
                )
            }
        }

    }
}

@Composable
private fun BarIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}
