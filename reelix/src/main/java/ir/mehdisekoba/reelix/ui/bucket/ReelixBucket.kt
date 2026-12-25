package ir.mehdisekoba.reelix.ui.bucket

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategies
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategy

internal val LocalReelixBucket = compositionLocalOf { 0 }

/**
 * A group of videos with its own rules, like Kohii's Bucket. Buckets can be nested, for example a
 * horizontal carousel inside a vertical feed: each bucket picks its own video with its [strategy]
 * (at most [maxPlaying]). A bucket's limit applies to its complete subtree, and Reelix's global
 * `maxPlaying` applies across all root buckets. Locking a bucket pauses it and every bucket inside it.
 */
@Composable
fun ReelixBucket(
  reelix: Reelix,
  strategy: PlaybackStrategy = PlaybackStrategies.ClosestToCenter,
  maxPlaying: Int = 1,
  locked: Boolean = false,
  content: @Composable () -> Unit,
) {
  require(maxPlaying >= 1) { "maxPlaying must be >= 1" }
  val parent = LocalReelixBucket.current
  val id = remember(reelix) { reelix.newBucketId() }
  SideEffect {
    reelix.registerBucket(id, parent.takeIf { it != 0 }, strategy, maxPlaying)
    reelix.setBucketLocked(id, locked)
  }
  DisposableEffect(reelix, id) { onDispose { reelix.unregisterBucket(id) } }
  CompositionLocalProvider(LocalReelixBucket provides id, content)
}
