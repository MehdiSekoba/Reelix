package ir.mehdisekoba.sample.ui.feed


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.core.model.VolumeInfo
import ir.mehdisekoba.reelix.ext.pip.ReelixPip
import ir.mehdisekoba.reelix.ext.pip.ReelixPipSource
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.state.ReelixVideoState
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.ui.components.PlayerIconButton

@Composable
fun ClipOverlay(
    reelix: Reelix,
    state: ReelixVideoState,
    pip: ReelixPip,
    clip: ReelixClip,
    onFullscreen: (ReelixClip) -> Unit
) {
    ReelixPipSource(
        pip = pip,
        state = state,
        mediaItem = clip.mediaItem,
        loop = true
    )

    // The slider state is the single source of truth for the volume shown on screen.
    val sliderState = rememberSliderState(value = 1f)

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.error != null -> {
                Box(Modifier.align(Alignment.Center)) {
                    PlayerIconButton(
                        icon = Icons.Default.Refresh,
                        description = "Retry",
                        onClick = state::retry
                    )
                }
            }

            state.isBuffering -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.82f)
                        )
                    )
                )
                .padding(
                    horizontal = 10.dp,
                    vertical = 8.dp
                )
        ) {
            Slider(
                state = sliderState,
                onValueChange = { newVolume ->
                    sliderState.value = newVolume

                    // Dragging to 0 mutes; dragging up from 0 unmutes.
                    reelix.setVolume(
                        clip.id,
                        VolumeInfo(
                            muted = newVolume <= 0f,
                            volume = newVolume
                        )
                    )
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PlayerIconButton(
                    icon = if (state.isMuted) {
                        Icons.AutoMirrored.Filled.VolumeOff
                    } else {
                        Icons.AutoMirrored.Filled.VolumeUp
                    },
                    description = if (state.isMuted) {
                        "Unmute"
                    } else {
                        "Mute"
                    },
                    onClick = {
                        // Unmuting from a zero volume restores full volume; keep the slider in sync.
                        if (sliderState.value <= 0f) sliderState.value = 1f
                        state.toggleMute()
                    }
                )

                PlayerIconButton(
                    icon = if (state.isPlaying) {
                        Icons.Default.Pause
                    } else {
                        Icons.Default.PlayArrow
                    },
                    description = if (state.isPlaying) {
                        "Pause"
                    } else {
                        "Play"
                    },
                    onClick = {
                        if (state.isPlaying) {
                            state.pause()
                        } else {
                            state.play()
                        }
                    }
                )

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                PlayerIconButton(
                    icon = Icons.Default.PictureInPictureAlt,
                    description = "Picture in Picture",
                    enabled = pip.isSupported && pip.current != null,
                    onClick = {
                        pip.enter()
                    }
                )

                PlayerIconButton(
                    icon = Icons.Default.Fullscreen,
                    description = "Fullscreen",
                    onClick = {
                        onFullscreen(clip)
                    }
                )
            }
        }
    }
}