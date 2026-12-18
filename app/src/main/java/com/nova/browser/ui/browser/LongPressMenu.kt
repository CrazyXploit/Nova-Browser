package com.nova.browser.ui.browser

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nova.browser.ui.components.Hairline
import com.nova.browser.ui.components.NovaRow
import com.nova.browser.ui.components.NovaSheet
import com.nova.browser.ui.components.SectionLabel

data class LongPressAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

@Composable
fun LongPressMenu(
    visible: Boolean,
    title: String,
    subtitle: String?,
    actions: List<LongPressAction>,
    onDismiss: () -> Unit,
) {
    if (!visible) return

    NovaSheet(onDismiss = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
            SectionLabel(title)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 22.dp, end = 22.dp, bottom = 10.dp),
                )
            }
            Hairline(Modifier.padding(horizontal = 22.dp))
            actions.forEach { action ->
                NovaRow(
                    title = action.label,
                    icon = action.icon,
                    onClick = action.onClick,
                )
            }
        }
    }
}

object LongPressActions {
    fun forLink(
        url: String,
        onOpenNewTab: () -> Unit,
        onCopyLink: () -> Unit,
        onShare: () -> Unit,
        onDownload: () -> Unit,
    ): List<LongPressAction> = listOf(
        LongPressAction(Icons.Default.OpenInNew, "Open in new tab", onOpenNewTab),
        LongPressAction(Icons.Default.ContentCopy, "Copy link", onCopyLink),
        LongPressAction(Icons.Default.Share, "Share link", onShare),
        LongPressAction(Icons.Default.Download, "Download link", onDownload),
    )

    fun forImage(
        url: String,
        onOpenImage: () -> Unit,
        onCopyUrl: () -> Unit,
        onDownload: () -> Unit,
    ): List<LongPressAction> = listOf(
        LongPressAction(Icons.Default.OpenInNew, "Open image", onOpenImage),
        LongPressAction(Icons.Default.ContentCopy, "Copy image URL", onCopyUrl),
        LongPressAction(Icons.Default.Download, "Download image", onDownload),
    )

    fun forText(
        text: String,
        onCopy: () -> Unit,
        onSearch: () -> Unit,
        onShare: () -> Unit,
    ): List<LongPressAction> = listOf(
        LongPressAction(Icons.Default.ContentCopy, "Copy text", onCopy),
        LongPressAction(Icons.Default.Search, "Search web", onSearch),
        LongPressAction(Icons.Default.Share, "Share text", onShare),
    )

    fun forPhone(
        number: String,
        onCall: () -> Unit,
        onCopy: () -> Unit,
    ): List<LongPressAction> = listOf(
        LongPressAction(Icons.Default.OpenInBrowser, "Call $number", onCall),
        LongPressAction(Icons.Default.ContentCopy, "Copy number", onCopy),
    )

    fun forEmail(
        email: String,
        onSend: () -> Unit,
        onCopy: () -> Unit,
    ): List<LongPressAction> = listOf(
        LongPressAction(Icons.Default.Person, "Email $email", onSend),
        LongPressAction(Icons.Default.ContentCopy, "Copy email", onCopy),
    )
}
