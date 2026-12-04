package io.github.aiyzkn.lyra.data.artwork

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ArtworkReaderTest {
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

    @Test
    fun songAndAlbumWithSameIdHaveDifferentKeys() {
        assertEquals("song:7", ArtworkTarget.Song(7).key)
        assertEquals("album:7", ArtworkTarget.Album(7).key)
        assertNotEquals(ArtworkTarget.Song(7).key, ArtworkTarget.Album(7).key)
    }

    @Test
    fun keyIncludesSize() {
        assertEquals("song:7@192", artworkKey(ArtworkTarget.Song(7), 192))
        assertNotEquals(artworkKey(ArtworkTarget.Album(7), 48), artworkKey(ArtworkTarget.Album(7), 192))
    }
}

class ArtworkFetcherTest {
    @Test
    fun requestSizeUsesLongerSide() {
        assertEquals(192, requestSizePx(192, 144))
        assertEquals(300, requestSizePx(0, 300))
    }

    @Test
    fun unknownSizeFallsBackToDefault() {
        assertEquals(DEFAULT_ARTWORK_PX, requestSizePx(0, 0))
        assertEquals(DEFAULT_ARTWORK_PX, requestSizePx(-1, -1))
    }
}
