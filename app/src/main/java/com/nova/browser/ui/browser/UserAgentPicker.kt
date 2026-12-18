package com.nova.browser.ui.browser

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nova.browser.data.UserAgentManager
import com.nova.browser.ui.components.Hairline
import com.nova.browser.ui.components.NovaCheckRow
import com.nova.browser.ui.components.NovaSheet
import com.nova.browser.ui.components.SectionLabel
import com.nova.browser.ui.components.SheetHeader

private const val IPHONE_UA =
    "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 " +
        "(KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"

private const val CHROME_WINDOWS_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

private const val FIREFOX_LINUX_UA =
    "Mozilla/5.0 (X11; Linux x86_64; rv:121.0) Gecko/20100101 Firefox/121.0"

@Composable
fun UserAgentPicker(
    current: UserAgentManager.Mode,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    NovaSheet(onDismiss = onDismiss) {
        SheetHeader(
            title = "User agent",
            subtitle = "How sites see this browser",
            onClose = onDismiss,
        )
        Hairline(Modifier.padding(horizontal = 22.dp))
        Column(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
            SectionLabel("Device")
            NovaCheckRow(
                title = "Mobile",
                subtitle = "Default Android WebView agent",
                selected = current == UserAgentManager.Mode.MOBILE,
                onClick = { onPick("mobile") },
            )
            NovaCheckRow(
                title = "Desktop",
                subtitle = "Requests the full desktop layout",
                selected = current == UserAgentManager.Mode.DESKTOP,
                onClick = { onPick("desktop") },
            )
            SectionLabel("Presets")
            NovaCheckRow(
                title = "iPhone · Safari",
                subtitle = "iOS 17 mobile agent",
                selected = false,
                onClick = { onPick(IPHONE_UA) },
            )
            NovaCheckRow(
                title = "Windows · Chrome",
                subtitle = "Chrome 120 on Windows 10",
                selected = false,
                onClick = { onPick(CHROME_WINDOWS_UA) },
            )
            NovaCheckRow(
                title = "Linux · Firefox",
                subtitle = "Firefox 121 on Linux",
                selected = false,
                onClick = { onPick(FIREFOX_LINUX_UA) },
            )
            if (current == UserAgentManager.Mode.CUSTOM) {
                Text(
                    text = "Custom agent active: ${UserAgentManager.customUa.take(64)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                )
            }
        }
    }
}
