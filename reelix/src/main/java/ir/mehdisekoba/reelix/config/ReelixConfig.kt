package ir.mehdisekoba.reelix.config

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategies
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategy

class ReelixConfig(
  /** Players alive at once, including preloaded neighbours. Limited by device decoders. */
  val maxPlayers: Int = 3,
  /** Videos playing at the same time. */
  val maxPlaying: Int = 1,
  val startMuted: Boolean = true,
  /** Picks the playing video among the eligible ones, across all buckets. */
  val strategy: PlaybackStrategy = PlaybackStrategies.ClosestToCenter,
  val player: ReelixPlayerConfig = ReelixPlayerConfig(),
  /** Full control over player creation; overrides [player]. */
  val playerFactory: ((Context) -> ExoPlayer)? = null,
  /** Called before a pooled player is released for good (release ad loaders here). */
  val onPlayerReleased: (ExoPlayer) -> Unit = {},
) {
  init {
    require(maxPlayers >= 1) { "maxPlayers must be >= 1" }
    require(maxPlaying in 1..maxPlayers) { "maxPlaying must be in 1..maxPlayers" }
  }
}
