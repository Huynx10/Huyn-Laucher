package com.example.metro

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.widget.LumiaWidgetHostManager
import com.example.ui.widget.WidgetHostState

/** Provider RemoteViews remain native; editing only intercepts their touch input. */
@Composable
fun MetroWidget(entry: MetroEntry, editing: Boolean, onEdit: () -> Unit, onRebind: () -> Unit) {
    val context = LocalContext.current
    val manager = remember(context) { LumiaWidgetHostManager.getInstance(context) }
    val state = manager.inspectWidgetState(entry.widgetId, entry.widgetProvider)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = maxWidth.value.toInt().coerceAtLeast(1)
        val height = maxHeight.value.toInt().coerceAtLeast(1)
        when (state) {
            is WidgetHostState.Ready -> key(entry.widgetId, entry.widgetProvider) { AndroidView(
                factory = { ctx -> manager.createHostView(ctx, entry.widgetId, state.providerInfo, width, height) },
                update = { view ->
                    view.isEditOverlayActive = editing
                    view.onLongPressTile = onEdit
                    manager.updateWidgetSizeOptionsIfChanged(entry.widgetId, width, height)
                }, modifier = Modifier.fillMaxSize()
            )
            }
            is WidgetHostState.NeedsRebind -> TextButton(onClick = onRebind, enabled = !editing) { Text("Kết nối lại ${entry.widgetLabel}") }
            is WidgetHostState.ProviderMissing -> Text("${entry.widgetLabel}: ứng dụng không còn khả dụng")
        }
    }
}
