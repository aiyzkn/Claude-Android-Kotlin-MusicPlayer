package io.github.aiyzkn.lyra.widget

import androidx.compose.ui.graphics.Color
import io.github.aiyzkn.lyra.data.AccentColor

/**
 * ウィジェットで、設定のアクセントの色を反映する場所の色。背景・文字・前 / 次のボタンは、
 * アクセントに関わらず Holo の暗い地のまま（2026-12-03 の決定）。
 */
data class WidgetColors(
    /** 区切りの線。 */
    val line: Color,
    /** 「最近再生」の見出し。 */
    val heading: Color,
    /** 再生 / 一時停止のボタンの色付け。 */
    val playButton: Color,
)

/** アクセントの色から、ウィジェットの色を決める。暗い地に載るので、明るいほうの色（[AccentColor.light]）を使う。 */
fun widgetColorsOf(accent: AccentColor): WidgetColors {
    val color = Color(accent.light)
    return WidgetColors(line = color, heading = color, playButton = color)
}
