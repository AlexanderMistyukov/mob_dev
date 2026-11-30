package org.example.project.screen

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass
import kotlin.math.abs
import kotlin.math.roundToLong

/** True, если ширина окна достигает «среднего» брейкпоинта (600 dp). */
@Composable
fun isExpandedWidth(): Boolean =
    currentWindowAdaptiveInfo().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

// String.format есть только на JVM, а ресурсы Compose Multiplatform подставляют
// лишь аргументы вида %1$s и %1$d, поэтому дробное число форматируется заранее.
fun formatDecimal(value: Double, digits: Int = 2): String {
    var factor = 1L
    repeat(digits) { factor *= 10 }
    val scaled = (abs(value) * factor).roundToLong()
    val sign = if (value < 0 && scaled != 0L) "-" else ""
    val intPart = scaled / factor
    if (digits == 0) return "$sign$intPart"
    val fraction = (scaled % factor).toString().padStart(digits, '0')
    return "$sign$intPart.$fraction"
}
