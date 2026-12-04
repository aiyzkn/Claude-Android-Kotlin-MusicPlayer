package io.github.aiyzkn.lyra.widget

import android.content.Context
import android.graphics.Bitmap
import io.github.aiyzkn.lyra.data.artwork.ArtworkReader
import io.github.aiyzkn.lyra.data.artwork.ArtworkTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * 再生中の曲のジャケット画像を、ウィジェットに出す大きさで読む（読み込みの本体は [ArtworkReader]）。
 * 画像が無い・権限が無い・読めないときは null（呼ぶ側はアプリのアイコンに戻す）。
 * 同じ曲・同じ大きさで読み直さないよう、最後の 1 枚だけ覚えておく。
 */
object ArtworkLoader {
    private data class Key(val songId: Long, val sizePx: Int)

    @Volatile
    private var last: Pair<Key, Bitmap?>? = null

    suspend fun load(context: Context, songId: Long?, sizePx: Int): Bitmap? {
        if (songId == null || sizePx <= 0) return null
        val key = Key(songId, sizePx)
        last?.let { (k, bitmap) -> if (k == key) return bitmap }
        val bitmap = withContext(Dispatchers.IO) { ArtworkReader.read(context, ArtworkTarget.Song(songId), sizePx) }
        last = key to bitmap
        return bitmap
    }
}

/** ウィジェットの画像の大きさ（dp）を、端末の密度で px にする。 */
fun artworkSizePx(sizeDp: Int, density: Float): Int = (sizeDp * density).roundToInt().coerceAtLeast(1)
