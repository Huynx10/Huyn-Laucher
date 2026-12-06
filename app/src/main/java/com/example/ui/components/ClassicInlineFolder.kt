package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*

/**
 * Insert a full-width band after the folder. If a neighbor spans this boundary,
 * move the boundary below it instead of splitting or covering the native widget.
 * All intervals are canonical rows, not persisted updates.
 */
internal fun resolveInlineFolderBoundary(folderBottom: Int, intervals: List<Pair<Int, Int>>): Int {
    var row = folderBottom
    while (true) {
        val next = intervals.filter { (start, end) -> start < row && end > row }
            .maxOfOrNull { it.second } ?: return row
        row = next
    }
}

@Composable
internal fun ClassicFolderTilePreview(
    tile: TileEntity, settings: LauncherSettings, installedApps: List<AppItem>
) {
    val items = remember(tile.packageName, installedApps, settings.customAppCategories) {
        SmartFolderConfig.resolveEffectiveItems(SmartFolderConfig.fromTile(tile),
            installedApps, settings.customAppCategories)
    }
    BoxWithConstraints(Modifier.fillMaxSize().padding(5.dp)
        .testTag("classic_folder_preview_" + tile.id)) {
        val columns = if (maxWidth >= 120.dp) 3 else 2
        val rows = if (maxHeight >= 105.dp) 3 else 2
        val showTitle = maxHeight >= 64.dp
        val gap = 3.dp
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap)) {
            if (items.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Nhóm", color = Color.White, fontSize = 11.sp)
                }
            } else {
                val capacity = rows * columns
                val visible = items.take(capacity)
                for (row in 0 until rows) {
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                        for (col in 0 until columns) {
                            val index = row * columns + col
                            val member = visible.getOrNull(index)
                            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                if (member != null) {
                                    BoxWithConstraints(Modifier.fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.18f),
                                            RoundedCornerShape(settings.tileCornerRadiusDp.coerceIn(0, 8).dp)),
                                        contentAlignment = Alignment.Center) {
                                        val iconSize = (minOf(maxWidth, maxHeight) * 0.65f).coerceAtLeast(1.dp)
                                        if (index == capacity - 1 && items.size > capacity) {
                                            Text("+" + (items.size - capacity + 1), color = Color.White,
                                                fontSize = 10.sp, maxLines = 1)
                                        } else {
                                            SmartFolderMiniIcon(member,
                                                settings.useRealAppIcons &&
                                                    installedApps.count { it.packageName == member.packageName } == 1,
                                                iconSize)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (showTitle) {
                Text(tile.title, color = Color.White, fontSize = 10.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
internal fun ClassicInlineFolderPanel(
    folder: TileEntity, items: List<SmartFolderItem>, settings: LauncherSettings,
    telemetry: SystemTelemetry, installedApps: List<AppItem>,
    columns: Int, unitSize: Dp, spacing: Dp,
    onLaunch: (SmartFolderItem) -> Unit,
    onCollapse: () -> Unit,
    onManage: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.20f))
        .padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(folder.title, color = Color.White, fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 8.dp))
            if (!settings.lockHomeLayout) {
                TextButton(onClick = onManage, modifier = Modifier.testTag("inline_folder_manage")) {
                    Text("Quản lý", color = Color.White, fontSize = 12.sp)
                }
            }
            TextButton(onClick = onCollapse, modifier = Modifier.testTag("inline_folder_collapse")) {
                Text("Thu gọn", color = Color.White, fontSize = 12.sp)
            }
        }
        if (items.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Nhóm chưa có ứng dụng", color = Color.White, fontSize = 12.sp)
            }
        } else {
            // Bounded viewport and lazy member composition also work for large folders.
            // Existing Home snapshots retain their size/appearance. Never host native widgets here.
            LazyVerticalGrid(columns = GridCells.Fixed(columns), modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalArrangement = Arrangement.spacedBy(spacing),
                contentPadding = PaddingValues(bottom = 6.dp)) {
                itemsIndexed(items, key = { index, item -> item.id + "_" + index },
                    span = { _, item -> GridItemSpan(
                        item.sourceTile?.effectiveSpanX(columns)?.coerceIn(1, columns) ?: 1
                    ) }) { index, item ->
                    val source = item.sourceTile?.takeIf { !it.hasBoundOrLinkedWidget() }
                    val child = (source ?: TileEntity(
                        id = item.id, title = item.title, packageName = item.packageName,
                        tileType = if (item.tileType == TileType.SMART_FOLDER || item.tileType == TileType.WIDGET)
                            TileType.APP else item.tileType,
                        size = TileSize.SMALL, customIconName = item.customIconName
                    )).copy(id = "inline_" + folder.id + "_" + index, appWidgetId = -1, widgetProvider = "")
                    val height = unitSize * child.effectiveSpanY() + spacing * (child.effectiveSpanY() - 1)
                    TileView(tile = child, settings = settings, telemetry = telemetry,
                        isTileSelected = false, isHomeEditMode = false, installedApps = installedApps,
                        modifier = Modifier.fillMaxWidth().height(height).testTag("inline_folder_member_" + index),
                        onClick = { onLaunch(item) },
                        onLongClick = { if (!settings.lockHomeLayout) onManage() },
                        onResize = {}, onUnpin = {})
                }
            }
        }
    }
}
