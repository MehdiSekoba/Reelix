package ir.mehdisekoba.sample.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.ui.state.ReelixVideoState

/**
 * Icon version of the library's text-only `ReelixControls`: Retry, loading spinner, Play/Pause
 * and Mute/Unmute, laid out the same way.
 */
@Composable
fun BoxScope.ClipControls(state: ReelixVideoState) {
    val center = Modifier
        .align(Alignment.Center)
        .padding(8.dp)

    when {
        state.error != null -> Box(center) {
            PlayerIconButton(
                icon = Icons.Default.Refresh,
                description = "Retry",
                onClick = state::retry
            )
        }

        state.isBuffering -> CircularProgressIndicator(
            modifier = center,
            color = Color.White,
            strokeWidth = 2.dp
        )

        state.isPlaying -> Box(
            Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            PlayerIconButton(
                icon = Icons.Default.Pause,
                description = "Pause",
                onClick = state::pause
            )
        }

        else -> Box(center) {
            PlayerIconButton(
                icon = Icons.Default.PlayArrow,
                description = "Play",
                onClick = state::play
            )
        }
    }

    Box(
        Modifier
            .align(Alignment.BottomEnd)
            .padding(8.dp)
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
