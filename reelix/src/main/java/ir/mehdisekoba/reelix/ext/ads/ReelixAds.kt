@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.mehdisekoba.reelix.ext.ads

import android.content.Context
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AdViewProvider
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.ima.ImaAdsLoader
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import ir.mehdisekoba.reelix.ui.state.ReelixVideoState
import java.util.WeakHashMap

/**
 *
 *
 * ```
 * val reelix = rememberReelix(ReelixConfig(
 *   playerFactory = ReelixAds::createPlayer,
 *   onPlayerReleased = ReelixAds::onPlayerReleased,
 * ))
 * ReelixVideo(reelix, id, ReelixAds.mediaItem(videoUri, adTagUri),
 *   overlay = { ReelixControls(it); ReelixAdOverlay(it) })
 * ```
 * Each pooled player owns one [ImaAdsLoader]; the ad container view is handed to whichever host
 * currently shows the player.
 */
object ReelixAds {
  private class Holder(val loader: ImaAdsLoader) : AdViewProvider {
    var container: ViewGroup? = null
    override fun getAdViewGroup(): ViewGroup? = container
  }

  private val holders = WeakHashMap<ExoPlayer, Holder>()

  fun mediaItem(contentUri: Uri, adTagUri: Uri): MediaItem =
    MediaItem.Builder()
      .setUri(contentUri)
      .setAdsConfiguration(MediaItem.AdsConfiguration.Builder(adTagUri).build())
      .build()

  fun createPlayer(context: Context): ExoPlayer {
    val app = context.applicationContext
    val loader = ImaAdsLoader.Builder(app).build()
    val holder = Holder(loader)
    val sources = DefaultMediaSourceFactory(app)
      .setLocalAdInsertionComponents({ loader }, holder)
    val player = ExoPlayer.Builder(app)
      .setMediaSourceFactory(sources)
      .setHandleAudioBecomingNoisy(true)
      .build()
    loader.setPlayer(player)
    synchronized(holders) { holders[player] = holder }
    return player
  }

  fun onPlayerReleased(player: ExoPlayer) {
    val holder = synchronized(holders) { holders.remove(player) } ?: return
    holder.loader.setPlayer(null)
    holder.loader.release()
  }

  internal fun attach(player: ExoPlayer, container: ViewGroup?) {
    synchronized(holders) { holders[player]?.container = container }
  }
}

/** Place this in the `overlay` slot, above the video. It is the surface IMA draws its UI into. */
@Composable
fun BoxScope.ReelixAdOverlay(state: ReelixVideoState) {
  val player = state.player ?: return
  AndroidView(
    factory = { FrameLayout(it) },
    modifier = Modifier.matchParentSize(),
    update = { ReelixAds.attach(player, it) },
  )
  DisposableEffect(player) { onDispose { ReelixAds.attach(player, null) } }
}
