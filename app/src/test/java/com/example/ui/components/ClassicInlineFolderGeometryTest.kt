package com.example.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class ClassicInlineFolderGeometryTest {
    @Test fun expandsImmediatelyBelowWhenNoNeighborCrosses() {
        assertEquals(3, resolveInlineFolderBoundary(3, listOf(0 to 3, 3 to 5, 7 to 8)))
    }

    @Test fun neverSplitsTallWidgetOrChainedNeighbor() {
        assertEquals(9, resolveInlineFolderBoundary(3, listOf(0 to 3, 2 to 6, 5 to 9, 9 to 11)))
    }

    @Test fun emptyAndBottomFoldersHaveStableBoundary() {
        assertEquals(8, resolveInlineFolderBoundary(8, emptyList()))
        assertEquals(60, resolveInlineFolderBoundary(60, listOf(52 to 60)))
    }
}
