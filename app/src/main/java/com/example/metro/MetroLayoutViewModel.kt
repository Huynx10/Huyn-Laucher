package com.example.metro

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.widget.LumiaWidgetHostManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MetroLayoutState(
    val entries: List<MetroEntry> = emptyList(), val loaded: Boolean = false,
    val corrupt: Boolean = false, val saving: Boolean = false, val gap: Int = 4,
    val error: String? = null
)

/** One persistence owner survives Activity recreation; native IDs are released only after commit. */
class MetroLayoutViewModel @JvmOverloads constructor(application: Application, private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO) : AndroidViewModel(application) {
    private val store = MetroLayoutStore(application)
    private val host = LumiaWidgetHostManager.getInstance(application)
    private val mutableState = MutableStateFlow(MetroLayoutState())
    val state = mutableState.asStateFlow()
    init {
        viewModelScope.launch {
            val loaded = withContext(ioDispatcher) {
                val entries = store.read()
                MetroLayoutState(entries.orEmpty(), true, entries == null && store.hasStoredLayout(), gap = store.readGap())
            }
            mutableState.value = loaded
        }
    }
    fun clearError() { mutableState.value = mutableState.value.copy(error = null) }
    fun save(next: List<MetroEntry>, completed: (Boolean) -> Unit = {}) {
        val before = mutableState.value
        if (!before.loaded || before.saving || before.corrupt) { completed(false); return }
        mutableState.value = before.copy(saving = true)
        viewModelScope.launch {
            val ok = withContext(ioDispatcher + NonCancellable) {
                val saved = runCatching { store.write(next) }.getOrDefault(false)
                if (saved) {
                    val retained = next.filter { it.isWidget }.map { it.widgetId }.toSet()
                    before.entries.filter { it.isWidget && it.widgetId !in retained }
                        .forEach { host.releaseWidgetId(it.widgetId) }
                } else {
                    val previousIds = before.entries.filter { it.isWidget }.map { it.widgetId }.toSet()
                    next.filter { it.isWidget && it.widgetId !in previousIds }.forEach { host.releaseWidgetId(it.widgetId) }
                }
                saved
            }
            mutableState.value = before.copy(entries = if (ok) next else before.entries,
                error = if (ok) null else "Không lưu được bố cục. Hãy thử lại.")
            completed(ok)
        }
    }
    fun setGap(value: Int) {
        val before = mutableState.value
        if (!before.loaded || before.saving) return
        mutableState.value = before.copy(saving = true)
        viewModelScope.launch {
            val ok = withContext(ioDispatcher) { runCatching { store.writeGap(value) }.getOrDefault(false) }
            mutableState.value = before.copy(gap = if (ok) value.coerceIn(2, 8) else before.gap,
                error = if (ok) null else "Không lưu được cài đặt.")
        }
    }
}
