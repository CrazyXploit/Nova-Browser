package com.nova.browser.ui.browser

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nova.browser.data.SearchEngineManager
import com.nova.browser.ui.components.Hairline
import com.nova.browser.ui.components.NovaCheckRow
import com.nova.browser.ui.components.NovaSheet
import com.nova.browser.ui.components.SheetHeader

@Composable
fun SearchEnginePicker(
    currentId: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    NovaSheet(onDismiss = onDismiss) {
        SheetHeader(title = "Search engine", onClose = onDismiss)
        Hairline(Modifier.padding(horizontal = 22.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = 6.dp, bottom = 20.dp),
        ) {
            SearchEngineManager.engines.forEach { engine ->
                NovaCheckRow(
                    title = engine.name,
                    subtitle = engine.homepage,
                    selected = engine.id == currentId,
                    onClick = { onPick(engine.id) },
                )
            }
        }
    }
}
