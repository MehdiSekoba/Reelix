package ir.mehdisekoba.reelix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.ui.state.ReelixVideoState

/** Minimal controls without a Material dependency. Replace them through the `overlay` slot. */
@Composable
fun BoxScope.ReelixControls(state: ReelixVideoState) {
  val center = Modifier.align(Alignment.Center)
  when {
    state.error != null -> ControlButton("Retry", center, state::retry)
    state.isBuffering -> BasicText("Loading…", center, TextStyle(color = Color.White))
    state.isPlaying -> ControlButton("Pause", Modifier.align(Alignment.BottomStart), state::pause)
    else -> ControlButton("Play", center, state::play)
  }
  ControlButton(
    label = if (state.isMuted) "Unmute" else "Mute",
    modifier = Modifier.align(Alignment.BottomEnd),
    onClick = state::toggleMute,
  )
}

@Composable
private fun ControlButton(label: String, modifier: Modifier, onClick: () -> Unit) {
  Box(
    modifier = modifier
      .padding(8.dp)
      .clip(RoundedCornerShape(50))
      .background(Color.Black.copy(alpha = 0.6f))
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 12.dp),
  ) {
    BasicText(label, style = TextStyle(color = Color.White))
  }
}
