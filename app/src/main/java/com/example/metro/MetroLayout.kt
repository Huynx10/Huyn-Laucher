package com.example.metro

/** Stable identity is the launcher component + user profile, never the displayed label. */
data class MetroEntry(
    val appKey: String, val size: MetroSize = MetroSize.MEDIUM,
    val widgetId: Int = -1, val widgetProvider: String = "", val widgetLabel: String = "",
    val widgetMinWidthDp: Int = 0, val widgetMinHeightDp: Int = 0
) { val isWidget: Boolean get() = widgetProvider.isNotBlank() }
enum class MetroSize(val columns: Int, val rows: Int) { SMALL(1, 1), MEDIUM(2, 2), WIDE(4, 2) }
data class MetroPlacement(val entry: MetroEntry, val column: Int, val row: Int,
    val columns: Int = entry.size.columns, val rows: Int = entry.size.rows)

/** First-fit packing retains input ordering, is density independent and never overlaps. */
fun packMetroTiles(entries: List<MetroEntry>, unitDp: Float = 80f, gapDp: Float = 4f): List<MetroPlacement> {
    val occupied = mutableSetOf<Pair<Int, Int>>()
    return entries.distinctBy { it.appKey }.map { entry ->
        val columns = if (entry.isWidget) 4 else entry.size.columns
        val rows = if (entry.isWidget) kotlin.math.ceil((entry.widgetMinHeightDp + gapDp) /
            (unitDp + gapDp).coerceAtLeast(1f)).toInt().coerceAtLeast(2) else entry.size.rows
        var row = 0
        var column: Int
        while (true) {
            column = (0..(4 - columns)).firstOrNull { x ->
                (x until x + columns).all { c ->
                    (row until row + rows).all { r -> (c to r) !in occupied }
                }
            } ?: -1
            if (column >= 0) break
            row++
        }
        for (c in column until column + columns)
            for (r in row until row + rows) occupied.add(c to r)
        MetroPlacement(entry, column, row, columns, rows)
    }
}

fun reorderMetroTiles(entries: List<MetroEntry>, movingKey: String, beforeKey: String): List<MetroEntry> {
    if (movingKey == beforeKey) return entries
    val moving = entries.firstOrNull { it.appKey == movingKey } ?: return entries
    if (entries.none { it.appKey == beforeKey }) return entries
    val result = entries.filterNot { it.appKey == movingKey }.toMutableList()
    result.add(entries.indexOfFirst { it.appKey == beforeKey }.coerceAtMost(result.size), moving)
    return result
}
