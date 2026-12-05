package com.example.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class DrawerPageCapacityTest {
    @Test fun wholeRowsOnly() {
        assertEquals(20, drawerPageCapacity(550f, 100f, 4))
        assertEquals(24, drawerPageCapacity(410f, 100f, 6))
    }
    @Test fun shortOrInvalidViewportRemainsUsable() {
        assertEquals(4, drawerPageCapacity(12f, 100f, 4))
        assertEquals(4, drawerPageCapacity(Float.NaN, 100f, 4))
        assertEquals(6, drawerPageCapacity(550f, 0f, 9))
    }
}
