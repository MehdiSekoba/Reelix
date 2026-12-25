package ir.mehdisekoba.sample.ui.components


import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import ir.mehdisekoba.sample.data.ReelixClip

@Composable
fun ClipPoster(
    clip: ReelixClip,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = clip.thumbnailUrl,
        contentDescription = "${clip.title} thumbnail",
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}