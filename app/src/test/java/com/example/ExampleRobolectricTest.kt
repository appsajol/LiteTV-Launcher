package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w960dp-h540dp-land")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appNameMatchesLiteTvLauncher14() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LiteTV Launcher 14", appName)
    }

    @Test
    fun formatUtilsFormatsBytesSafely() {
        assertEquals("0 MB", FormatUtils.formatBytes(0L))
        assertEquals("512 MB", FormatUtils.formatBytes(512L * 1024L * 1024L))
        assertEquals("2.00 GB", FormatUtils.formatBytes(2L * 1024L * 1024L * 1024L))
    }

    @Test
    fun mainActivityDisplaysUpdatedHomeLayoutControls() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("home_dock_row_2").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("home_clock_text").assertIsDisplayed()
        composeRule.onNodeWithTag("home_date_text").assertIsDisplayed()
        composeRule.onNodeWithTag("home_greeting_text").assertIsDisplayed()
        composeRule.onNodeWithTag("hdmi_1_button").assertIsDisplayed()
        composeRule.onNodeWithTag("hdmi_2_button").assertIsDisplayed()
        composeRule.onNodeWithTag("wifi_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("system_health_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("edit_home_apps_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("home_dock_row_2")
            .performScrollToNode(hasTestTag("switch_launcher_pill"))
        composeRule.onNodeWithTag("switch_launcher_pill").assertIsDisplayed()
    }
}
