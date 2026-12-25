package ir.mehdisekoba.reelix.player.media3

import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.ExoPlayer
import ir.mehdisekoba.reelix.core.port.HostUi

/**
 * What a Media3 slot needs from the UI that shows its video. Compose implements it in
 * `ReelixVideoState`; a View based host could implement it too.
 */
interface Media3HostUi : HostUi {
  /** The video got [player] and must render it. */
  fun onBound(player: ExoPlayer)

  /** The player was taken away; clear everything that belongs to it. */
  fun onUnbound()

  /** A new media item was set: forget the old error and first frame. */
  fun onItemChanged()

  /** [videoAspectRatio] is 0 while the size is unknown. */
  fun onPlaybackChanged(isPlaying: Boolean, isBuffering: Boolean, videoAspectRatio: Float)

  fun onPlayingChanged(isPlaying: Boolean)
  fun onFirstFrame()
  fun onEnded()
  fun onError(error: PlaybackException?)
}
