package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.data.model.AllAppsSortOrder
import com.example.data.model.LauncherSettings

/** Only a measured in-window release beyond the folder is a valid drag-out. */
internal fun folderMemberDropOutside(point: Offset, folder: Rect?, viewport: Rect?): Boolean =
    point.x.isFinite() && point.y.isFinite() && folder != null && viewport != null &&
        folder.width > 0f && folder.height > 0f && viewport.width > 0f && viewport.height > 0f &&
        viewport.contains(point) && !folder.contains(point)

/** Keep the app next to its former folder in custom order; do not touch any other folder. */
internal fun removeDrawerFolderMember(
    latest: LauncherSettings, folderId: String, packageName: String, appKey: String,
    visibleKeys: List<String>, returnToGrid: Boolean
): LauncherSettings {
    val source = latest.appDrawerFolders.firstOrNull { it.id == folderId } ?: return latest
    if (packageName !in source.appPackages) return latest
    val folderKey = "folder:" + folderId
    val updated = latest.appDrawerFolders.mapNotNull { folder ->
        if (folder.id != folderId) folder else {
            val remaining = folder.appPackages.filterNot { it == packageName }
            if (remaining.isEmpty()) null else folder.copy(appPackages = remaining)
        }
    }
    val validFolderKeys = updated.map { "folder:" + it.id }.toSet()
    val order = latest.appDrawerCustomOrder.toMutableList()
    if (returnToGrid && latest.allAppsSortOrder == AllAppsSortOrder.CUSTOM &&
        updated.none { packageName in it.appPackages }) {
        val combined = (order + visibleKeys).distinct().filterNot { it == appKey }.toMutableList()
        val index = combined.indexOf(folderKey)
        combined.add(if (index < 0) combined.size else index + 1, appKey)
        order.clear()
        order.addAll(combined)
    }
    return latest.copy(appDrawerFolders = updated,
        appDrawerCustomOrder = order.filter { !it.startsWith("folder:") || it in validFolderKeys })
}
