package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.data.model.AllAppsSortOrder
import com.example.data.model.AppCategory
import com.example.data.model.AppFolder
import com.example.data.model.LauncherSettings
import org.junit.Assert.*
import org.junit.Test

class DrawerFolderMemberDropTest {
    @Test fun onlyMeasuredOutsideReleaseCanRemove() {
        val viewport = Rect(0f, 0f, 400f, 800f)
        val folder = Rect(30f, 150f, 370f, 550f)
        assertTrue(folderMemberDropOutside(Offset(200f, 600f), folder, viewport))
        assertFalse(folderMemberDropOutside(Offset(200f, 400f), folder, viewport))
        assertFalse(folderMemberDropOutside(Offset(200f, 801f), folder, viewport))
        assertFalse(folderMemberDropOutside(Offset(Float.NaN, 600f), folder, viewport))
        assertFalse(folderMemberDropOutside(Offset(200f, 600f), null, viewport))
    }

    @Test fun draggingOutKeepsOrderAndUnrelatedSettings() {
        val initial = LauncherSettings(lockHomeLayout = true, allAppsSortOrder = AllAppsSortOrder.CUSTOM,
            appDrawerFolders = listOf(
                AppFolder("one", "One", listOf("a", "b"), AppCategory.ALL, 0),
                AppFolder("two", "Two", listOf("c"), AppCategory.ALL, 1)),
            appDrawerCustomOrder = listOf("app:z", "folder:one", "folder:two"))
        val result = removeDrawerFolderMember(initial, "one", "a", "app:a", emptyList(), true)
        assertEquals(listOf("b"), result.appDrawerFolders.first().appPackages)
        assertEquals(initial.appDrawerFolders.last(), result.appDrawerFolders.last())
        assertEquals(listOf("app:z", "folder:one", "app:a", "folder:two"), result.appDrawerCustomOrder)
        assertTrue(result.lockHomeLayout)
        assertEquals(initial, removeDrawerFolderMember(initial, "missing", "a", "app:a", emptyList(), true))
    }
}
