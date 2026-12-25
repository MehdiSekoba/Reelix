package ir.mehdisekoba.reelix.ui.external

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ir.mehdisekoba.reelix.core.model.HostSpec
import ir.mehdisekoba.reelix.player.external.ExternalSlot
import ir.mehdisekoba.reelix.player.external.ReelixExternalPlayer
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.bucket.LocalReelixBucket
import ir.mehdisekoba.reelix.ui.internal.reelixHost
import ir.mehdisekoba.reelix.ui.internal.rememberReelixHost
import ir.mehdisekoba.reelix.ui.state.ReelixCallback
import ir.mehdisekoba.reelix.ui.state.ReelixVideoState

/**
 * Hosts an `ReelixExternalPlayer`. [content] must show the player's view (always, even when it is
 * not playing: Reelix only decides when it plays).
 */
@Composable
fun ReelixExternalVideo(
  reelix: Reelix,
  videoKey: Any,
  media: Any,
  player: ReelixExternalPlayer,
  modifier: Modifier = Modifier,
  autoPlay: Boolean = true,
  loop: Boolean = true,
  visibilityThreshold: Float = 0.65f,
  layer: Int = 0,
  playDelayMs: Long = 0L,
  bucketId: Int = LocalReelixBucket.current,
  callback: ReelixCallback? = null,
  content: @Composable BoxScope.(ReelixVideoState) -> Unit,
) {
  require(visibilityThreshold.isFinite() && visibilityThreshold in 0f..1f) {
    "visibilityThreshold must be between 0 and 1"
  }
  require(playDelayMs >= 0L) { "playDelayMs must be >= 0" }
  key(reelix, videoKey) {
    val slot = remember(player) { ExternalSlot(player) }
    val spec = HostSpec(media, autoPlay, loop, visibilityThreshold, layer, bucketId, playDelayMs, slot)
    val state = rememberReelixHost(reelix, videoKey, spec, callback)
    Box(modifier = modifier.reelixHost(reelix, state), contentAlignment = Alignment.Center) {
      content(state)
    }
  }
}
