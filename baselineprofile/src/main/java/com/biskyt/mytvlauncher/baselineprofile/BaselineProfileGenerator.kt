package com.biskyt.mytvlauncher.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Makes the baseline profile: the code that Home's start and its rows run, for Android to compile ahead of time. Run
 * it with `./gradlew :app:generateReleaseBaselineProfile` and a device or emulator on Android 13 or later (or a rooted
 * one on 9 or later). It writes app/src/release/generated/baselineProfiles/.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        rule.collect(PACKAGE, includeInStartupProfile = true) {
            keepTheTvsOwnHome()
            killProcess()
            homeJourney()
        }
    }
}
