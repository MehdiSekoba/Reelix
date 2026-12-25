package ir.mehdisekoba.reelix.player.external

import ir.mehdisekoba.reelix.core.port.HostUi
import ir.mehdisekoba.reelix.core.port.POSITION_UNKNOWN
import ir.mehdisekoba.reelix.core.port.PlaybackSlot

/** What an external player may tell the UI that shows it. Implemented by `ReelixVideoState`. */
interface ExternalHost : HostUi {
  fun onExternalBound()
  fun onExternalUnbound()
  fun reportExternal(
    isPlaying: Boolean? = null,
    isBuffering: Boolean? = null,
    firstFrame: Boolean? = null,
    aspectRatio: Float? = null,
  )
}

/**
 * A player that is not Media3 (YouTube, a vendor SDK). It joins the same selection, buckets,
 * fullscreen layers and position store as ordinary videos. Implement it around a view that lives
 * in your composition and show it with `ReelixExternalVideo`.
 */
interface ReelixExternalPlayer {
  /** [media] is whatever you pass to `ReelixExternalVideo`; [startPositionMs] < 0 means the start. */
  fun prepare(media: Any, startPositionMs: Long)
  fun setPlaying(playing: Boolean)
  fun setOptions(loop: Boolean, volume: Float)
  fun seekTo(positionMs: Long)

  /** null forgets the position, for example when the video ended; negative keeps the old one. */
  fun currentPositionMs(): Long?

  /** Called with the host that now shows this player, or null when it lost it. */
  fun onBound(host: ExternalHost?) {}

  /** The video lost its slot: pause and free what you can. */
  fun onDeactivated() {}
}

/** Adapts a [ReelixExternalPlayer] to the engine's slot port. */
internal class ExternalSlot(private val player: ReelixExternalPlayer) : PlaybackSlot {
  private var host: ExternalHost? = null

  override fun prepare(media: Any, startPositionMs: Long) = player.prepare(media, startPositionMs)
  override fun setPlaying(playing: Boolean) = player.setPlaying(playing)
  override fun setOptions(loop: Boolean, volume: Float) = player.setOptions(loop, volume)
  override fun restartIfEnded() = player.seekTo(0)
  override fun positionToSave(): Long? =
    player.currentPositionMs()?.let { if (it < 0) POSITION_UNKNOWN else it }
  override fun seekTo(positionMs: Long) = player.seekTo(positionMs)

  override fun bind(ui: HostUi?) {
    val next = ui as ExternalHost?
    if (next === host) return

    val previous = host
    host = next
    var failure: Throwable? = null
    try {
      previous?.onExternalUnbound()
    } catch (error: Throwable) {
      failure = error
    }

    try {
      next?.onExternalBound()
    } catch (error: Throwable) {
      if (failure == null) failure = error else failure.addSuppressed(error)
    }

    try {
      player.onBound(next)
    } catch (error: Throwable) {
      if (failure == null) failure = error else failure.addSuppressed(error)
    }
    failure?.let { throw it }
  }

  override fun release() {
    var failure: Throwable? = null
    try {
      bind(null)
    } catch (error: Throwable) {
      failure = error
    }
    try {
      player.onDeactivated()
    } catch (error: Throwable) {
      if (failure == null) failure = error else failure.addSuppressed(error)
    }
    failure?.let { throw it }
  }
}
