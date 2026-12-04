package com.example.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performTextInput
import com.example.data.model.AllAppsSortOrder
import com.example.data.model.AppCategory
import com.example.data.model.AppFolder
import com.example.data.model.AppItem
import com.example.data.model.LauncherSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class AppDrawerSettingsMutationTest {
    @get:Rule val compose = createComposeRule()
    private val app = AppItem(label = "Camera", packageName = "com.example.camera")

    @Test fun creatingFolderFromStaleUiKeepsUnrelatedLatestSetting() {
        val staleUiSettings = LauncherSettings(lockHomeLayout = false, useRealAppIcons = false)
        var latest = staleUiSettings.copy(lockHomeLayout = true)
        compose.setContent {
            MaterialTheme {
                AppDrawer(apps = listOf(app), homePages = emptyList(),
                    settings = staleUiSettings, onLaunchApp = {},
                    onPinAppToPage = { _, _ -> },
                    onMutateSettings = { edit -> edit(latest).also { latest = it } })
            }
        }
        val cell = compose.onNodeWithTag("drawer_app_grid_" + app.drawerKey)
        cell.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(700)
        cell.performTouchInput { up() }
        compose.onNodeWithText("Tạo thư mục").performClick()
        compose.runOnIdle {
            assertTrue(latest.lockHomeLayout)
            assertEquals(listOf(app.packageName), latest.appDrawerFolders.single().appPackages)
        }
    }

    @Test fun sortingChangesOnlySortModeAndKeepsManualOrder() {
        val initial = LauncherSettings(appDrawerCustomOrder = listOf(app.drawerKey),
            allAppsSortOrder = AllAppsSortOrder.CUSTOM, useRealAppIcons = false)
        var latest = initial.copy(lockHomeLayout = true)
        compose.setContent {
            MaterialTheme {
                AppDrawer(apps = listOf(app), homePages = emptyList(), settings = initial,
                    onLaunchApp = {}, onPinAppToPage = { _, _ -> },
                    onMutateSettings = { edit -> edit(latest).also { latest = it } })
            }
        }
        compose.onNodeWithTag("drawer_more_options").performClick()
        compose.onNodeWithText("Sắp xếp").performClick()
        compose.onNodeWithTag("drawer_sort_NAME_ASC").performClick()
        compose.runOnIdle {
            assertEquals(AllAppsSortOrder.NAME_ASC, latest.allAppsSortOrder)
            assertEquals(initial.appDrawerCustomOrder, latest.appDrawerCustomOrder)
            assertTrue(latest.lockHomeLayout)
        }
    }

    @Test fun folderBrowsingDoesNotExposeRemoveUntilEditAndRetainsApp() {
        val folder = AppFolder("existing", "Ảnh", listOf(app.packageName), AppCategory.ALL, 0)
        val state = mutableStateOf(LauncherSettings(appDrawerFolders = listOf(folder), useRealAppIcons = false))
        compose.setContent {
            MaterialTheme {
                AppDrawer(apps = listOf(app), homePages = emptyList(), settings = state.value,
                    onLaunchApp = {}, onPinAppToPage = { _, _ -> },
                    onMutateSettings = { edit -> edit(state.value).also { state.value = it } })
            }
        }
        compose.onNodeWithTag("app_folder_existing").performClick()
        compose.onNodeWithTag("drawer_folder_dialog").assertExists()
        compose.onAllNodesWithContentDescription("Bỏ Camera khỏi thư mục").assertCountEquals(0)
        compose.runOnIdle { assertEquals(listOf(folder), state.value.appDrawerFolders) }
        compose.onNodeWithTag("drawer_folder_edit").performClick()
        compose.onNodeWithContentDescription("Bỏ Camera khỏi thư mục").performClick()
        compose.runOnIdle { assertTrue(state.value.appDrawerFolders.isEmpty()) }
        compose.onNodeWithTag("drawer_app_grid_" + app.drawerKey).assertExists()
    }

    @Test fun customOrderWithManyAppsCanSwipeToAnotherPage() {
        val apps = (0 until 60).map { index ->
            AppItem(label = "App " + index.toString().padStart(2, '0'),
                packageName = "com.example.app" + index)
        }
        val settings = LauncherSettings(allAppsSortOrder = AllAppsSortOrder.CUSTOM,
            allAppsGridColumns = 4, useRealAppIcons = false)
        compose.setContent {
            MaterialTheme {
                AppDrawer(apps = apps, homePages = emptyList(), settings = settings,
                    onLaunchApp = {}, onPinAppToPage = { _, _ -> },
                    onMutateSettings = { edit -> edit(settings) })
            }
        }
        compose.onNodeWithTag("drawer_page_indicator").assertExists()
        compose.onNodeWithTag("drawer_horizontal_pages").performTouchInput { swipeLeft() }
        compose.waitForIdle()
        compose.onNodeWithTag("drawer_page_indicator").assertExists()
        compose.onAllNodesWithTag("drawer_app_grid_" + apps.first().drawerKey).assertCountEquals(0)
    }

    @Test fun gridFolderIsAccessibleWithoutFilterChipsAndSearchFindsGroupedApp() {
        val folder = AppFolder("existing", "Ảnh", listOf(app.packageName), AppCategory.ALL, 0)
        val settings = LauncherSettings(appDrawerFolders = listOf(folder), useRealAppIcons = false)
        compose.setContent {
            MaterialTheme {
                AppDrawer(apps = listOf(app), homePages = emptyList(), settings = settings,
                    onLaunchApp = {}, onPinAppToPage = { _, _ -> },
                    onMutateSettings = { edit -> edit(settings) })
            }
        }
        compose.onAllNodesWithTag("app_drawer_folder_bar").assertCountEquals(0)
        compose.onAllNodesWithText("+ Thư mục").assertCountEquals(0)
        compose.onNodeWithTag("drawer_app_grid_folder:existing").assertExists()
        compose.onNodeWithTag("app_drawer_bottom_bar").assertExists()
        compose.onNodeWithTag("drawer_more_options").assertExists()
        compose.onAllNodesWithTag("app_drawer_header").assertCountEquals(0)
        compose.onAllNodesWithTag("drawer_app_grid_" + app.drawerKey).assertCountEquals(0)
        compose.onNodeWithTag("app_search_button").performClick()
        compose.onNodeWithTag("app_search_input").performTextInput("Camera")
        compose.onNodeWithTag("drawer_app_grid_" + app.drawerKey).assertExists()
        compose.onNodeWithTag("open_native_finder").assertExists()
    }
}
