package com.biskyt.mytvlauncher.ui

import android.view.KeyEvent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.biskyt.mytvlauncher.BuildConfig
import com.biskyt.mytvlauncher.MainActivity
import com.biskyt.mytvlauncher.testutil.createUiComposeRule
import com.biskyt.mytvlauncher.testutil.focusedText
import com.biskyt.mytvlauncher.testutil.sendKey
import com.biskyt.mytvlauncher.testutil.waitAdvancingClock
import com.biskyt.mytvlauncher.testutil.waitForText
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 1.4.1 (the owner, 2026-12-12): the foot of Settings shows in full, with the Ko-fi and GitHub Sponsors links. */
@RunWith(AndroidJUnit4::class)
class SettingsFootUiTest {
    @get:Rule val rule = createUiComposeRule<MainActivity>()

    private fun down() {
        rule.sendKey(KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.ACTION_DOWN)
        rule.sendKey(KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.ACTION_UP)
        rule.waitAdvancingClock { true }
    }

    @Test
    fun `the remote reaches the support links at the foot of Settings, with the version above them in view`() {
        rule.waitAdvancingClock { rule.onAllNodes(hasText("Home")).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithContentDescription("Launcher settings").performClick()
        rule.waitForText("Accent colour")
        // Down from the last row lands on one of the two support buttons.
        fun onSupport() = rule.focusedText().let { "Ko-fi" in it || "Sponsors" in it }
        var presses = 0
        while (!onSupport() && presses++ < MOST_PRESSES) down()
        assertTrue("Focus: ${rule.focusedText()}", onSupport())
        // Both lines of the About text, whole: inside the screen from top to bottom.
        val screen = rule.onAllNodes(isRoot()).fetchSemanticsNodes().first().size.height
        listOf("Version ${BuildConfig.VERSION_NAME}", "No ads, no tracking and no analytics.").forEach { text ->
            val bounds = rule.onNode(hasText(text, substring = true)).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue("$text at $bounds, screen $screen high", bounds.top >= 0f && bounds.bottom <= screen)
        }
        rule.onNode(hasText("Ko-fi")).performClick()
        rule.waitForText("Open on this device")
        rule.waitForText("ko-fi.com/biskyt")
    }

    private companion object {
        const val MOST_PRESSES = 30
    }
}
