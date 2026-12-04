package io.github.aiyzkn.lyra

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import dagger.hilt.android.HiltAndroidApp
import io.github.aiyzkn.lyra.data.artwork.ArtworkFetcher
import io.github.aiyzkn.lyra.data.artwork.ArtworkKeyer

@HiltAndroidApp
class LyraApplication : Application(), SingletonImageLoader.Factory {
    /** 画面のジャケット画像（Coil）。端末の中の画像だけを読む（[ArtworkFetcher]）。 */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(ArtworkKeyer())
                add(ArtworkFetcher.Factory(this@LyraApplication))
            }
            .crossfade(true)
            .build()
}
