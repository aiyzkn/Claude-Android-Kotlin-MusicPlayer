package io.github.aiyzkn.lyra.data.artwork

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.os.Build
import android.provider.MediaStore
import android.util.Size

/** ジャケット画像を読む対象。曲は埋め込みの画像、アルバムは MediaStore のアルバムの代表の画像。 */
sealed interface ArtworkTarget {
    val id: Long

    /** 画像の置き場（メモリ・キャッシュ）のキー。曲とアルバムで ID が重なっても取り違えない。 */
    val key: String

    data class Song(override val id: Long) : ArtworkTarget {
        override val key: String get() = "song:$id"
    }

    data class Album(override val id: Long) : ArtworkTarget {
        override val key: String get() = "album:$id"
    }
}

/** 大きさまで含めたキー（同じ対象でも、大きさが違えば別の画像として覚える）。 */
fun artworkKey(target: ArtworkTarget, sizePx: Int): String = "${target.key}@$sizePx"

/**
 * 端末の中の音楽ファイルから、ジャケット画像を [sizePx] 四方に近い大きさに縮めて読む。外部からは取得しない。
 * 画像が無い・権限が無い・読めないときは null（呼ぶ側は代わりの絵に戻す）。
 * 呼ぶ側の責任で、主スレッドの外（Dispatchers.IO など）から呼ぶ。ウィジェット・画面で共通に使う。
 */
object ArtworkReader {
    fun read(context: Context, target: ArtworkTarget, sizePx: Int): Bitmap? {
        if (sizePx <= 0) return null
        return runCatching {
            when (target) {
                is ArtworkTarget.Song -> readSong(context, target.id, sizePx)
                is ArtworkTarget.Album -> readAlbum(context, target.id, sizePx)
            }
        }.getOrNull()
    }

    private fun readSong(context: Context, songId: Long, sizePx: Int): Bitmap? {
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

    private fun readAlbum(context: Context, albumId: Long, sizePx: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // MediaStore が持つアルバムの代表の画像（無ければ例外 → 下の曲の画像を試す）
            val uri = ContentUris.withAppendedId(MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI, albumId)
            runCatching { context.contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null) }
                .getOrNull()?.let { return it }
        }
        // アルバムの最初の曲の埋め込みの画像
        val songId = firstSongOfAlbum(context, albumId) ?: return null
        return readSong(context, songId, sizePx)
    }

    private fun firstSongOfAlbum(context: Context, albumId: Long): Long? =
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Audio.Media._ID),
            "${MediaStore.Audio.Media.ALBUM_ID} = ?",
            arrayOf(albumId.toString()),
            "${MediaStore.Audio.Media.TRACK} ASC",
        )?.use { c -> if (c.moveToFirst()) c.getLong(0) else null }
}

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
