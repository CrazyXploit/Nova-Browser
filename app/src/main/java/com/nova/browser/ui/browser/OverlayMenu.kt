package com.nova.browser.ui.browser

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nova.browser.ui.components.Hairline
import com.nova.browser.ui.components.NovaRow
import com.nova.browser.ui.components.NovaSheet
import com.nova.browser.ui.components.NovaToggleRow
import com.nova.browser.ui.components.SectionLabel
import com.nova.browser.ui.components.SheetHeader

/**
 * The overflow sheet. Two groups only: what changes how pages behave,
 * and where you can go. Values sit on the right, switches only for on/off.
 */
@Composable
fun OverlayMenu(
    visible: Boolean,
    adBlockEnabled: Boolean,
    erudaEnabled: Boolean,
    desktopMode: Boolean,
    isIncognito: Boolean,
    imageQualityLabel: String,
    dataSaver: Boolean,
    nightModeLabel: String,
    readerModeActive: Boolean,
    onToggleAdBlock: () -> Unit,
    onToggleEruda: () -> Unit,
    onToggleDesktop: () -> Unit,
    onToggleIncognito: () -> Unit,
    onCycleNightMode: () -> Unit,
    onToggleReader: () -> Unit,
    onUserAgent: () -> Unit,
    onMyIp: () -> Unit,
    onImageQuality: () -> Unit,
    onFind: () -> Unit,
    onSearchEngine: () -> Unit,
    onMedia: () -> Unit,
    onHistory: () -> Unit,
    onBookmarks: () -> Unit,
    onDownloads: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return

    NovaSheet(onDismiss = onDismiss) {
        SheetHeader(title = "Menu", onClose = onDismiss)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 18.dp),
        ) {
            SectionLabel("Page")
            NovaToggleRow(
                title = "Block ads and trackers",
                icon = Icons.Rounded.Shield,
                checked = adBlockEnabled,
                onToggle = onToggleAdBlock,
            )
            NovaToggleRow(
                title = "Desktop site",
                icon = Icons.Rounded.DesktopWindows,
                checked = desktopMode,
                onToggle = onToggleDesktop,
            )
            NovaToggleRow(
                title = "Incognito tab",
                icon = Icons.Rounded.VisibilityOff,
                checked = isIncognito,
                onToggle = onToggleIncognito,
            )
            NovaRow(
                title = "Night mode",
                icon = Icons.Rounded.DarkMode,
                subtitle = "Light pages rendered dark",
                trailing = { ValuePill(nightModeLabel) },
                onClick = onCycleNightMode,
            )
            NovaRow(
                title = "Reader mode",
                icon = Icons.Rounded.MenuBook,
                subtitle = if (readerModeActive) "On — tap to restore page" else "Strip the page to text",
                trailing = { ValuePill(if (readerModeActive) "On" else "Off") },
                onClick = onToggleReader,
            )
            NovaRow(
                title = "Image quality",
                icon = Icons.Rounded.Image,
                trailing = { ValuePill(imageQualityLabel) },
                onClick = onImageQuality,
            )
            NovaRow(
                title = "Find in page",
                icon = Icons.Rounded.Search,
                onClick = onFind,
            )
            NovaRow(
                title = "Media on this page",
                icon = Icons.Rounded.VideoLibrary,
                onClick = onMedia,
            )

            Spacer(Modifier.height(6.dp))
            Hairline(Modifier.padding(horizontal = 22.dp))
            SectionLabel("Browser")

            NovaRow(
                title = "User agent",
                icon = if (desktopMode) Icons.Rounded.DesktopWindows else Icons.Rounded.PhoneAndroid,
                onClick = onUserAgent,
            )
            NovaRow(
                title = "Search engine",
                icon = Icons.Rounded.Public,
                onClick = onSearchEngine,
            )
            NovaRow(
                title = "My IP",
                icon = Icons.Rounded.Info,
                onClick = onMyIp,
            )
            NovaRow(
                title = "Developer console",
                icon = Icons.Rounded.BugReport,
                subtitle = "Injects eruda into the page",
                trailing = { ValuePill(if (erudaEnabled) "On" else "Off") },
                onClick = onToggleEruda,
            )

            Spacer(Modifier.height(6.dp))
            Hairline(Modifier.padding(horizontal = 22.dp))
            SectionLabel("Library")

            NovaRow(title = "History", icon = Icons.Rounded.History, onClick = onHistory)
            NovaRow(title = "Bookmarks", icon = Icons.Rounded.Bookmark, onClick = onBookmarks)
            NovaRow(title = "Downloads", icon = Icons.Rounded.Download, onClick = onDownloads)
        }
    }
}

@Composable
private fun ValuePill(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
