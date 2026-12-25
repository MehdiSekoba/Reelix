package ir.mehdisekoba.reelix.ui.state

import androidx.media3.common.PlaybackException

interface ReelixCallback {
  /** The video got a player and is shown. */
  fun onBound() {}
  /** The player was taken away (scrolled off, preempted, released). */
  fun onUnbound() {}
  fun onPlayingChanged(isPlaying: Boolean) {}
  fun onFirstFrame() {}
  fun onEnded() {}
  fun onError(error: PlaybackException) {}
}
