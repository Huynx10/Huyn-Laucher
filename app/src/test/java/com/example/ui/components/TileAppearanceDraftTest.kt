package com.example.ui.components

import com.example.data.model.TileEntity
import com.example.data.model.TileIconPosition
import org.junit.Assert.*
import org.junit.Test

class TileAppearanceDraftTest {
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
