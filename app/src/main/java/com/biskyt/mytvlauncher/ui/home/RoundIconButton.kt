package com.biskyt.mytvlauncher.ui.home

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import com.biskyt.mytvlauncher.ui.common.TvCard
import com.biskyt.mytvlauncher.ui.common.cardColor

/**
 * A round button with an icon, filled with the accent colour while it has focus (the top bar's buttons, and a
 * notification's settings). [label] names it for screen readers and tests. [extra] goes after the icon (the bell's
 * count). Launcher-only, so it is not in Components.kt, which stays as MyPlexPlayer has it.
 */
@Composable
internal fun RoundIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    color: Color,
    tint: Color,
    pad: Dp,
    iconSize: Dp = 24.dp,
    extra: @Composable RowScope.() -> Unit = {}
) {
    TvCard(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
        shape = RoundedCornerShape(50),
        color = color,
        fill = true
    ) {
        Row(Modifier.padding(pad), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = cardColor(tint), modifier = Modifier.size(iconSize))
            extra()
        }
    }
}
