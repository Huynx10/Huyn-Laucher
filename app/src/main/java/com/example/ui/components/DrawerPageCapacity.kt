package com.example.ui.components

/** At least one row even in short landscape windows; never divide by zero. */
internal fun drawerPageCapacity(availableHeightDp: Float, rowHeightDp: Float, columns: Int): Int {
    val safeColumns = columns.coerceIn(3, 6)
    if (!availableHeightDp.isFinite() || !rowHeightDp.isFinite() || rowHeightDp <= 0f) return safeColumns
    return (availableHeightDp / rowHeightDp).toInt().coerceIn(1, 12) * safeColumns
}
