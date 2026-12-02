package com.example.metro

/** Stable identity is the launcher component + user profile, never the displayed label. */
data class MetroEntry(val appKey: String, val size: MetroSize = MetroSize.MEDIUM)
enum class MetroSize(val columns: Int, val rows: Int) { SMALL(1, 1), MEDIUM(2, 2), WIDE(4, 2) }
data class MetroPlacement(val entry: MetroEntry, val column: Int, val row: Int)

/** First-fit packing retains input ordering, is density independent and never overlaps. */
fun packMetroTiles(entries: List<MetroEntry>): List<MetroPlacement> {
    val occupied = mutableSetOf<Pair<Int, Int>>()
    return entries.distinctBy { it.appKey }.map { entry ->
        var row = 0
        var column: Int
        while (true) {
            column = (0..(4 - entry.size.columns)).firstOrNull { x ->
                (x until x + entry.size.columns).all { c ->
                    (row until row + entry.size.rows).all { r -> (c to r) !in occupied }
                }
            } ?: -1
            if (column >= 0) break
            row++
        }
        for (c in column until column + entry.size.columns)
            for (r in row until row + entry.size.rows) occupied.add(c to r)
        MetroPlacement(entry, column, row)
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
