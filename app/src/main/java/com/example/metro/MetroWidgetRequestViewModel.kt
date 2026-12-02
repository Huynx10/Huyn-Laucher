package com.example.metro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

/** Result callbacks and a recreated UI share this one pending request. */
class MetroWidgetRequestViewModel(private val saved: SavedStateHandle) : ViewModel() {
    private var idState by mutableIntStateOf(saved["id"] ?: -1)
    private var providerState by mutableStateOf(saved.get<String>("provider") ?: "")
    private var replacementState by mutableStateOf(saved.get<String>("replacement"))
    private var readyState by mutableStateOf(saved["ready"] ?: false)
    var widgetId: Int
        get() = idState
        set(value) { idState = value; saved["id"] = value }
    var provider: String
        get() = providerState
        set(value) { providerState = value; saved["provider"] = value }
    var replacingKey: String?
        get() = replacementState
        set(value) { replacementState = value; saved["replacement"] = value }
    var ready: Boolean
        get() = readyState
        set(value) { readyState = value; saved["ready"] = value }
}
