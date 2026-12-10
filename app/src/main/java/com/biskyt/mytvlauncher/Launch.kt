package com.biskyt.mytvlauncher

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.biskyt.mytvlauncher.core.watchnext.WatchNext
import com.biskyt.mytvlauncher.core.watchnext.WatchNextItem
import com.biskyt.mytvlauncher.data.LauncherNotificationListener
import java.net.URISyntaxException

/**
 * Starts the first of [intents] that the TV can open, as a new task; false if it can open none. A TV that refuses one
 * (a SecurityException) counts as not able to open it, so the launcher never crashes on a TV's own screens.
 */
fun Context.tryStart(vararg intents: Intent): Boolean = intents.any { intent ->
    try {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

/** Opens [packageName]'s TV entry, else its phone entry. False if it has neither, or it will not open. */
fun Context.openApp(packageName: String): Boolean {
    val intent = packageManager.getLeanbackLaunchIntentForPackage(packageName)
        ?: packageManager.getLaunchIntentForPackage(packageName)
        ?: return false
    return tryStart(intent)
}

/**
 * Opens a Watch Next item: the app's own intent for it, else the app. The intent comes from another app, so it opens
 * only that app (an intent for any other app, or for the launcher itself, is not started), with no grant of this
 * launcher's access to files or content.
 */
fun Context.openWatchNext(item: WatchNextItem): Boolean {
    val intent = item.intentUri?.let {
        try {
            Intent.parseUri(it, Intent.URI_INTENT_SCHEME)
        } catch (_: URISyntaxException) {
            null
        }
    }?.takeIf { it.component == null || it.component?.packageName == item.packageName }?.apply {
        selector = null
        `package` = item.packageName
        flags = flags and GRANT_FLAGS.inv()
    }
    return (intent != null && tryStart(intent)) || openApp(item.packageName)
}

/**
 * Opens the app's own options for its Continue watching or channel row [item], where the app has them (MyTVPlayer
 * and MyPlexPlayer, the owner, 2026-12-10): `<package>.action.ITEM_OPTIONS`, with the app's own id for the item
 * (`key`) and the item's intent (`intent_uri`). The app shows the same menu as on its own Home and runs the choice
 * itself, then returns here.
 * False when the app has no such screen or the item has no id of the app's: the launcher's own options then show.
 * The app's screen has a task of its own (`taskAffinity=""`), so that closing it comes back to Home, not to the app's
 * last screen.
 */
fun Context.openAppItemOptions(item: WatchNextItem): Boolean {
    val id = WatchNext.appId(item.key) ?: return false
    val intent = Intent("${item.packageName}$ITEM_OPTIONS")
        .setPackage(item.packageName)
        .putExtra(EXTRA_KEY, id)
        .putExtra(EXTRA_INTENT_URI, item.intentUri)
    // Resolved first: Robolectric records a start with no activity as done, so the fallback test needs the check.
    return packageManager.resolveActivity(intent, 0) != null && tryStart(intent)
}

/** The end of the action that opens an app's options for one of its items (see [openAppItemOptions]). */
const val ITEM_OPTIONS = ".action.ITEM_OPTIONS"
private const val EXTRA_KEY = "key"
private const val EXTRA_INTENT_URI = "intent_uri"

private const val GRANT_FLAGS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_GRANT_PREFIX_URI_PERMISSION

/** Opens Android's page for [packageName] (App info); false if the TV has no screen for it. */
fun Context.openAppInfo(packageName: String): Boolean =
    tryStart(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))

/**
 * Opens Android's notification settings for [packageName] (the owner, 2026-12-10, as on a phone): the page of its
 * category [channel] where it has one, else the app's notification page, else App info. False if the TV has none.
 * Android 7 takes the app with the older extras.
 */
fun Context.openNotificationSettings(packageName: String, channel: String?): Boolean {
    val app = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
        // Settings closes at once with a wrong uid: without one (the app has gone), App info is tried instead.
        val uid = runCatching { packageManager.getApplicationInfo(packageName, 0).uid }.getOrNull() ?: return openAppInfo(packageName)
        app.putExtra("app_package", packageName).putExtra("app_uid", uid)
    }
    val category = channel?.let {
        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, it)
    }
    return (category != null && tryStart(category)) || tryStart(app) || openAppInfo(packageName)
}

/** The TV guide that Settings › TV guide chose, or a message when nothing opened (the guide button, the Guide key). */
fun Context.openGuide() {
    val app = container.guideApp.value
    openOrSay(getString(R.string.guide_missing)) { app.open(this) }
}

/** The app's page in the Play Store, or on Google Play's website where the TV has no Play Store. */
fun Context.openInPlayStore(packageName: String): Boolean {
    val market = Uri.parse("market://details?id=$packageName")
    return tryStart(
        Intent(Intent.ACTION_VIEW, market).setPackage(PLAY_STORE),
        Intent(Intent.ACTION_VIEW, market),
        Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName"))
    )
}

private const val PLAY_STORE = "com.android.vending"

/**
 * Opens Android's page for the launcher's notification access (Android 11 and later), else its list of notification
 * access; false if the TV has neither.
 */
fun Context.openNotificationAccess(): Boolean {
    val all = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return tryStart(all)
    val listener = ComponentName(this, LauncherNotificationListener::class.java).flattenToString()
    val detail = Intent(
        Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS
    ).putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, listener)
    return tryStart(detail, all)
}

/** Opens Android's usage access settings (for recent apps); false if the TV has no screen for it. */
fun Context.openUsageAccess(): Boolean = tryStart(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))

/** Opens Android's own settings; false if the TV has no screen for it. */
fun Context.openAndroidSettings(): Boolean = tryStart(Intent(Settings.ACTION_SETTINGS))

/** Opens Android's choice of home app, else its default apps; false if the TV has neither. */
fun Context.openHomeAppChoice(): Boolean =
    tryStart(Intent(Settings.ACTION_HOME_SETTINGS), Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))

/** Runs [open]; if it fails, says [failed] in a toast, for [duration] (Toast.LENGTH_LONG or LENGTH_SHORT). */
fun Context.openOrSay(failed: String, duration: Int = Toast.LENGTH_LONG, open: Context.() -> Boolean) {
    if (!open()) Toast.makeText(this, failed, duration).show()
}
