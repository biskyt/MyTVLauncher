package com.biskyt.mytvlauncher.testutil

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.biskyt.mytvlauncher.ITEM_OPTIONS
import org.robolectric.Shadows.shadowOf

/** Gives [packageName] an options screen for its Home items, as MyTVPlayer has (1.3.0). Returns its action. */
fun Context.addItemOptions(packageName: String): String {
    val action = packageName + ITEM_OPTIONS
    val options = ComponentName(packageName, "Options")
    shadowOf(packageManager).addActivityIfNotPresent(options)
    shadowOf(packageManager).addIntentFilterForActivity(options, IntentFilter(action).apply { addCategory(Intent.CATEGORY_DEFAULT) })
    return action
}
