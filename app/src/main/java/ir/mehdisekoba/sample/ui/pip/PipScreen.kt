package ir.mehdisekoba.sample.ui.pip


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.ext.pip.ReelixPip
import ir.mehdisekoba.reelix.ext.pip.ReelixPipSource
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.ReelixVideo
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.data.ReelixClips
import ir.mehdisekoba.sample.ui.components.ClipControls
import ir.mehdisekoba.sample.ui.components.ClipPoster
import ir.mehdisekoba.sample.ui.components.PlayerIconButton

@Composable
fun PipScreen(
    reelix: Reelix,
    pip: ReelixPip,
    onFullscreen: (ReelixClip) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Play a clip, then tap Enter PiP. On Android 12+, auto-enter is also enabled when leaving the app.",
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val clip = ReelixClips.all[5]

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        ) {
            ReelixVideo(
                reelix = reelix,
                videoKey = clip.id,
                mediaItem = clip.mediaItem,
                modifier = Modifier.fillMaxSize(),
                visibilityThreshold = 0.1f,
                poster = {
                    ClipPoster(
                        clip = clip,
                        modifier = Modifier.fillMaxSize()
                    )
                },
                overlay = { state ->
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        ReelixPipSource(
                            pip = pip,
                            state = state,
                            mediaItem = clip.mediaItem
                        )

                        ClipControls(state)

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            PlayerIconButton(
                                icon = Icons.Default.PictureInPictureAlt,
                                description = "Enter Picture in Picture",
                                enabled = pip.isSupported && pip.current != null,
                                onClick = {
                                    pip.enter()
                                }
                            )
                        }
                    }
                }
            )
        }

        Text(
            text = "Supported: ${pip.isSupported}",
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Text(
            text = "The PiP host takes over the same videoKey/player rather than starting a second playback instance.",
            modifier = Modifier.padding(16.dp)
        )
    }
}