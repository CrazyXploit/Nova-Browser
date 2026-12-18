package com.nova.browser.ui.browser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.nova.browser.ui.components.NovaPillButton
import com.nova.browser.ui.components.NovaSearchField
import com.nova.browser.ui.theme.novaScreenBrush

/**
 * Full-screen address entry, the way a browser opens a new tab:
 * one field, a couple of quiet actions underneath, everything else fades out.
 */
@Composable
fun UrlPopup(
    visible: Boolean,
    url: String,
    maximized: Boolean,
    onUrlChange: (String) -> Unit,
    onNavigate: () -> Unit,
    onRefresh: () -> Unit,
    onToggleMaximize: () -> Unit,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it / 12 },
        exit = fadeOut() + slideOutVertically { -it / 12 },
    ) {
        val focus = remember { FocusRequester() }
        val clipboard = LocalClipboardManager.current
        val muted = MaterialTheme.colorScheme.onSurfaceVariant

        LaunchedEffect(visible) {
            if (visible) runCatching { focus.requestFocus() }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(novaScreenBrush())
                .imePadding()
                .padding(top = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = muted,
                        modifier = Modifier.size(20.dp),
                    )
                }
                NovaSearchField(
                    value = url,
                    onValueChange = onUrlChange,
                    placeholder = "Search or type URL",
                    onGo = onNavigate,
                    leading = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    trailing = {
                        if (url.isNotEmpty()) {
                            IconButton(
                                onClick = { onUrlChange("") },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear",
                                    tint = muted,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focus),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 22.dp, top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NovaPillButton(
                    text = if (maximized) "Compact" else "Expand",
                    onClick = onToggleMaximize,
                    icon = if (maximized) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
                )
                NovaPillButton(
                    text = "Paste",
                    onClick = {
                        clipboard.getText()?.text?.let { pasted ->
                            if (pasted.isNotBlank()) onUrlChange(pasted)
                        }
                    },
                    icon = Icons.Rounded.ContentPaste,
                )
                NovaPillButton(
                    text = "Reload",
                    onClick = onRefresh,
                    icon = Icons.Rounded.Refresh,
                )
            }

            Spacer(Modifier.height(10.dp))

            AnimatedVisibility(visible = url.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 8.dp),
                ) {
                    NovaPillButton(
                        text = "Go",
                        onClick = onNavigate,
                        filled = true,
                        icon = Icons.Rounded.ArrowForward,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (maximized) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = "Tip: type a search term and press Go — it opens in the current tab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = muted,
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(8.dp))
        }
    }
}

private val unusedAnnotatedString: AnnotatedString? = null
