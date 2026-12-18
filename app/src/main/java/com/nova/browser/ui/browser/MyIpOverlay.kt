package com.nova.browser.ui.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.nova.browser.ui.components.Hairline
import com.nova.browser.ui.components.NovaPillButton
import com.nova.browser.ui.components.NovaSheet
import com.nova.browser.ui.components.SheetHeader
import com.nova.browser.ui.theme.novaGlass

@Composable
fun MyIpOverlay(
    ip: String,
    loading: Boolean,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current

    NovaSheet(onDismiss = onDismiss) {
        SheetHeader(
            title = "My IP",
            subtitle = "Public address this connection exits from",
            onClose = onDismiss,
        )
        Hairline(Modifier.padding(horizontal = 22.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(novaGlass())
                    .padding(vertical = 26.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 1.6.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = ip.ifBlank { "Unavailable" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            if (!loading && ip.isNotBlank()) {
                NovaPillButton(
                    text = "Copy address",
                    onClick = { clipboard.setText(AnnotatedString(ip)) },
                    icon = Icons.Rounded.ContentCopy,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Fetched from a public IP echo service over HTTPS. Your carrier or VPN decides what this address is.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
