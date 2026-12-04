package io.github.aiyzkn.lyra.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class ArtworkLoaderTest {
    @Test
    fun sizeFollowsDensity() {
        assertEquals(48, artworkSizePx(48, 1f))
        assertEquals(192, artworkSizePx(48, 4f))
        assertEquals(63, artworkSizePx(36, 1.75f))
    }

    @Test
    fun sizeIsAtLeastOnePixel() {
        assertEquals(1, artworkSizePx(0, 3f))
    }
}
