package io.github.aiyzkn.lyra.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import io.github.aiyzkn.lyra.R
import io.github.aiyzkn.lyra.data.artwork.ArtworkTarget

/**
 * ジャケット画像。地の色と再生のアイコン（代わりの絵）の上に、読めた画像を重ねる。
 * 対象が無い・読み込み中・画像が無いときは、代わりの絵のまま。読み込みは Coil（LyraApplication の ArtworkFetcher）。
 */
@Composable
fun Artwork(target: ArtworkTarget?, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.ic_play),
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.15f),
            modifier = Modifier.fillMaxSize(0.4f),
        )
        if (target != null) {
            AsyncImage(
                model = target,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}
