package ir.mehdisekoba.sample.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.ReelixVideo
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.ui.components.ClipPoster
import ir.mehdisekoba.sample.ui.components.PlayerIconButton

/**
 * Opens a full-screen vertical pager at the selected clip. Sound control is available here,
 * while the discovery grid remains clean and focused on previews.
 */
@Composable
fun ExploreVideoScreen(
    reelix: Reelix,
    clips: List<ReelixClip>,
    startIndex: Int,
    onBack: () -> Unit
) {
    val pager = rememberPagerState(initialPage = startIndex) { clips.size }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        VerticalPager(
            state = pager,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 0
        ) { page ->
            val clip = clips[page]

            ReelixVideo(
                reelix = reelix,
                videoKey = "explore_viewer_${clip.id}",
                mediaItem = clip.mediaItem,
                modifier = Modifier.fillMaxSize(),
                autoPlay = true,
                loop = true,
                visibilityThreshold = 0.65f,
                layer = 1,
                contentScale = ContentScale.Crop,

                poster = {
                    ClipPoster(
                        clip = clip,
                        modifier = Modifier.fillMaxSize(),

                    )
                },
                overlay = { state ->
                    Box(Modifier.fillMaxSize()) {
                        if (state.isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(28.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = clip.title,
                                color = Color.White,
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                            )
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            PlayerIconButton(
                                icon = if (state.isMuted) {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                description = if (state.isMuted) "Unmute" else "Mute",
                                onClick = state::toggleMute
                            )
                        }
                    }
                }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            PlayerIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                description = "Back",
                onClick = onBack
            )
        }
    }
}
