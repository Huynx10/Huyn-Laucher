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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.data.model.Wp10TileStyle

/** Explicit visibility is independent of the inherited transparent theme. */
internal data class TileSurfaceState(
    val visible: Boolean,
    val style: Wp10TileStyle,
    val opacity: Float
) {
    val isHighlyTransparent: Boolean
        get() = !visible || opacity < 0.35f ||
            style == Wp10TileStyle.CRYSTAL_CLEAR || style == Wp10TileStyle.FLUENT_ACRYLIC

    fun hasDecorativeBorder(settings: LauncherSettings, override: Boolean?): Boolean =
        override ?: ((settings.wp10RevealBorder && isHighlyTransparent) || settings.miuiGlassBorder)
}

internal fun resolveTileSurface(settings: LauncherSettings, override: Boolean?): TileSurfaceState {
    val style = settings.wp10TileStyle
    val opacity = when (style) {
        Wp10TileStyle.CRYSTAL_CLEAR -> 0f
        Wp10TileStyle.CLASSIC_METRO -> 1f
        else -> settings.tileOpacity.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.65f
    }
    if (override == true && (style == Wp10TileStyle.CRYSTAL_CLEAR || opacity <= 0.02f)) {
        return TileSurfaceState(true, Wp10TileStyle.TINTED_TRANSLUCENT, 0.65f)
    }
    return TileSurfaceState(override != false, style, opacity)
}

internal fun notificationBadgeAlignment(iconPosition: TileIconPosition): Alignment =
    if (iconPosition == TileIconPosition.BOTTOM_END) Alignment.TopStart else Alignment.BottomEnd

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
    contentColor: Color = Color.White,
    onSelect: (TileIconPosition?) -> Unit
) {
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (allowInherit) {
            AppearanceChoice("Theo mặc định", selected == null, accentColor, "icon_position_inherit", contentColor) { onSelect(null) }
        }
        AppearanceChoice("Bố cục gốc", selected == TileIconPosition.ORIGINAL, accentColor, "icon_position_original", contentColor) {
            onSelect(TileIconPosition.ORIGINAL)
        }
        TileIconPosition.entries.filter { it != TileIconPosition.ORIGINAL }.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { value ->
                    val active = selected == value
                    Box(
                        Modifier.weight(1f).height(48.dp)
                            .background(if (active) accentColor.copy(alpha = 0.30f) else contentColor.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .border(1.dp, if (active) accentColor else contentColor.copy(alpha = 0.20f), RoundedCornerShape(8.dp))
                            .selectable(selected = active, role = Role.RadioButton) { onSelect(value) }
                            .semantics { contentDescription = value.label() }
                            .testTag("icon_position_" + value.name)
                            .padding(9.dp)
                    ) {
                        Box(Modifier.fillMaxSize().border(1.dp, contentColor.copy(alpha = 0.35f), RoundedCornerShape(3.dp))) {
                            Box(Modifier.align(value.asTileAlignment()).padding(3.dp).size(9.dp)
                                .background(if (active) accentColor else contentColor, CircleShape))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceChoice(label: String, active: Boolean, accentColor: Color, tag: String, contentColor: Color, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .background(if (active) accentColor.copy(alpha = 0.27f) else contentColor.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
            .selectable(selected = active, role = Role.RadioButton, onClick = onClick)
            .testTag(tag).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart
    ) { Text(label, color = contentColor, fontSize = 13.sp) }
}

@Composable
private fun VisibilityPicker(label: String, selected: Boolean?, accentColor: Color, prefix: String, contentColor: Color, onSelect: (Boolean?) -> Unit) {
    Text(label, color = contentColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf(null to "Mặc định", true to "Bật", false to "Tắt").forEach { (value, title) ->
            val active = selected == value
            Box(Modifier.weight(1f).heightIn(min = 48.dp)
                .background(if (active) accentColor.copy(alpha = 0.30f) else contentColor.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
                .selectable(selected = active, role = Role.RadioButton) { onSelect(value) }
                .semantics { contentDescription = "$label: $title" }
                .testTag(prefix + "_" + value.toString()), contentAlignment = Alignment.Center) {
                Text(title, color = contentColor, fontSize = 12.sp)
            }
        }
    }
}

internal data class TileAppearanceDraft(
    val position: TileIconPosition? = null,
    val background: Boolean? = null,
    val border: Boolean? = null
) {
    companion object {
        fun fromTile(tile: TileEntity) = TileAppearanceDraft(
            TileIconPosition.fromStored(tile.iconPositionOverride),
            tile.showTileBackgroundOverride,
            tile.showTileBorderOverride
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TileAppearanceDialog(
    tile: TileEntity, settings: LauncherSettings, accentColor: Color,
    onDismiss: () -> Unit, onSave: (TileIconPosition?, Boolean?, Boolean?) -> Unit,
    homeColumns: Int = if (settings.showMoreTiles) 6 else 4
) {
    val hasIcon = !tile.hasBoundOrLinkedWidget() && tile.tileType != TileType.CLOCK_CALENDAR && tile.tileType != TileType.SMART_FOLDER
    var draft by remember(tile.id) { mutableStateOf(TileAppearanceDraft.fromTile(tile)) }
    val resolved = draft.position ?: settings.defaultTileIconPosition
    val dark = settings.isDarkTheme
    val surface = if (dark) Color(0xFF1C1D22) else Color(0xFFF8F8FA)
    val primary = if (dark) Color(0xFFF3F3F6) else Color(0xFF202124)
    val secondary = primary.copy(alpha = 0.70f)
    val selectionColor = if (dark) Color(0xFFA0CFFF) else Color(0xFF145DA8)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollLimit = (LocalConfiguration.current.screenHeightDp * 0.58f).dp
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = surface,
        contentColor = primary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 12.dp)
            .testTag("tile_appearance_sheet")) {
            Text("Giao diện ô", color = primary, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            Text(tile.title, color = secondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(14.dp))

            // Keep only the settings body scrollable; the commit/cancel actions remain visible.
            Column(Modifier.fillMaxWidth().heightIn(max = scrollLimit)
                .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.fillMaxWidth().background(primary.copy(alpha = 0.045f), RoundedCornerShape(20.dp))
                    .padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Xem trước bố cục", color = secondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    BoxWithConstraints(Modifier.fillMaxWidth().height(112.dp)
                        .background(Color(0xFF393D52), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        val ratio = (tile.effectiveSpanX(homeColumns).toFloat() / tile.effectiveSpanY().coerceAtLeast(1)).coerceIn(0.35f, 4f)
                        val previewWidth = minOf((maxWidth - 20.dp).coerceAtLeast(24.dp), 192.dp, 92.dp * ratio)
                        val previewHeight = (previewWidth / ratio).coerceIn(20.dp, 92.dp)
                        val previewShape = RoundedCornerShape(settings.tileCornerRadiusDp.coerceIn(0, 24).dp)
                        val previewSurface = resolveTileSurface(settings, draft.background)
                        val previewOpacity = if (previewSurface.style == Wp10TileStyle.FLUENT_ACRYLIC)
                            previewSurface.opacity.coerceIn(0.08f, 0.72f) else previewSurface.opacity
                        Box(Modifier.size(previewWidth, previewHeight)
                            .background(if (previewSurface.visible) accentColor.copy(alpha = previewOpacity) else Color.Transparent, previewShape)
                            .then(if (previewSurface.hasDecorativeBorder(settings, draft.border))
                                Modifier.border(1.dp, Color.White.copy(alpha = 0.75f), previewShape) else Modifier)
                            .padding(5.dp)) {
                            if (hasIcon) {
                                Box(Modifier.align(resolved.asTileAlignment()).size(18.dp).background(Color.White, RoundedCornerShape(5.dp)))
                            } else {
                                Text(if (tile.tileType == TileType.SMART_FOLDER) "Nhóm" else "Tiện ích", color = Color.White,
                                    fontSize = 11.sp, maxLines = 1, modifier = Modifier.align(Alignment.Center))
                            }
                        }
                    }
                }
                if (hasIcon) {
                    Column(Modifier.fillMaxWidth().background(primary.copy(alpha = 0.045f), RoundedCornerShape(20.dp))
                        .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Vị trí icon", fontWeight = FontWeight.SemiBold, color = primary, fontSize = 15.sp)
                        Text(if (draft.position == null) "Theo mặc định · " + resolved.label() else resolved.label(),
                            fontSize = 12.sp, color = secondary)
                        TileIconPositionPicker(draft.position, true, selectionColor, primary) {
                            draft = draft.copy(position = it)
                        }
                    }
                } else {
                    Text(if (tile.tileType == TileType.SMART_FOLDER) "Các ô trong nhóm giữ giao diện riêng."
                        else "Nội dung bên trong tiện ích do ứng dụng cung cấp quản lý.",
                        color = secondary, fontSize = 12.sp)
                }

                Column(Modifier.fillMaxWidth().background(primary.copy(alpha = 0.045f), RoundedCornerShape(20.dp))
                    .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VisibilityPicker("Hiển thị nền", draft.background, selectionColor, "tile_background", primary) {
                        draft = draft.copy(background = it)
                    }
                    Text("Tắt nền của launcher để tránh hai lớp nền trên tiện ích.", fontSize = 12.sp, color = secondary)
                    HorizontalDivider(color = primary.copy(alpha = 0.10f))
                    VisibilityPicker("Hiển thị viền", draft.border, selectionColor, "tile_border", primary) {
                        draft = draft.copy(border = it)
                    }
                }
                TextButton(onClick = { draft = TileAppearanceDraft() },
                    modifier = Modifier.align(Alignment.CenterHorizontally).testTag("tile_appearance_reset")) {
                    Text("Khôi phục mặc định", color = selectionColor)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    .testTag("tile_appearance_cancel")) {
                    Text("Hủy", color = primary)
                }
                Button(onClick = { onSave(draft.position, draft.background, draft.border) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("tile_appearance_save"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = surface)) {
                    Text("Lưu")
                }
            }
        }
    }
}
