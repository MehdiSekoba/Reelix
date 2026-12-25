package ir.mehdisekoba.sample.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.ReelixVideo
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.ui.components.ClipPoster

@Composable
fun ExploreTile(
    reelix: Reelix,
    clip: ReelixClip,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier.background(Color.Black).clickable(onClick = onClick),
    ) {
        // The parent grid determines the cell bounds; video content fills those bounds.
        ReelixVideo(
            reelix = reelix,
            videoKey = "explore_${clip.id}",
            mediaItem = clip.mediaItem,
            modifier = Modifier.fillMaxSize(),
            autoPlay = true,
            loop = true,
            visibilityThreshold = 0.65f,
            contentScale = ContentScale.Crop,
            poster = {
                ClipPoster(clip = clip, modifier = Modifier.fillMaxSize())
            },
            overlay = {},
        )
        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Open video",
            tint = Color.White,
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(18.dp),
        )
    }
}
