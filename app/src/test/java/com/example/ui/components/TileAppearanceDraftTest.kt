package com.example.ui.components

import com.example.data.model.TileEntity
import com.example.data.model.TileIconPosition
import org.junit.Assert.*
import com.example.data.model.LauncherSettings
import com.example.data.model.Wp10TileStyle
import androidx.compose.ui.Alignment
import org.junit.Test

class TileAppearanceDraftTest {
    @Test fun explicitBackgroundOnOverridesClearButInheritanceDoesNot() {
        val settings = LauncherSettings(wp10TileStyle = Wp10TileStyle.CRYSTAL_CLEAR)
        val inherited = resolveTileSurface(settings, null)
        assertEquals(Wp10TileStyle.CRYSTAL_CLEAR, inherited.style)
        assertEquals(0f, inherited.opacity, 0.001f)
        val shown = resolveTileSurface(settings, true)
        assertTrue(shown.visible)
        assertEquals(Wp10TileStyle.TINTED_TRANSLUCENT, shown.style)
        assertTrue(shown.opacity >= 0.35f)
        assertFalse(resolveTileSurface(settings, false).visible)
        assertFalse(shown.hasDecorativeBorder(settings, false))
        assertTrue(resolveTileSurface(settings, false).hasDecorativeBorder(settings, true))
    }

    @Test fun explicitBottomEndIconDoesNotShareBadgeCorner() {
        assertEquals(Alignment.TopStart, notificationBadgeAlignment(TileIconPosition.BOTTOM_END))
        assertEquals(Alignment.BottomEnd, notificationBadgeAlignment(TileIconPosition.ORIGINAL))
    }

    @Test fun restoresIndependentOverridesWithoutMutatingOriginalTile() {
        val original = TileEntity("widget", "Widget", iconPositionOverride = "TOP_END",
            showTileBackgroundOverride = false, showTileBorderOverride = true)
        val draft = TileAppearanceDraft.fromTile(original)
        assertEquals(TileIconPosition.TOP_END, draft.position)
        assertEquals(false, draft.background)
        assertEquals(true, draft.border)
        val changed = draft.copy(border = false)
        assertEquals(false, changed.background)
        assertEquals(false, changed.border)
        assertEquals(true, original.showTileBorderOverride)
    }

    @Test fun resetInheritsAllDefaultsAndUnknownLegacyPositionIsSafe() {
        val original = TileEntity("app", "App", iconPositionOverride = "UNKNOWN")
        assertEquals(TileAppearanceDraft(), TileAppearanceDraft.fromTile(original))
        assertEquals(TileAppearanceDraft(),
            TileAppearanceDraft(TileIconPosition.CENTER, true, false)
                .copy(position = null, background = null, border = null))
    }
}
