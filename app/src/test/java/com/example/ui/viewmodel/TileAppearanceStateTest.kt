package com.example.ui.viewmodel

import com.example.data.model.LauncherSettings
import com.example.data.model.TileIconPosition
import com.example.data.model.Wp10TileStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.updateAndGet
import org.junit.Assert.assertEquals
import org.junit.Test

class TileAppearanceStateTest {
    @Test
    fun iconPositionEditMergesWithoutOverwritingNewerSettings() {
        val baseline = LauncherSettings()
        val latest = baseline.copy(showMoreTiles = true, tileOpacity = 0.2f)
        val result = latest.mergeAdvancedEdits(baseline,
            baseline.copy(defaultTileIconPosition = TileIconPosition.BOTTOM_END))
        assertEquals(TileIconPosition.BOTTOM_END, result.defaultTileIconPosition)
        assertEquals(true, result.showMoreTiles)
        assertEquals(0.2f, result.tileOpacity)
    }

    @Test
    fun unrelatedSettingChangeThenTransparentKeepsLatestLayoutAndWidgetPreferences() {
        val state = MutableStateFlow(LauncherSettings())
        val staleComposeSnapshot = state.value
        val latest = staleComposeSnapshot.copy(
            defaultHomePageId = "page_home_2",
            showMoreTiles = true,
            autoArrangeTiles = true,
            lockHomeLayout = true,
            wp10RevealBorder = false,
            tileCornerRadiusDp = 8,
            tileSpacingDp = 10,
            customAppCategories = mapOf("com.example.clock" to "TOOLS")
        )
        state.value = latest

        // Simulate a delayed click in a screen still holding staleComposeSnapshot.
        state.updateTileAppearanceFromLatest { Wp10TileStyle.CRYSTAL_CLEAR to 0f }

        assertEquals(
            latest.copy(wp10TileStyle = Wp10TileStyle.CRYSTAL_CLEAR, tileOpacity = 0f),
            state.value
        )
    }

    @Test
    fun repeatedAppearanceUpdatesUseCurrentStateAndClampOpacity() {
        val state = MutableStateFlow(LauncherSettings())
        state.updateTileAppearanceFromLatest { current -> current.wp10TileStyle.next() to 0.38f }
        state.value = state.value.copy(defaultHomePageId = "page_home_3")
        state.updateTileAppearanceFromLatest { current -> current.wp10TileStyle.next() to -1f }

        assertEquals(Wp10TileStyle.FLUENT_ACRYLIC, state.value.wp10TileStyle)
        assertEquals(0f, state.value.tileOpacity)
        assertEquals("page_home_3", state.value.defaultHomePageId)
    }

    @Test
    fun advancedSettingAfterTransparentPreservesLatestAppearance() {
        val state = MutableStateFlow(LauncherSettings())
        val staleAdvancedSnapshot = state.value

        state.updateTileAppearanceFromLatest { Wp10TileStyle.CRYSTAL_CLEAR to 0f }
        state.updateAndGet { latest ->
            latest.mergeAdvancedEdits(staleAdvancedSnapshot, staleAdvancedSnapshot.copy(isDarkTheme = false))
        }

        assertEquals(Wp10TileStyle.CRYSTAL_CLEAR, state.value.wp10TileStyle)
        assertEquals(0f, state.value.tileOpacity)
        assertEquals(false, state.value.isDarkTheme)
    }

    @Test
    fun staleAdvancedEditDoesNotRevertOtherAdvancedOrHomeChanges() {
        val state = MutableStateFlow(LauncherSettings())
        val baseline = state.value
        state.updateAndGet { current -> current.copy(showMoreTiles = true, defaultHomePageId = "page_home_2") }
        state.updateAndGet { current -> current.mergeAdvancedEdits(baseline, baseline.copy(isDarkTheme = false)) }
        state.updateAndGet { current -> current.mergeAdvancedEdits(baseline, baseline.copy(quickNotes = "Saved note")) }

        assertEquals(true, state.value.showMoreTiles)
        assertEquals(false, state.value.isDarkTheme)
        assertEquals("Saved note", state.value.quickNotes)
        assertEquals("page_home_2", state.value.defaultHomePageId)
    }
}
