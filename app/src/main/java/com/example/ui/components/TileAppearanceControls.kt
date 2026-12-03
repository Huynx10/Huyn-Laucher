package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LauncherSettings
import com.example.data.model.TileEntity
import com.example.data.model.TileIconPosition
import com.example.data.model.TileType

internal fun TileIconPosition.asTileAlignment(): Alignment = when (this) {
    TileIconPosition.TOP_START -> Alignment.TopStart
    TileIconPosition.TOP_CENTER -> Alignment.TopCenter
    TileIconPosition.TOP_END -> Alignment.TopEnd
    TileIconPosition.CENTER_START -> Alignment.CenterStart
    TileIconPosition.CENTER_END -> Alignment.CenterEnd
    TileIconPosition.BOTTOM_START -> Alignment.BottomStart
    TileIconPosition.BOTTOM_CENTER -> Alignment.BottomCenter
    TileIconPosition.BOTTOM_END -> Alignment.BottomEnd
    TileIconPosition.CENTER, TileIconPosition.ORIGINAL -> Alignment.Center
}

private fun TileIconPosition.label(): String = when (this) {
    TileIconPosition.ORIGINAL -> "Bố cục gốc"
    TileIconPosition.TOP_START -> "Trên trái"
    TileIconPosition.TOP_CENTER -> "Trên giữa"
    TileIconPosition.TOP_END -> "Trên phải"
    TileIconPosition.CENTER_START -> "Giữa trái"
    TileIconPosition.CENTER -> "Chính giữa"
    TileIconPosition.CENTER_END -> "Giữa phải"
    TileIconPosition.BOTTOM_START -> "Dưới trái"
    TileIconPosition.BOTTOM_CENTER -> "Dưới giữa"
    TileIconPosition.BOTTOM_END -> "Dưới phải"
}

@Composable
internal fun TileIconPositionPicker(
    selected: TileIconPosition?, allowInherit: Boolean, accentColor: Color,
    onSelect: (TileIconPosition?) -> Unit
) {
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (allowInherit) {
            AppearanceChoice("Theo mặc định", selected == null, accentColor, "icon_position_inherit") { onSelect(null) }
        }
        AppearanceChoice("Bố cục gốc", selected == TileIconPosition.ORIGINAL, accentColor, "icon_position_original") {
            onSelect(TileIconPosition.ORIGINAL)
        }
        TileIconPosition.entries.filter { it != TileIconPosition.ORIGINAL }.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { value ->
                    val active = selected == value
                    Box(
                        Modifier.weight(1f).height(48.dp)
                            .background(if (active) accentColor.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .border(1.dp, if (active) accentColor else Color.White.copy(alpha = 0.20f), RoundedCornerShape(8.dp))
                            .selectable(selected = active, role = Role.RadioButton) { onSelect(value) }
                            .semantics { contentDescription = value.label() }
                            .testTag("icon_position_" + value.name)
                            .padding(9.dp)
                    ) {
                        Box(Modifier.fillMaxSize().border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(3.dp))) {
                            Box(Modifier.align(value.asTileAlignment()).padding(3.dp).size(9.dp)
                                .background(if (active) accentColor else Color.White, CircleShape))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceChoice(label: String, active: Boolean, accentColor: Color, tag: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .background(if (active) accentColor.copy(alpha = 0.27f) else Color.White.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
            .selectable(selected = active, role = Role.RadioButton, onClick = onClick)
            .testTag(tag).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart
    ) { Text(label, color = Color.White, fontSize = 13.sp) }
}

@Composable
private fun VisibilityPicker(label: String, selected: Boolean?, accentColor: Color, prefix: String, onSelect: (Boolean?) -> Unit) {
    Text(label, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf(null to "Mặc định", true to "Bật", false to "Tắt").forEach { (value, title) ->
            val active = selected == value
            Box(Modifier.weight(1f).heightIn(min = 48.dp)
                .background(if (active) accentColor.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
                .selectable(selected = active, role = Role.RadioButton) { onSelect(value) }
                .semantics { contentDescription = "$label: $title" }
                .testTag(prefix + "_" + value.toString()), contentAlignment = Alignment.Center) {
                Text(title, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

@Composable
internal fun TileAppearanceDialog(
    tile: TileEntity, settings: LauncherSettings, accentColor: Color,
    onDismiss: () -> Unit, onSave: (TileIconPosition?, Boolean?, Boolean?) -> Unit
) {
    val hasIcon = !tile.hasBoundOrLinkedWidget() && tile.tileType != TileType.CLOCK_CALENDAR && tile.tileType != TileType.SMART_FOLDER
    var position by remember(tile.id) { mutableStateOf(TileIconPosition.fromStored(tile.iconPositionOverride)) }
    var background by remember(tile.id) { mutableStateOf(tile.showTileBackgroundOverride) }
    var border by remember(tile.id) { mutableStateOf(tile.showTileBorderOverride) }
    val resolved = position ?: settings.defaultTileIconPosition
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF202127),
        title = { Text("Giao diện ô", color = Color.White) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth().height(96.dp).background(Color(0xFF393D52), RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(84.dp)
                        .background(if (background != false) accentColor.copy(alpha = 0.65f) else Color.Transparent, RoundedCornerShape(5.dp))
                        .then(if (border ?: (settings.wp10RevealBorder || settings.miuiGlassBorder))
                            Modifier.border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(5.dp)) else Modifier)
                        .padding(8.dp)) {
                        if (hasIcon) {
                            Box(Modifier.align(resolved.asTileAlignment()).size(20.dp).background(Color.White, RoundedCornerShape(5.dp)))
                        } else {
                            Text("Widget", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Center))
                        }
                    }
                }
                if (hasIcon) {
                    Text("Vị trí icon", fontWeight = FontWeight.SemiBold, color = Color.White)
                    TileIconPositionPicker(position, true, accentColor) { position = it }
                } else {
                    Text("Nội dung bên trong tiện ích do ứng dụng cung cấp quản lý.", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                }
                VisibilityPicker("Hiển thị nền", background, accentColor, "tile_background") { background = it }
                VisibilityPicker("Hiển thị viền", border, accentColor, "tile_border") { border = it }
                TextButton(onClick = { position = null; background = null; border = null },
                    modifier = Modifier.testTag("tile_appearance_reset")) { Text("Khôi phục mặc định", color = accentColor) }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(position, background, border) },
            modifier = Modifier.testTag("tile_appearance_save")) { Text("Lưu", color = accentColor) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = Color.White) } }
    )
}
