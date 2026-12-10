package com.biskyt.mytvlauncher.ui

import android.view.KeyEvent
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.biskyt.mytvlauncher.MainActivity
import com.biskyt.mytvlauncher.container
import com.biskyt.mytvlauncher.testutil.FakeChannels
import com.biskyt.mytvlauncher.testutil.addItemOptions
import com.biskyt.mytvlauncher.testutil.createUiComposeRule
import com.biskyt.mytvlauncher.testutil.idleFrames
import com.biskyt.mytvlauncher.testutil.otherThreads
import com.biskyt.mytvlauncher.testutil.sendKey
import com.biskyt.mytvlauncher.testutil.waitAdvancingClock
import com.biskyt.mytvlauncher.testutil.waitForText
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/** 0.4.0: the apps' channel rows, their switches, and the top bar's clock and network status. */
@RunWith(AndroidJUnit4::class)
class ChannelsUiTest {
    @get:Rule val rule = createUiComposeRule<MainActivity>()

    private val film = FakeChannels.films.items.single().title

    private fun shown(description: String) = rule.onAllNodes(hasContentDescription(description)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun `a channel's row shows its items under its name and its app's`() {
        try {
            rule.waitAdvancingClock { rule.onAllNodes(hasText("Free films")).fetchSemanticsNodes().isNotEmpty() }
        } catch (e: ComposeTimeoutException) {
            val c = rule.activity.container
            val state = "rows=${c.channelRows.value?.map { it.name }} shown=${c.channelsShown.value} allowed=${c.channels.allowed.value} " +
                "reads=${FakeChannels.reads} saved=${runBlocking { c.db.channelItems().all() }.size}"
            throw AssertionError("No channel row. $state\nThreads:\n${otherThreads()}", e)
        }
        rule.waitAdvancingClock { shown(film) }
    }

    @Test
    fun `Menu on a channel card of an app with no options screen opens the launcher's menu`() {
        rule.waitAdvancingClock { shown(film) }
        rule.onNodeWithContentDescription(film).requestFocus()
        rule.sendKey(KeyEvent.KEYCODE_MENU, KeyEvent.ACTION_DOWN)
        rule.sendKey(KeyEvent.KEYCODE_MENU, KeyEvent.ACTION_UP)
        rule.waitForText("Hide this channel")
    }

    /** 1.3.1 (the owner, 2026-12-10): a channel card of an app with its own options screen (MyTVPlayer 1.59.0) opens it. */
    @Test
    fun `Menu on a channel card of an app with its own options opens the app's menu, not the launcher's`() {
        val app = FakeChannels.films.packageName
        val action = rule.activity.addItemOptions(app)
        rule.waitAdvancingClock { shown(film) }
        rule.onNodeWithContentDescription(film).requestFocus()
        rule.sendKey(KeyEvent.KEYCODE_MENU, KeyEvent.ACTION_DOWN)
        rule.sendKey(KeyEvent.KEYCODE_MENU, KeyEvent.ACTION_UP)
        val started = shadowOf(rule.activity.application).nextStartedActivity
        assertEquals(action, started?.action)
        assertEquals(app, started.`package`)
        assertEquals("1", started.getStringExtra("key"))
        rule.idleFrames()
        assertTrue(rule.onAllNodes(hasText("Hide this channel")).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `a channel turned off in Home rows leaves Home`() {
        rule.waitAdvancingClock { shown(film) }
        rule.onNodeWithContentDescription("Launcher settings").performClick()
        rule.onNode(hasText("Home rows")).performClick()
        rule.waitForText("Free films")
        rule.onNode(hasText("Free films")).performClick()
        rule.waitAdvancingClock { rule.activity.container.channelRows.value.isNullOrEmpty() }
    }

    @Test
    fun `with the channel rows off, nothing is read and the saved rows go`() {
        val container = rule.activity.container
        rule.waitAdvancingClock { shown(film) }
        runBlocking { container.settings.setChannelsShown(false) }
        rule.waitAdvancingClock { !shown(film) }
        val reads = FakeChannels.reads
        container.channels.refresh()
        runBlocking { container.channels.read() }
        assertEquals(reads, FakeChannels.reads)
        assertTrue(runBlocking { container.db.channelItems().all() }.isEmpty())
    }

    @Test
    fun `the top bar shows the network status`() {
        rule.waitAdvancingClock { shown("No network") || shown("Wi-Fi") || shown("Ethernet") || shown("Connected") }
    }
}
