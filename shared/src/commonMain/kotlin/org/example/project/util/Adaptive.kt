package org.example.project.util

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass

/** Горизонтальные поля, пересчитываемые при изменении класса ширины окна. */
fun Modifier.adaptiveHorizontalPadding(): Modifier = composed {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val paddingDp = when {
        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) ->
            windowSizeClass.minWidthDp / 4

        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) ->
            windowSizeClass.minWidthDp / 8

        else -> 4
    }
    // Сохраняем цепочку модификаторов, сформированную экраном.
    this.padding(horizontal = paddingDp.dp)
}
