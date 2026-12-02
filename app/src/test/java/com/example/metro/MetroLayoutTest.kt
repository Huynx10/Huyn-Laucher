package com.example.metro

import org.junit.Assert.*
import org.junit.Test

class MetroLayoutTest {
    @Test fun mixedSizesDoNotOverlapOrEscapeGrid() {
        val entries = (0 until 120).map { MetroEntry("component:$it:profile", MetroSize.entries[it % 3]) }
        val packed = packMetroTiles(entries)
        val cells = mutableSetOf<Pair<Int, Int>>()
        assertEquals(entries, packed.map { it.entry })
        packed.forEach { p ->
            assertTrue(p.column >= 0 && p.column + p.entry.size.columns <= 4)
            for (x in p.column until p.column + p.entry.size.columns)
                for (y in p.row until p.row + p.entry.size.rows) assertTrue(cells.add(x to y))
        }
        assertEquals(packed, packMetroTiles(entries))
    }
    @Test fun fourSmallTilesFillOneRow() {
        assertEquals(listOf(0, 1, 2, 3), packMetroTiles((0..3).map { MetroEntry("$it", MetroSize.SMALL) }).map { it.column })
        assertTrue(packMetroTiles((0..3).map { MetroEntry("$it", MetroSize.SMALL) }).all { it.row == 0 })
    }
    @Test fun reorderPreservesIdentityAndSize() {
        val original = listOf(MetroEntry("a"), MetroEntry("b", MetroSize.WIDE), MetroEntry("c"))
        assertEquals(listOf(original[2], original[0], original[1]), reorderMetroTiles(original, "c", "a"))
        assertEquals(original, reorderMetroTiles(original, "missing", "a"))
        assertEquals(original, reorderMetroTiles(original, "a", "missing"))
    }
    @Test fun forwardReorderCanReachLastPosition() {
        val original = listOf(MetroEntry("a"), MetroEntry("b"), MetroEntry("c"))
        assertEquals(listOf(original[1], original[2], original[0]), reorderMetroTiles(original, "a", "c"))
        assertEquals(listOf(original[1], original[0]), reorderMetroTiles(original.take(2), "a", "b"))
    }
    @Test fun nativeWidgetKeepsMinimumHeightAndDoesNotOverlapFollowingTile() {
        val widget = MetroEntry("widget:1", MetroSize.WIDE, 1, "clock/.Provider", "Clock", 200, 300)
        val result = packMetroTiles(listOf(widget, MetroEntry("app")), 70f, 4f)
        assertEquals(4, result.first().columns)
        assertTrue(result.first().rows * 74 - 4 >= 300)
        assertTrue(result[1].row >= result.first().rows)
    }
    @Test fun emptyLayoutStaysEmptyAndProfilesStayDistinct() {
        assertTrue(packMetroTiles(emptyList()).isEmpty())
        assertEquals(2, packMetroTiles(listOf(MetroEntry("app:0"), MetroEntry("app:10"), MetroEntry("app:0"))).size)
    }
}
