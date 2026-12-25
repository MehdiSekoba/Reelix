package ir.mehdisekoba.reelix.core.model

import ir.mehdisekoba.reelix.core.port.PlaybackSlot

/** How loud a video is. [muted] wins over [volume]. */
data class VolumeInfo(val muted: Boolean = false, val volume: Float = 1f) {
  init {
    require(volume.isFinite() && volume in 0f..1f) { "volume must be finite and between 0 and 1" }
  }
}

/** What is needed to resume a video later. */
data class PlaybackInfo(val positionMs: Long = 0L) {
  init {
    require(positionMs >= 0L) { "positionMs must be >= 0" }
  }
}

data class HostSpec(
  val media: Any,
  val autoPlay: Boolean,
  val loop: Boolean,
  val threshold: Float,
  val layer: Int,
  val bucketId: Int,
  val playDelayMs: Long,
  /** Set for players that live in the composition (YouTube); they bypass the pool. */
  val external: PlaybackSlot? = null,
)

data class HostPosition(
  val visibleFraction: Float,
  val distanceToCenter: Float,
  val top: Float,
  val left: Float,
)
