package com.example.metro

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** App-private storage, independent of Classic Room rows and settings snapshots. */
class MetroLayoutStore(context: Context) {
    private val preferences = context.getSharedPreferences("metro_home_v1", Context.MODE_PRIVATE)

    // Null means never initialized or invalid, while [] is an intentional empty Home.
    fun read(): List<MetroEntry>? {
        return try {
            val raw = preferences.getString("tiles", null) ?: return null
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val key = item.getString("appKey")
                require(key.isNotBlank())
                MetroEntry(key, MetroSize.valueOf(item.getString("size")),
                    item.optInt("widgetId", -1), item.optString("widgetProvider", ""),
                    item.optString("widgetLabel", ""), item.optInt("widgetMinWidthDp", 0).coerceAtLeast(0),
                    item.optInt("widgetMinHeightDp", 0).coerceAtLeast(0))
            }.distinctBy { it.appKey }
        } catch (_: Exception) {
            // Keep damaged input for recovery; callers must not silently overwrite it.
            null
        }
    }

    fun readGap(): Int = runCatching { preferences.getInt("gap", 4) }.getOrDefault(4).coerceIn(2, 8)
    fun writeGap(gap: Int): Boolean = preferences.edit().putInt("gap", gap.coerceIn(2, 8)).commit()

    fun hasStoredLayout(): Boolean = preferences.contains("tiles")

    /** Run on IO dispatcher; publish UI state only after durable success. */
    fun write(entries: List<MetroEntry>): Boolean {
        require(entries.all { it.appKey.isNotBlank() })
        require(entries.map { it.appKey }.distinct().size == entries.size)
        val array = JSONArray()
        entries.forEach { array.put(JSONObject().put("appKey", it.appKey).put("size", it.size.name)
            .put("widgetId", it.widgetId).put("widgetProvider", it.widgetProvider)
            .put("widgetLabel", it.widgetLabel).put("widgetMinWidthDp", it.widgetMinWidthDp)
            .put("widgetMinHeightDp", it.widgetMinHeightDp)) }
        return preferences.edit().putString("tiles", array.toString()).commit()
    }
}
