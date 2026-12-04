package io.github.aiyzkn.lyra.widget

import androidx.compose.ui.graphics.Color
import io.github.aiyzkn.lyra.data.AccentColor
import io.github.aiyzkn.lyra.ui.theme.HoloBlueLight
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetColorsTest {
    @Test
    fun defaultAccentKeepsHoloBlue() {
        val colors = widgetColorsOf(AccentColor.DEFAULT)
        assertEquals(HoloBlueLight, colors.line)
        assertEquals(HoloBlueLight, colors.heading)
        assertEquals(HoloBlueLight, colors.playButton)
    }

    @Test
    fun everyAccentUsesItsLightColor() {
        AccentColor.entries.forEach { accent ->
            val expected = Color(accent.light)
            assertEquals(WidgetColors(expected, expected, expected), widgetColorsOf(accent))
        }
    }
}
