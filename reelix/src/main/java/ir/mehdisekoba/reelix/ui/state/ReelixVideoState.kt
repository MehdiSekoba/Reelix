package ir.mehdisekoba.reelix.ui.state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.ExoPlayer
import ir.mehdisekoba.reelix.player.external.ExternalHost
import ir.mehdisekoba.reelix.player.media3.Media3HostUi
import ir.mehdisekoba.reelix.runtime.Reelix

/** Observable state of one video on screen, handed to the overlay slot. */
@Stable
class ReelixVideoState internal constructor(
  private val reelix: Reelix,
  val key: Any,
  internal val hostId: Int,
) : Media3HostUi, ExternalHost {
  /** Non-null only while this host owns a Media3 player. */
  var player: ExoPlayer? by mutableStateOf(null)
    private set
  var isPlaying: Boolean by mutableStateOf(false)
    private set
  var isBuffering: Boolean by mutableStateOf(false)
    private set
  var hasRenderedFirstFrame: Boolean by mutableStateOf(false)
    private set
  var videoAspectRatio: Float by mutableFloatStateOf(0f)
    private set
  var error: PlaybackException? by mutableStateOf(null)
    private set

  /** True while a player, Media3 or external, is attached and showing this video. */
  var isBound: Boolean by mutableStateOf(false)
    internal set

  internal var callback: ReelixCallback? = null

  val isMuted: Boolean get() = reelix.isMuted(key)

  fun play() = reelix.play(key)
  fun pause() = reelix.pause(key)
  fun toggleMute() = reelix.toggleMute(key)

  fun seekTo(positionMs: Long) = reelix.seekTo(key, positionMs)

  fun retry() {
    error = null
    player?.prepare()
  }

  // ---- ExternalHost ----------------------------------------------------------------------

  override fun onExternalBound() {
    reset()
    isBound = true
    callback?.onBound()
  }

  override fun onExternalUnbound() {
    val wasBound = isBound
    reset()
    if (wasBound) callback?.onUnbound()
  }

  override fun reportExternal(
    isPlaying: Boolean?,
    isBuffering: Boolean?,
    firstFrame: Boolean?,
    aspectRatio: Float?,
  ) {
    isPlaying?.let {
      if (this.isPlaying != it) callback?.onPlayingChanged(it)
      this.isPlaying = it
    }
    isBuffering?.let { this.isBuffering = it }
    firstFrame?.let {
      if (it && !hasRenderedFirstFrame) callback?.onFirstFrame()
      hasRenderedFirstFrame = it
    }
    aspectRatio?.takeIf { it.isFinite() && it > 0f }?.let { videoAspectRatio = it }
  }

  // ---- Media3HostUi ----------------------------------------------------------------------

  override fun onBound(player: ExoPlayer) {
    reset()
    this.player = player
    error = player.playerError
    isBound = true
    callback?.onBound()
  }

  override fun onUnbound() {
    val wasBound = isBound
    reset()
    if (wasBound) callback?.onUnbound()
  }

  override fun onItemChanged() {
    error = null
    isPlaying = false
    isBuffering = false
    hasRenderedFirstFrame = false
    videoAspectRatio = 0f
  }

  override fun onPlaybackChanged(isPlaying: Boolean, isBuffering: Boolean, videoAspectRatio: Float) {
    this.isPlaying = isPlaying
    this.isBuffering = isBuffering
    if (videoAspectRatio.isFinite() && videoAspectRatio > 0f) {
      this.videoAspectRatio = videoAspectRatio
    }
  }

  override fun onPlayingChanged(isPlaying: Boolean) {
    callback?.onPlayingChanged(isPlaying)
  }

  override fun onFirstFrame() {
    hasRenderedFirstFrame = true
    callback?.onFirstFrame()
  }

  override fun onEnded() {
    callback?.onEnded()
  }

  override fun onError(error: PlaybackException?) {
    this.error = error
    if (error != null) callback?.onError(error)
  }

  internal fun reset() {
    player = null
    isPlaying = false
    isBuffering = false
    hasRenderedFirstFrame = false
    videoAspectRatio = 0f
    error = null
    isBound = false
  }
}
