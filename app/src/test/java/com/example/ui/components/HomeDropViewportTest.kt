package com.example.ui.components

import org.junit.Assert.*
import org.junit.Test

class HomeDropViewportTest {
    private val geometry = HomePageDropGeometry("home", 10f, 20f, 0f, 12f, 10f, 80f, 4,
        false, 4, 344f, 400f)

    @Test fun rawReleaseMustBeInsideMeasuredViewport() {
        assertTrue(geometry.containsReleasePoint(30f, 40f))
        assertFalse(geometry.containsReleasePoint(9f, 100f))
        assertFalse(geometry.containsReleasePoint(354f, 100f))
        assertFalse(geometry.containsReleasePoint(100f, 19f))
        assertFalse(geometry.containsReleasePoint(100f, 420f))
        assertFalse(geometry.containsReleasePoint(Float.NaN, 100f))
    }

    @Test fun transientFolderGapCannotCommitCanonicalDrop() {
        val displaced = geometry.copy(acceptsDrop = false)
        assertFalse(displaced.containsReleasePoint(100f, 100f))
        assertNull(displaced.resolveDrop(22f, 30f, 1))
        assertEquals(0 to 0, geometry.resolveDrop(22f, 30f, 1))
    }

    @Test fun unmeasuredViewportRejectsRelease() {
        assertFalse(geometry.copy(viewportHeightPx = null).containsReleasePoint(30f, 40f))
        assertFalse(geometry.copy(viewportWidthPx = 0f).containsReleasePoint(30f, 40f))
    }
}
