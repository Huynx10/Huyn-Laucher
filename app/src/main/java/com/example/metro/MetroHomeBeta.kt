package com.example.metro

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import com.example.data.model.AppItem
import com.example.ui.components.rememberAppIcon

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MetroHomeBeta(
    entries: List<MetroEntry>, apps: List<AppItem>, editing: Boolean, busy: Boolean,
    gap: Dp, onEdit: () -> Unit, onDone: () -> Unit, onOpenDrawer: () -> Unit,
    onSettings: () -> Unit, onOpenApp: (AppItem) -> Unit, onChange: (List<MetroEntry>) -> Unit,
    onRebindWidget: (MetroEntry) -> Unit = {}, onConfigureWidget: (MetroEntry) -> Unit = {},
    canConfigureWidget: (MetroEntry) -> Boolean = { false }
) {
    val appMap = remember(apps) { apps.associateBy { it.drawerKey } }
    val scroll = rememberScrollState()
    val density = LocalDensity.current
    val threshold = with(density) { 64.dp.toPx() }
    val latestChange by rememberUpdatedState(onChange)
    var selected by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        if (editing) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onOpenDrawer, enabled = !busy) { Text("Thêm ứng dụng") }
                    TextButton(onClick = onSettings) { Text("Cài đặt") }
            TextButton(onClick = onSettings) { Text("Cài đặt") }
            TextButton(onClick = onDone) { Text("Xong") }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp)
            .pointerInput(editing) {
                if (!editing) {
                    var distance = 0f
                    detectHorizontalDragGestures(onDragStart = { distance = 0f },
                        onHorizontalDrag = { change, amount -> distance += amount; change.consume() },
                        onDragEnd = { if (distance < -threshold) onOpenDrawer() },
                        onDragCancel = { distance = 0f })
                }
            }.verticalScroll(scroll)) {
            val unit = (maxWidth - gap * 3) / 4
            val pitch = unit + gap
            val placements = remember(entries, unit, gap) { packMetroTiles(entries, unit.value, gap.value) }
            val rowCount = placements.maxOfOrNull { it.row + it.rows } ?: 0
            Box(Modifier.fillMaxWidth().height((pitch * rowCount).coerceAtLeast(240.dp))) {
                if (entries.isEmpty()) Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Ghim ứng dụng để bắt đầu", color = Color.White)
                    TextButton(onClick = onOpenDrawer, enabled = !busy) { Text("Thêm ứng dụng") }
                    TextButton(onClick = onSettings) { Text("Cài đặt") }
                }
                placements.forEach { placement -> key(placement.entry.appKey) {
                    val entry = placement.entry
                    val app = appMap[entry.appKey]
                    val icon = app?.let { rememberAppIcon(it) }
                    var drag by remember { mutableStateOf(Offset.Zero) }
                    val pitchPx = with(density) { pitch.toPx() }
                    Box(Modifier.offset(pitch * placement.column, pitch * placement.row)
                        .offset { IntOffset(drag.x.roundToInt(), drag.y.roundToInt()) }
                        .size(unit * placement.columns + gap * (placement.columns - 1), unit * placement.rows + gap * (placement.rows - 1))
                        .background(Color(0xFF0078D7))
                        .then(if (editing && selected == entry.appKey) Modifier.border(2.dp, Color.White) else Modifier)
                        .semantics { contentDescription = app?.label ?: entry.widgetLabel.ifBlank { "Ứng dụng không khả dụng" }; customActions = listOf(CustomAccessibilityAction("Chỉnh sửa ô") {
                            selected = entry.appKey; onEdit(); true
                        }) }
                        .combinedClickable(onClick = {
                            if (editing) selected = entry.appKey else app?.let(onOpenApp)
                        }, onLongClick = { selected = entry.appKey; onEdit() })
                        .pointerInput(entry.appKey, entries, editing, busy) {
                            if (editing && !busy) detectDragGestures(
                                onDragStart = { drag = Offset.Zero; selected = entry.appKey },
                                onDrag = { change, delta -> change.consume(); drag += delta },
                                onDragCancel = { drag = Offset.Zero },
                                onDragEnd = {
                                    val x = placement.column + placement.columns / 2f + drag.x / pitchPx
                                    val y = placement.row + placement.rows / 2f + drag.y / pitchPx
                                    val target = placements.firstOrNull { p ->
                                        x >= p.column && x < p.column + p.columns &&
                                            y >= p.row && y < p.row + p.rows
                                    }
                                    if (target != null) latestChange(reorderMetroTiles(entries, entry.appKey, target.entry.appKey))
                                    drag = Offset.Zero
                                })
                        }) {
                        if (entry.isWidget) MetroWidget(entry, editing,
                            { selected = entry.appKey; onEdit() }, { onRebindWidget(entry) })
                        icon?.let { Image(it, null, Modifier.size(if (entry.size == MetroSize.SMALL) 32.dp else 48.dp).align(Alignment.Center)) }
                        if (!entry.isWidget && (entry.size != MetroSize.SMALL || icon == null)) Text(app?.label ?: entry.widgetLabel.ifBlank { "Ứng dụng không khả dụng" },
                            Modifier.align(Alignment.BottomStart).padding(8.dp), color = Color.White, fontSize = 13.sp, maxLines = 2)
                        if (editing && selected == entry.appKey) TextButton(
                            modifier = Modifier.align(Alignment.TopEnd).semantics { contentDescription = "Bỏ ghim ${app?.label ?: "ứng dụng"}" }, enabled = !busy,
                            onClick = { onChange(entries.filterNot { it.appKey == entry.appKey }); selected = null }
                        ) { Text("×", color = Color.White, fontSize = 24.sp) }
                    }
                } }
            }
        }
        if (editing && selected != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            val selectedEntry = entries.firstOrNull { it.appKey == selected }
            if (selectedEntry?.isWidget == true && canConfigureWidget(selectedEntry)) {
                TextButton(onClick = { onConfigureWidget(selectedEntry) }, enabled = !busy) { Text("Cài đặt widget") }
            }
            if (selectedEntry?.isWidget != true) MetroSize.entries.forEach { size -> TextButton(enabled = !busy, onClick = {
                onChange(entries.map { if (it.appKey == selected) it.copy(size = size) else it })
            }) { Text(when (size) { MetroSize.SMALL -> "Nhỏ"; MetroSize.MEDIUM -> "Vừa"; MetroSize.WIDE -> "Rộng" }) } }
        }
        if (!editing) TextButton(onClick = onOpenDrawer, modifier = Modifier.align(Alignment.End)) { Text("Ứng dụng →") }
    }
}
