package com.example.metro

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Isolated Metro Home beta surface. No changes to Classic Home, Drawer or persistence.
 * Integration must pass real app-launch callbacks and the existing drawer opener.
 */
data class MetroTile(
    val id: String,
    val label: String,
    val size: MetroTileSize = MetroTileSize.SMALL,
    val color: Color = Color(0xFF0078D7)
)

enum class MetroTileSize { SMALL, MEDIUM, WIDE }

@Composable
fun MetroHomeBeta(
    tiles: List<MetroTile>,
    onOpenTile: (MetroTile) -> Unit,
    onOpenExistingDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var horizontalDrag by remember { mutableFloatStateOf(0f) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101010))
            .pointerInput(onOpenExistingDrawer) {
                detectHorizontalDragGestures(
                    onDragStart = { horizontalDrag = 0f },
                    onHorizontalDrag = { change, amount ->
                        horizontalDrag += amount
                        if (amount < 0f) change.consume()
                    },
                    onDragEnd = {
                        if (horizontalDrag < -90f) onOpenExistingDrawer()
                        horizontalDrag = 0f
                    },
                    onDragCancel = { horizontalDrag = 0f }
                )
            }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Start", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.height(12.dp))
        // Wide spans a row; medium spans two small cells. The beta renderer
        // deliberately keeps ordering deterministic until drag/drop is integrated.
        tiles.forEach { tile ->
            val tileHeight = when (tile.size) {
                MetroTileSize.SMALL -> 76.dp
                MetroTileSize.MEDIUM -> 156.dp
                MetroTileSize.WIDE -> 156.dp
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (tile.size == MetroTileSize.SMALL) 0.48f else 1f)
                    .height(tileHeight)
                    .background(tile.color)
                    .clickable { onOpenTile(tile) }
                    .padding(12.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text(tile.label, color = Color.White, fontSize = 15.sp)
            }
        }
    }
}
