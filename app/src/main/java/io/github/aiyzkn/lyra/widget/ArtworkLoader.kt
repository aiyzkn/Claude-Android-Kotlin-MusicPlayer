package io.github.aiyzkn.lyra.widget

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * 曲に埋め込まれたジャケット画像を、ウィジェットに出す大きさに縮めて読む。外部からは取得しない。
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
        val bitmap = withContext(Dispatchers.IO) { runCatching { read(context, songId, sizePx) }.getOrNull() }
        last = key to bitmap
        return bitmap
    }

    private fun read(context: Context, songId: Long, sizePx: Int): Bitmap? {
        val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, songId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // 埋め込みの画像から、縮めたものを返す（無ければ例外 → null）
            return context.contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null)
        }
        // Android 8〜9: 埋め込みの画像のバイト列を、縮めて読む
        val retriever = MediaMetadataRetriever()
        val bytes = try {
            retriever.setDataSource(context, uri)
            retriever.embeddedPicture
        } finally {
            retriever.release()
        } ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, sizePx)
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }
}

/** ウィジェットの画像の大きさ（dp）を、端末の密度で px にする。 */
fun artworkSizePx(sizeDp: Int, density: Float): Int = (sizeDp * density).roundToInt().coerceAtLeast(1)

/**
 * 縮めて読むときの間引きの率（2 のべき乗）。縮めた後の短い辺が [targetPx] を下回らない、いちばん大きい率。
 * 大きさが分からない（0 以下）ときは 1。
 */
fun sampleSizeFor(width: Int, height: Int, targetPx: Int): Int {
    if (width <= 0 || height <= 0 || targetPx <= 0) return 1
    var sample = 1
    while (minOf(width, height) / (sample * 2) >= targetPx) sample *= 2
    return sample
}
