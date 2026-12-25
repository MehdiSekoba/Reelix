@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.mehdisekoba.reelix.config

import android.content.Context
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.RenderersFactory
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.trackselection.TrackSelector
import androidx.media3.exoplayer.upstream.BandwidthMeter
import ir.mehdisekoba.reelix.cache.ReelixCache


class ReelixPlayerConfig(
  /** Disk cache size; 0 disables the cache. */
  val cacheBytes: Long = 0L,
  val loadControl: LoadControl? = null,
  val trackSelector: ((Context) -> TrackSelector)? = null,
  val bandwidthMeter: BandwidthMeter? = null,
  val renderersFactory: RenderersFactory? = null,
  val configurePlayer: (ExoPlayer) -> Unit = {},
  /** Replaces the media source factory (and with it the cache). Needed for custom data sources. */
  val mediaSourceFactory: ((Context) -> MediaSource.Factory)? = null,
  val seekParameters: SeekParameters = SeekParameters.DEFAULT,
  /** Applied to every new player, for example to cap the video size or set the audio language. */
  val trackSelectionParameters: ((TrackSelectionParameters.Builder) -> Unit)? = null,
  val handleAudioBecomingNoisy: Boolean = true,
) {
  init {
    require(cacheBytes >= 0L) { "cacheBytes must be >= 0" }
  }

  fun createPlayer(context: Context): ExoPlayer {
    val app = context.applicationContext
    val builder = ExoPlayer.Builder(app)
    renderersFactory?.let(builder::setRenderersFactory)
    loadControl?.let(builder::setLoadControl)
    trackSelector?.let { builder.setTrackSelector(it(app)) }
    bandwidthMeter?.let(builder::setBandwidthMeter)
    val sources = mediaSourceFactory?.invoke(app)
      ?: if (cacheBytes > 0) ReelixCache.mediaSourceFactory(app, cacheBytes) else null
    sources?.let(builder::setMediaSourceFactory)
    builder.setHandleAudioBecomingNoisy(handleAudioBecomingNoisy)
    val player = builder.build()
    try {
      player.setSeekParameters(seekParameters)
      trackSelectionParameters?.let { configure ->
        player.trackSelectionParameters =
          player.trackSelectionParameters
            .buildUpon()
            .also(configure)
            .build()
      }
      configurePlayer(player)
      return player
    } catch (failure: Throwable) {
      // Configuration callbacks are user supplied; never leak a player if one throws.
      try {
        player.release()
      } catch (cleanupFailure: Throwable) {
        failure.addSuppressed(cleanupFailure)
      }
      throw failure
    }
  }
}
