package com.example.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class DrawerNestedEdgePolicyTest {
    @Test fun innerPageTakesPrecedenceOverHome() {
        assertEquals(-1, drawerInnerEdgeDirection(0.02f, 1, 3))
        assertEquals(0, drawerHomeEdgeDirection(true, true, true, false, 0.02f, innerCanGoLeft = true))
        assertEquals(1, drawerInnerEdgeDirection(0.98f, 1, 3))
        assertEquals(0, drawerHomeEdgeDirection(true, true, true, false, 0.98f, innerCanGoRight = true))
    }

    @Test fun boundaryLetsOuterHomePagerHandleRelease() {
        assertEquals(0, drawerInnerEdgeDirection(0.02f, 0, 3))
        assertEquals(-1, drawerHomeEdgeDirection(true, true, true, false, 0.02f))
        assertEquals(0, drawerInnerEdgeDirection(0.98f, 2, 3))
        assertEquals(1, drawerHomeEdgeDirection(true, true, true, false, 0.98f))
        assertEquals(0, drawerHomeEdgeDirection(true, true, false, false, 0.02f))
        assertEquals(0, drawerInnerEdgeDirection(Float.NaN, 1, 3))
    }
}
