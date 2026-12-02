package com.example.metro

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.example.data.model.AppItem
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class MetroHomeUiTest {
    @get:Rule val compose = createComposeRule()
    @Test fun emptyHomeOffersAppsAndSettings() {
        var settings = 0
        var drawer = 0
        compose.setContent { MaterialTheme {
            MetroHomeBeta(emptyList(), emptyList(), false, false, 4.dp, {}, {},
                { drawer++ }, { settings++ }, {}, {})
        } }
        compose.onNodeWithText("Cài đặt").performClick()
        compose.onNodeWithText("Thêm ứng dụng").performClick()
        compose.runOnIdle { assertEquals(1, settings); assertEquals(1, drawer) }
    }
    @Test fun smallTileHasAccessibleNameAndLaunchesExactApp() {
        val app = AppItem("Mail work", "test.mail", launcherComponent = "test.mail/.Main", launcherUserSerial = 10)
        var launched: AppItem? = null
        compose.setContent { MaterialTheme {
            MetroHomeBeta(listOf(MetroEntry(app.drawerKey, MetroSize.SMALL)), listOf(app), false, false,
                4.dp, {}, {}, {}, {}, { launched = it }, {})
        } }
        compose.onNodeWithContentDescription("Mail work").performClick()
        compose.runOnIdle { assertEquals(app, launched) }
    }
    @Test fun editingTapDoesNotLaunchApp() {
        val app = AppItem("Mail", "test.mail")
        var launched = false
        compose.setContent { MaterialTheme {
            MetroHomeBeta(listOf(MetroEntry(app.drawerKey)), listOf(app), true, false,
                4.dp, {}, {}, {}, {}, { launched = true }, {})
        } }
        compose.onNodeWithContentDescription("Mail").performClick()
        compose.runOnIdle { assertFalse(launched) }
        compose.onNodeWithContentDescription("Bỏ ghim Mail").assertExists()
    }
}
