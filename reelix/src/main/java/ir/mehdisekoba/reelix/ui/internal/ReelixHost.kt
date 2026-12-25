package ir.mehdisekoba.reelix.ui.internal

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import ir.mehdisekoba.reelix.core.model.HostPosition
import ir.mehdisekoba.reelix.core.model.HostSpec
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.state.ReelixCallback
import ir.mehdisekoba.reelix.ui.state.ReelixVideoState
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Registers one on-screen video with the engine for as long as it is composed. */
@Composable
internal fun rememberReelixHost(
  reelix: Reelix,
  videoKey: Any,
  spec: HostSpec,
  callback: ReelixCallback?,
): ReelixVideoState {
  val state = remember { ReelixVideoState(reelix, videoKey, reelix.nextHostId()) }
  DisposableEffect(state) {
    reelix.attach(state.hostId, state.key, state)
    onDispose {
      reelix.detach(state.hostId)
      state.reset()
    }
  }
  SideEffect {
    state.callback = callback
    reelix.update(state.hostId, spec)
  }
  return state
}

/** Reports where the video is on screen, so the engine can pick the one to play. */
internal fun Modifier.reelixHost(reelix: Reelix, state: ReelixVideoState): Modifier =
  clipToBounds()
    .background(Color.Black)
    .onGloballyPositioned { reelix.onPosition(state.hostId, it.toHostPosition()) }

private fun LayoutCoordinates.toHostPosition(): HostPosition {
  val area = size.width.toFloat() * size.height
  if (!isAttached || area <= 0f) return HostPosition(0f, Float.MAX_VALUE, 0f, 0f)
  val visible = boundsInWindow()
  val fraction = (visible.width * visible.height / area).coerceIn(0f, 1f)
  val origin = positionInWindow()
  val window = findRootCoordinates().size
  val distance = hypot(
    origin.x + size.width / 2f - window.width / 2f,
    origin.y + size.height / 2f - window.height / 2f,
  )
  // Rounded, so that sub-pixel noise does not trigger a refresh.
  return HostPosition(
    visibleFraction = (fraction * 100).roundToInt() / 100f,
    distanceToCenter = distance.roundToInt().toFloat(),
    top = origin.y.roundToInt().toFloat(),
    left = origin.x.roundToInt().toFloat(),
  )
}
