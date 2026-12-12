package com.biskyt.mytvlauncher.data

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import com.biskyt.mytvlauncher.openApp
import com.biskyt.mytvlauncher.tryStart

/**
 * What the top bar's search icon opens (Settings › Search, the owner, 2026-12-12): nothing (no icon), MyTVPlayer's or
 * MyPlexPlayer's search, or the TV's own search. Every choice is offered on every TV: the user knows what their TV
 * has. Saved by [key], so never change one.
 */
enum class SearchApp(val key: String, private val packageName: String?, val appName: String?) {
    OFF("off", null, null),
    MY_TV_PLAYER("mytvplayer", "com.biskyt.mytvplayer", "MyTVPlayer"),
    MY_PLEX_PLAYER("myplexplayer", "com.biskyt.myplexplayer", "MyPlexPlayer"),
    SYSTEM("system", null, null);

    /**
     * Opens the search, or does nothing when nothing answers (the owner, 2026-12-12). The sister apps open their
     * search with "<package>.action.SEARCH" (MyTVPlayer 1.60.0). A version without it opens at its start, as for the
     * TV guide. The TV's own search is Android's global search (Google's on Android TV and Google TV), else the
     * assistant.
     */
    fun open(context: Context) {
        when {
            this == OFF -> Unit
            packageName != null ->
                context.tryStart(Intent("$packageName.action.SEARCH").setPackage(packageName)) || context.openApp(packageName)
            else -> context.tryStart(Intent(SearchManager.INTENT_ACTION_GLOBAL_SEARCH), Intent(Intent.ACTION_ASSIST))
        }
    }

    companion object {
        fun fromKey(key: String?): SearchApp = entries.firstOrNull { it.key == key } ?: OFF
    }
}
