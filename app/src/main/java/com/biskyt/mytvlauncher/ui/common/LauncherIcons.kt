package com.biskyt.mytvlauncher.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The handful of icons the launcher needs, drawn as vectors (as MyPlexPlayer's AppIcons: no icon library). */
object LauncherIcons {
    private fun icon(name: String, block: PathBuilder.() -> Unit) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.White), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, pathBuilder = block)
    }.build()

    /** Settings: MyPlexPlayer's gear (the launcher's own settings in the top bar, and an app's notification settings). */
    val Settings = icon("settings") {
        val teeth = 8
        val step = 2 * PI / teeth
        fun point(angle: Double, r: Float) = (12 + r * cos(angle)).toFloat() to (12 + r * sin(angle)).toFloat()
        for (i in 0 until teeth) {
            val a = i * step
            // Root, up the tooth's side, across its top, down the other side.
            val corners = listOf(a - step * 0.32 to 7.2f, a - step * 0.18 to 9.6f, a + step * 0.18 to 9.6f, a + step * 0.32 to 7.2f)
            corners.forEachIndexed { k, (angle, r) ->
                val (x, y) = point(angle, r)
                if (i == 0 && k == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        close()
        moveTo(15f, 12f)
        arcTo(3f, 3f, 0f, true, true, 9f, 12f)
        arcTo(3f, 3f, 0f, true, true, 15f, 12f)
    }

    /** Android settings: two sliders. */
    val Tune = icon("tune") {
        moveTo(4f, 7f)
        horizontalLineTo(13f)
        moveTo(19f, 7f)
        horizontalLineTo(20f)
        moveTo(18f, 7f)
        arcTo(2f, 2f, 0f, true, true, 14f, 7f)
        arcTo(2f, 2f, 0f, true, true, 18f, 7f)
        moveTo(4f, 17f)
        horizontalLineTo(5f)
        moveTo(11f, 17f)
        horizontalLineTo(20f)
        moveTo(10f, 17f)
        arcTo(2f, 2f, 0f, true, true, 6f, 17f)
        arcTo(2f, 2f, 0f, true, true, 10f, 17f)
    }

    /** Notifications: a bell. */
    val Bell = icon("bell") {
        moveTo(6f, 16f)
        verticalLineTo(11f)
        arcTo(6f, 6f, 0f, false, true, 18f, 11f)
        verticalLineTo(16f)
        lineTo(19.5f, 17.5f)
        horizontalLineTo(4.5f)
        close()
        moveTo(10f, 20f)
        horizontalLineTo(14f)
    }

    /** Search: a magnifying glass. */
    val Search = icon("search") {
        moveTo(10.5f, 4f)
        arcTo(6.5f, 6.5f, 0f, true, true, 10.5f, 17f)
        arcTo(6.5f, 6.5f, 0f, true, true, 10.5f, 4f)
        close()
        moveTo(15.2f, 15.2f)
        lineTo(20f, 20f)
    }

    /** The TV guide: a screen with a grid of programmes. */
    val Guide = icon("guide") {
        moveTo(5f, 5f)
        horizontalLineTo(19f)
        arcTo(2f, 2f, 0f, false, true, 21f, 7f)
        verticalLineTo(17f)
        arcTo(2f, 2f, 0f, false, true, 19f, 19f)
        horizontalLineTo(5f)
        arcTo(2f, 2f, 0f, false, true, 3f, 17f)
        verticalLineTo(7f)
        arcTo(2f, 2f, 0f, false, true, 5f, 5f)
        close()
        moveTo(3f, 10f)
        horizontalLineTo(21f)
        moveTo(3f, 14.5f)
        horizontalLineTo(21f)
        moveTo(9f, 10f)
        verticalLineTo(19f)
        moveTo(15f, 14.5f)
        verticalLineTo(19f)
    }

    /** All apps: four rounded squares. */
    val Grid = icon("grid") {
        listOf(3f to 3f, 14f to 3f, 3f to 14f, 14f to 14f).forEach { (x, y) ->
            moveTo(x + 1.5f, y)
            horizontalLineTo(x + 5.5f)
            arcTo(1.5f, 1.5f, 0f, false, true, x + 7f, y + 1.5f)
            verticalLineTo(y + 5.5f)
            arcTo(1.5f, 1.5f, 0f, false, true, x + 5.5f, y + 7f)
            horizontalLineTo(x + 1.5f)
            arcTo(1.5f, 1.5f, 0f, false, true, x, y + 5.5f)
            verticalLineTo(y + 1.5f)
            arcTo(1.5f, 1.5f, 0f, false, true, x + 1.5f, y)
            close()
        }
    }

    /** Wi-Fi: three arcs and a dot. */
    val Wifi = icon("wifi") {
        moveTo(2f, 8.5f)
        arcTo(15f, 15f, 0f, false, true, 22f, 8.5f)
        moveTo(5f, 12f)
        arcTo(10f, 10f, 0f, false, true, 19f, 12f)
        moveTo(8.5f, 15.5f)
        arcTo(5f, 5f, 0f, false, true, 15.5f, 15.5f)
        moveTo(12f, 19f)
        lineTo(12f, 19.01f)
    }

    /** Ethernet: a plug with its pins. */
    val Ethernet = icon("ethernet") {
        moveTo(5f, 9f)
        horizontalLineTo(19f)
        verticalLineTo(17f)
        horizontalLineTo(15f)
        verticalLineTo(20f)
        horizontalLineTo(9f)
        verticalLineTo(17f)
        horizontalLineTo(5f)
        close()
        moveTo(9f, 9f)
        verticalLineTo(12f)
        moveTo(12f, 9f)
        verticalLineTo(12f)
        moveTo(15f, 9f)
        verticalLineTo(12f)
    }

    /** No network: Wi-Fi crossed out. */
    val NoNetwork = icon("no-network") {
        moveTo(2f, 8.5f)
        arcTo(15f, 15f, 0f, false, true, 22f, 8.5f)
        moveTo(8.5f, 15.5f)
        arcTo(5f, 5f, 0f, false, true, 15.5f, 15.5f)
        moveTo(3f, 3f)
        lineTo(21f, 21f)
    }

    /** A cup of coffee (Ko-fi's "buy me a coffee"), as MyPlexPlayer's. */
    val Cup = icon("cup") {
        moveTo(4f, 9f)
        horizontalLineTo(16f)
        verticalLineTo(14f)
        curveTo(16f, 17.3f, 13.3f, 20f, 10f, 20f)
        curveTo(6.7f, 20f, 4f, 17.3f, 4f, 14f)
        close()
        moveTo(16f, 10.5f)
        horizontalLineTo(17.5f)
        curveTo(19f, 10.5f, 20.2f, 11.7f, 20.2f, 13.2f)
        curveTo(20.2f, 14.7f, 19f, 15.9f, 17.5f, 15.9f)
        horizontalLineTo(16f)
        moveTo(8f, 3.5f)
        verticalLineTo(5.5f)
        moveTo(12f, 3.5f)
        verticalLineTo(5.5f)
    }

    /** VPN: MyPlexPlayer's shield. */
    val Shield = icon("shield") {
        moveTo(12f, 3f)
        lineTo(19f, 6f)
        verticalLineTo(11f)
        curveTo(19f, 15.5f, 16f, 19f, 12f, 21f)
        curveTo(8f, 19f, 5f, 15.5f, 5f, 11f)
        verticalLineTo(6f)
        close()
    }

    /** On Home, in All apps (the owner, 2026-11-15): a heart, filled (tinted where it is drawn). */
    val Heart = ImageVector.Builder("heart", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(12f, 20.5f)
            lineTo(4.6f, 13.2f)
            curveTo(2.5f, 11.1f, 2.6f, 7.7f, 4.8f, 5.8f)
            curveTo(6.9f, 4f, 9.9f, 4.3f, 12f, 6.6f)
            curveTo(14.1f, 4.3f, 17.1f, 4f, 19.2f, 5.8f)
            curveTo(21.4f, 7.7f, 21.5f, 11.1f, 19.4f, 13.2f)
            close()
        }
    }.build()
}
