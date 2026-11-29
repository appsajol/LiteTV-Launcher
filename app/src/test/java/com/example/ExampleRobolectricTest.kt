package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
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
    fun mainActivityDisplaysCoreLauncherControls() {
        composeRule.onNodeWithTag("system_health_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("recent_apps_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_launcher_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_pill").assertIsDisplayed()
    }
}
