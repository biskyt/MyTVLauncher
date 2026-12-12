package com.biskyt.mytvlauncher.baselineprofile

import android.content.Intent
import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

const val PACKAGE = "com.biskyt.mytvlauncher"

/** Home, started as the TV starts it: the launcher's own activity. */
private val HOME = Intent(Intent.ACTION_MAIN).setClassName(PACKAGE, "$PACKAGE.MainActivity")

private const val WAIT_MS = 30_000L
private const val TAG = "Journeys"

/**
 * Makes the TV's own launcher the home app. With two home apps and no choice made, Android asks which one to use
 * each time a home app must show, and the question blocks the tests. MyTVLauncher must not be the home app either:
 * Android starts the home app again at once when it is stopped, so no start-up would be cold.
 */
fun MacrobenchmarkScope.keepTheTvsOwnHome() {
    val home = InstrumentationRegistry.getInstrumentation().context.packageManager
        .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)
        .filter { it.activityInfo.packageName != PACKAGE }
        // Not Settings' stand-in (FallbackHome), which has the lowest priority.
        .maxByOrNull { it.priority }
        ?.activityInfo ?: error("The TV has no other home app: a cold start of MyTVLauncher cannot be measured.")
    device.executeShellCommand("cmd package set-home-activity ${home.packageName}/${home.name}")
    Log.i(TAG, "Home app for the run: ${home.packageName}/${home.name}")
}

/** A cold start of Home, until its first frame. */
fun MacrobenchmarkScope.startHome() = startActivityAndWait(HOME)

/** Home's journey after a start: until its rows show, then along them with the remote, as a user does. */
fun MacrobenchmarkScope.homeJourney() {
    startHome()
    // Its top bar, else the keys below would go to another screen and the profile would miss Home's code.
    check(device.wait(Until.hasObject(By.desc("Launcher settings")), WAIT_MS)) { "Home did not show in ${WAIT_MS / 1000} s." }
    repeat(ROWS) {
        repeat(CARDS) {
            device.pressDPadRight()
            device.waitForIdle()
        }
        repeat(CARDS) {
            device.pressDPadLeft()
            device.waitForIdle()
        }
        device.pressDPadDown()
        device.waitForIdle()
    }
}

private const val ROWS = 3
private const val CARDS = 4
