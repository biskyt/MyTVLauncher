package com.biskyt.mytvlauncher.ui

import android.app.SearchManager
import android.content.Intent
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.biskyt.mytvlauncher.MainActivity
import com.biskyt.mytvlauncher.container
import com.biskyt.mytvlauncher.data.SearchApp
import com.biskyt.mytvlauncher.testutil.createUiComposeRule
import com.biskyt.mytvlauncher.testutil.idleFrames
import com.biskyt.mytvlauncher.testutil.waitAdvancingClock
import com.biskyt.mytvlauncher.testutil.waitForText
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/** 1.4.0 (the owner, 2026-12-12): Settings › Search, and the search icon in the top bar. */
@RunWith(AndroidJUnit4::class)
class SearchUiTest {
    @get:Rule val rule = createUiComposeRule<MainActivity>()

    /** The activities the launcher started since the last call, newest last. */
    private fun started(): List<Intent> = generateSequence { shadowOf(rule.activity).nextStartedActivity }.toList()

    /**
     * Waits for the Search row to show [value]. Only that row: the TV guide row above it also shows "◀ System ▶" (its
     * default), and a wait for the text alone passed before the Search row changed, so the next press was lost.
     */
    private fun waitForSearch(value: String) = rule.waitAdvancingClock {
        rule.onAllNodes(hasText("Search") and hasText("◀ $value ▶")).fetchSemanticsNodes().isNotEmpty()
    }

    private fun searchIcons() = rule.onAllNodes(hasContentDescription("Search")).fetchSemanticsNodes().size

    @Test
    fun `search is off by default, and Settings offers every search, whatever the TV has`() {
        rule.waitAdvancingClock { rule.onAllNodes(hasContentDescription("Launcher settings")).fetchSemanticsNodes().isNotEmpty() }
        // The saved settings are read (the accent with them), so no icon is the setting's own default.
        rule.waitAdvancingClock { rule.activity.container.accent.value != null }
        rule.idleFrames()
        assertEquals(0, searchIcons())
        rule.onNodeWithContentDescription("Launcher settings").performClick()
        waitForSearch("Off")
        // A new row, not in place of one: the rows next to it stay (a 1.4.0 draft lost five of them).
        rule.waitForText("TV guide")
        rule.waitForText("Background brightness")
        // Nothing on this test TV answers any of them: each is offered all the same.
        listOf("MyTVPlayer", "MyPlexPlayer", "System", "Off").forEach {
            rule.onNode(hasText("Search")).performClick()
            waitForSearch(it)
        }
    }

    @Test
    fun `with MyTVPlayer chosen, the search icon opens MyTVPlayer's search`() {
        runBlocking { rule.activity.container.settings.setSearchApp(SearchApp.MY_TV_PLAYER) }
        rule.waitAdvancingClock { searchIcons() == 1 }
        started()
        rule.onNodeWithContentDescription("Search").performClick()
        val search = started().single()
        assertEquals("com.biskyt.mytvplayer.action.SEARCH", search.action)
        assertEquals("com.biskyt.mytvplayer", search.`package`)
    }

    @Test
    fun `with System chosen, the search icon opens the TV's own search`() {
        runBlocking { rule.activity.container.settings.setSearchApp(SearchApp.SYSTEM) }
        rule.waitAdvancingClock { searchIcons() == 1 }
        started()
        rule.onNodeWithContentDescription("Search").performClick()
        assertEquals(SearchManager.INTENT_ACTION_GLOBAL_SEARCH, started().single().action)
    }
}
