package io.github.aiyzkn.lyra.data.artwork

import android.content.Context
import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.key.Keyer
import coil3.request.Options
import coil3.size.pxOrElse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Coil から [ArtworkTarget] を読む（読み込みの本体は [ArtworkReader]。ウィジェットと共通）。
 * 画像が無いときは失敗にして、画面は代わりの絵（error / fallback）を出す。
 */
class ArtworkFetcher(
    private val context: Context,
    private val target: ArtworkTarget,
    private val options: Options,
) : Fetcher {
    override suspend fun fetch(): FetchResult {
        val sizePx = requestSizePx(options.size.width.pxOrElse { 0 }, options.size.height.pxOrElse { 0 })
        val bitmap = withContext(Dispatchers.IO) { ArtworkReader.read(context, target, sizePx) }
            ?: throw NoArtworkException(target)
        return ImageFetchResult(image = bitmap.asImage(), isSampled = true, dataSource = DataSource.DISK)
    }

    class Factory(context: Context) : Fetcher.Factory<ArtworkTarget> {
        private val appContext = context.applicationContext

        override fun create(data: ArtworkTarget, options: Options, imageLoader: ImageLoader): Fetcher =
            ArtworkFetcher(appContext, data, options)
    }
}

/** メモリの置き場のキー（大きさは Coil が別に足す）。 */
class ArtworkKeyer : Keyer<ArtworkTarget> {
    override fun key(data: ArtworkTarget, options: Options): String = data.key
}

class NoArtworkException(target: ArtworkTarget) : RuntimeException("ジャケット画像が無い: ${target.key}")

/** 読む大きさ（px）。縦横の大きいほう。どちらも分からない（制約なし）ときは [DEFAULT_ARTWORK_PX]。 */
fun requestSizePx(widthPx: Int, heightPx: Int): Int =
    maxOf(widthPx, heightPx).takeIf { it > 0 } ?: DEFAULT_ARTWORK_PX

const val DEFAULT_ARTWORK_PX = 512
