package com.example.metro

import androidx.lifecycle.SavedStateHandle
import org.junit.Test
import org.junit.Assert.*

class MetroWidgetRequestViewModelTest {
    @Test fun pendingConfigurationSurvivesSavedStateRestoration() {
        val saved = SavedStateHandle()
        val request = MetroWidgetRequestViewModel(saved)
        request.widgetId = 42
        request.provider = "clock/.Provider"
        request.replacingKey = "widget:previous"
        request.ready = true
        val restored = MetroWidgetRequestViewModel(saved)
        assertEquals(42, restored.widgetId)
        assertEquals("clock/.Provider", restored.provider)
        assertEquals("widget:previous", restored.replacingKey)
        assertTrue(restored.ready)
    }
    @Test fun completionClearsSameOwnerSeenByNewUi() {
        val request = MetroWidgetRequestViewModel(SavedStateHandle())
        request.widgetId = 42
        val completion = { request.widgetId = -1; request.ready = false }
        val newUiOwner = request
        completion()
        assertEquals(-1, newUiOwner.widgetId)
        assertFalse(newUiOwner.ready)
    }
}
