@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.mehdisekoba.reelix.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.media3.common.MediaItem
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.media3.ui.compose.SurfaceType
import ir.mehdisekoba.reelix.core.model.HostSpec
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.bucket.LocalReelixBucket
import ir.mehdisekoba.reelix.ui.internal.reelixHost
import ir.mehdisekoba.reelix.ui.internal.rememberReelixHost
import ir.mehdisekoba.reelix.ui.state.ReelixCallback
import ir.mehdisekoba.reelix.ui.state.ReelixVideoState
import kotlin.math.roundToInt

/**
 * A video that plays automatically when visible enough.
 *
 * @param videoKey stable identity of the video. The same key in another place (fullscreen, another
 * screen) continues the same playback.
 * @param layer a visible higher layer takes over from lower ones; use 1 for fullscreen.
 * @param playDelayMs wait this long after the video is chosen before it starts.
 * @param bucketId normally inherited from the enclosing [ReelixBucket].
 * @param poster shown until the first frame is rendered; load your thumbnail here.
 * @param contentScale [ContentScale.Fit] letterboxes the video; [ContentScale.Crop] fills the whole
 * area and crops the overflow (grid tiles, full-screen reels). Other Compose [ContentScale] modes
 * are also supported, including [ContentScale.FillBounds], [ContentScale.FillWidth], and
 * [ContentScale.FillHeight]. [ContentScale.Inside] and [ContentScale.None] fall back to Fit because
 * a video surface exposes its aspect ratio here, not a stable intrinsic pixel size.
 * @param overlay controls, spinner, error UI.
 */
@Composable
fun ReelixVideo(
  reelix: Reelix,
  videoKey: Any,
  mediaItem: MediaItem,
  modifier: Modifier = Modifier,
  autoPlay: Boolean = true,
  loop: Boolean = true,
  visibilityThreshold: Float = 0.65f,
  layer: Int = 0,
  playDelayMs: Long = 0L,
  bucketId: Int = LocalReelixBucket.current,
  callback: ReelixCallback? = null,
  surfaceType: @SurfaceType Int = SURFACE_TYPE_TEXTURE_VIEW,
  contentScale: ContentScale = ContentScale.Fit,
  poster: @Composable () -> Unit = {},
  overlay: @Composable BoxScope.(ReelixVideoState) -> Unit = { ReelixControls(it) },
) {
  require(visibilityThreshold.isFinite() && visibilityThreshold in 0f..1f) {
    "visibilityThreshold must be between 0 and 1"
  }
  require(playDelayMs >= 0L) { "playDelayMs must be >= 0" }
  key(reelix, videoKey) {
    val spec = HostSpec(mediaItem, autoPlay, loop, visibilityThreshold, layer, bucketId, playDelayMs)
    val state = rememberReelixHost(reelix, videoKey, spec, callback)
    val crop = contentScale == ContentScale.Crop
    Box(
      modifier = modifier.reelixHost(reelix, state).clipToBounds(),
      contentAlignment = Alignment.Center,
    ) {
      state.player?.let { player ->
        val ratio = state.videoAspectRatio
        key(player) {
          PlayerSurface(
            player = player,
            modifier = if (ratio > 0f && ratio.isFinite()) {
              Modifier.scaleVideo(ratio, contentScale)
            } else {
              Modifier.fillMaxSize()
            },
            surfaceType = surfaceType,
          )
        }
      }
      if (!state.hasRenderedFirstFrame) poster()
      overlay(state)
    }
  }
}

/**
 * Applies every Compose [ContentScale] mode to a video surface with the given source aspect ratio.
 * The parent owns the viewport; this child may be smaller (Fit/Inside) or larger (Crop/None).
 */
private fun Modifier.scaleVideo(ratio: Float, contentScale: ContentScale): Modifier =
  layout { measurable, constraints ->
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    if (width == Constraints.Infinity || height == Constraints.Infinity || width <= 0 || height <= 0) {
      val placeable = measurable.measure(constraints)
      return@layout layout(placeable.width, placeable.height) {
        placeable.placeRelative(0, 0)
      }
    }

    // Only the aspect ratio matters; normalized dimensions avoid overflow for unusual ratios.
    val source = Size(ratio, 1f)
    val destination = Size(width.toFloat(), height.toFloat())
    val effectiveScale = when (contentScale) {
      ContentScale.Inside, ContentScale.None -> ContentScale.Fit
      else -> contentScale
    }
    val scale = effectiveScale.computeScaleFactor(source, destination)
    val targetWidth = (source.width * scale.scaleX).roundToInt().coerceAtLeast(1)
    val targetHeight = (source.height * scale.scaleY).roundToInt().coerceAtLeast(1)
    val placeable = measurable.measure(Constraints.fixed(targetWidth, targetHeight))

    layout(width, height) {
      placeable.placeRelative((width - placeable.width) / 2, (height - placeable.height) / 2)
    }
  }
