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

    @Test
    fun sampleKeepsShortSideAboveTarget() {
        assertEquals(1, sampleSizeFor(300, 300, 192))
        assertEquals(2, sampleSizeFor(400, 400, 192))
        assertEquals(4, sampleSizeFor(1000, 800, 192))
        // 縦長でも、短い辺で決める
        assertEquals(2, sampleSizeFor(400, 1600, 192))
    }

    @Test
    fun unknownSizeMeansNoSampling() {
        assertEquals(1, sampleSizeFor(0, 500, 192))
        assertEquals(1, sampleSizeFor(500, -1, 192))
        assertEquals(1, sampleSizeFor(500, 500, 0))
    }
}
