@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.mehdisekoba.reelix.player.media3

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import ir.mehdisekoba.reelix.core.port.HostUi
import ir.mehdisekoba.reelix.core.port.POSITION_UNKNOWN
import ir.mehdisekoba.reelix.core.port.PlaybackSlot
import ir.mehdisekoba.reelix.core.port.SlotFactory
import ir.mehdisekoba.reelix.config.ReelixConfig

/** Reuses players: creating one (and its codecs) is expensive. Main thread only. */
internal class PlayerPool(
  private val context: Context,
  private val config: ReelixConfig,
) {
  private val idle = ArrayDeque<ExoPlayer>()

  fun acquire(): ExoPlayer =
    idle.removeLastOrNull() ?: (config.playerFactory?.invoke(context) ?: config.player.createPlayer(context))

  fun recycle(player: ExoPlayer) {
    try {
      player.playWhenReady = false
      player.stop()
      player.clearMediaItems()
    } catch (failure: Throwable) {
      try {
        destroy(player)
      } catch (cleanupFailure: Throwable) {
        failure.addSuppressed(cleanupFailure)
      }
      throw failure
    }

    if (idle.size < config.maxPlayers) idle.addLast(player) else destroy(player)
  }

  fun clear() {
    if (idle.isEmpty()) return
    val players = idle.toList()
    idle.clear()
    var failure: Throwable? = null
    players.forEach { player ->
      try {
        destroy(player)
      } catch (error: Throwable) {
        if (failure == null) failure = error else failure.addSuppressed(error)
      }
    }
    failure?.let { throw it }
  }

  private fun destroy(player: ExoPlayer) {
    // A client cleanup callback must never prevent ExoPlayer from releasing its resources.
    try {
      config.onPlayerReleased(player)
    } finally {
      player.release()
    }
  }
}

/** Gives the engine pooled ExoPlayers, one per active video. */
class Media3SlotFactory(context: Context, config: ReelixConfig) : SlotFactory {
  private val pool = PlayerPool(context, config)
  override fun create(): PlaybackSlot = Media3Slot(pool.acquire(), pool)
  override fun trim() = pool.clear()
  override fun clear() = pool.clear()
}

private val MediaAudioAttributes: AudioAttributes = AudioAttributes.Builder()
  .setUsage(C.USAGE_MEDIA)
  .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
  .build()

internal class Media3Slot(
  private val player: ExoPlayer,
  private val pool: PlayerPool,
) : PlaybackSlot {
  private var ui: Media3HostUi? = null
  private var focus: Boolean? = null

  private val listener = object : Player.Listener {
    override fun onEvents(player: Player, events: Player.Events) = sync()
    override fun onIsPlayingChanged(isPlaying: Boolean) { ui?.onPlayingChanged(isPlaying) }
    override fun onRenderedFirstFrame() { ui?.onFirstFrame() }
    override fun onPlaybackStateChanged(playbackState: Int) {
      if (playbackState == Player.STATE_ENDED) ui?.onEnded()
    }
    override fun onPlayerError(error: PlaybackException) { ui?.onError(error) }
  }

  init {
    player.addListener(listener)
  }

  override fun prepare(media: Any, startPositionMs: Long) {
    ui?.onItemChanged()
    player.setMediaItem(media as MediaItem, if (startPositionMs < 0) C.TIME_UNSET else startPositionMs)
    player.prepare()
  }

  override fun setPlaying(playing: Boolean) {
    if (player.playWhenReady != playing) player.playWhenReady = playing
  }

  override fun setOptions(loop: Boolean, volume: Float) {
    player.repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    if (player.volume != volume) player.volume = volume
    // Muted autoplay must not steal audio focus from the user's music.
    val wantsFocus = volume > 0f
    if (focus != wantsFocus) {
      focus = wantsFocus
      player.setAudioAttributes(MediaAudioAttributes, wantsFocus)
    }
  }

  override fun restartIfEnded() {
    if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
  }

  override fun positionToSave(): Long? = when {
    player.mediaItemCount == 0 -> POSITION_UNKNOWN
    player.playbackState == Player.STATE_ENDED || player.isCurrentMediaItemLive -> null
    else -> player.currentPosition
  }

  override fun seekTo(positionMs: Long) = player.seekTo(positionMs)

  override fun bind(ui: HostUi?) {
    val next = ui as Media3HostUi?
    if (next === this.ui) return
    val previous = this.ui
    this.ui = next
    try {
      previous?.onUnbound()
    } finally {
      next?.let {
        it.onBound(player)
        sync()
      }
    }
  }

  override fun release() {
    val previous = ui
    ui = null
    focus = null
    var failure: Throwable? = null

    fun cleanup(block: () -> Unit) {
      try {
        block()
      } catch (error: Throwable) {
        if (failure == null) failure = error else failure.addSuppressed(error)
      }
    }

    cleanup { player.removeListener(listener) }
    cleanup { previous?.onUnbound() }
    // Always return or destroy the player, even if a listener/UI cleanup callback failed.
    cleanup { pool.recycle(player) }
    failure?.let { throw it }
  }

  private fun sync() {
    val host = ui ?: return
    val size = player.videoSize
    val ratio = if (size.width > 0 && size.height > 0) size.width * size.pixelWidthHeightRatio / size.height else 0f
    host.onPlaybackChanged(player.isPlaying, player.playbackState == Player.STATE_BUFFERING, ratio)
  }
}
