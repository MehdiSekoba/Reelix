package ir.mehdisekoba.reelix.core.selection

/** A visible video that is a candidate for playback inside one bucket. */
data class PlaybackCandidate(
  val key: Any,
  val bucketId: Int,
  /** Visible part of the host, 0..1. */
  val visibleFraction: Float,
  /** Distance in px between the center of the host and the center of the window. */
  val distanceToCenter: Float,
  val top: Float,
  val left: Float,
  /** Order in which the host entered the composition. */
  val order: Int,
)

/**
 * Chooses which candidates should play. Return them in order of preference; each bucket's
 * `maxPlaying` limit, ancestor bucket limits, and the global `maxPlaying` limit are applied after
 * selection. Candidates are already eligible (visible
 * enough, auto play, not paused, not locked).
 */
fun interface PlaybackStrategy {
  fun select(candidates: List<PlaybackCandidate>): List<PlaybackCandidate>
}

object PlaybackStrategies {
  /** Default: the video closest to the center of the window. */
  val ClosestToCenter = PlaybackStrategy { c ->
    c.sortedWith(compareBy({ it.distanceToCenter }, { it.order }))
  }

  /** The video that shows the largest part of itself. */
  val MostVisible = PlaybackStrategy { c ->
    c.sortedWith(compareBy({ -it.visibleFraction }, { it.distanceToCenter }, { it.order }))
  }

  /** The upper-most video, like a vertical feed that always plays the first visible item. */
  val TopMost = PlaybackStrategy { c -> c.sortedWith(compareBy({ it.top }, { it.left }, { it.order })) }

  /** The left-most video, for horizontal lists. */
  val LeftMost = PlaybackStrategy { c -> c.sortedWith(compareBy({ it.left }, { it.top }, { it.order })) }

  /** Keeps every candidate, so that `maxPlaying` alone decides how many play. */
  val All = PlaybackStrategy { c -> c.sortedWith(compareBy({ it.distanceToCenter }, { it.order })) }
}
