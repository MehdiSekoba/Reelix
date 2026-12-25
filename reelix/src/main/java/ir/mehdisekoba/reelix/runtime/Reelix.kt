package ir.mehdisekoba.reelix.runtime

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ir.mehdisekoba.reelix.core.engine.PlaybackEngine
import ir.mehdisekoba.reelix.core.model.HostPosition
import ir.mehdisekoba.reelix.core.model.HostSpec
import ir.mehdisekoba.reelix.core.model.PlaybackInfo
import ir.mehdisekoba.reelix.core.model.VolumeInfo
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategy
import ir.mehdisekoba.reelix.config.ReelixConfig
import ir.mehdisekoba.reelix.core.port.HostUi
import ir.mehdisekoba.reelix.player.media3.Media3SlotFactory

/**
 * Decides which videos get a player and which of them play. Main thread only.
 * Get an instance with `rememberReelix`.
 */
@Stable
class Reelix internal constructor(
  context: Context,
  config: ReelixConfig,
) : ComponentCallbacks2 {

  private val appContext = context.applicationContext
  private var released = false

  private val engine = PlaybackEngine(
    factory = Media3SlotFactory(appContext, config),
    scheduler = HandlerScheduler(),
    maxPlayers = config.maxPlayers,
    maxPlaying = config.maxPlaying,
    startMuted = config.startMuted,
    globalStrategy = config.strategy,
  )
  private var nextHostId = 0
  private var nextBucketId = 1
  private var mutedState by mutableStateOf(config.startMuted)

  /** Bumped whenever a per-video volume changes, so reads of [isMuted] (key) recompose. */
  private var volumeRevision by mutableIntStateOf(0)

  init {
    appContext.registerComponentCallbacks(this)
  }

  var isMuted: Boolean
    get() = mutedState
    set(value) {
      if (released || mutedState == value) return
      mutedState = value
      engine.muted = value
    }

  /** Pause everything, for example while a bottom sheet covers the list. */
  var isLocked: Boolean = false
    set(value) {
      if (released || field == value) return
      field = value
      engine.locked = value
    }

  /** Starts a video and keeps it going over the others, even when `autoPlay` is false. */
  fun play(key: Any) {
    if (!released) engine.play(key)
  }

  /** Pauses a video, and stops it from starting by itself until [play] is called. */
  fun pause(key: Any) {
    if (!released) engine.pause(key)
  }

  fun seekTo(key: Any, positionMs: Long) {
    if (!released) engine.seekTo(key, positionMs)
  }

  /** Volume of one video, overriding [isMuted]. Pass null to go back to the global setting. */
  fun setVolume(key: Any, info: VolumeInfo?) {
    if (released) return
    engine.setVolume(key, info)
    volumeRevision++
  }

  /** Returns the effective mute state for [key], including per-video and global settings. */
  fun isMuted(key: Any): Boolean {
    // Read both states so a composable that calls this recomposes on a global or per-video change.
    mutedState
    volumeRevision
    return if (released) mutedState else engine.isMuted(key)
  }

  /** Toggles mute for [key] without changing the global mute state or other videos. */
  fun toggleMute(key: Any) {
    if (released) return
    engine.toggleMute(key)
    volumeRevision++
  }

  fun getPlaybackInfo(key: Any): PlaybackInfo? =
    if (released) null else engine.getPosition(key)?.let { PlaybackInfo(it) }

  fun setPlaybackInfo(key: Any, info: PlaybackInfo?) {
    if (!released) engine.setPosition(key, info?.positionMs)
  }

  /** Locks everything inside a bucket made by `ReelixBucket`. */
  fun setBucketLocked(bucketId: Int, locked: Boolean) {
    if (!released) engine.setBucketLocked(bucketId, locked)
  }

  /** Positions for keys of type String, Int or Long, to survive process death. */
  fun exportState(): ArrayList<String> = if (released) arrayListOf() else engine.exportPositions()
  fun importState(state: List<String>) {
    if (!released) engine.importPositions(state)
  }

  internal fun newBucketId() = nextBucketId++
  internal fun registerBucket(id: Int, parent: Int?, strategy: PlaybackStrategy, maxPlaying: Int) {
    if (!released) engine.registerBucket(id, parent, strategy, maxPlaying)
  }

  internal fun unregisterBucket(id: Int) {
    if (!released) engine.unregisterBucket(id)
  }

  internal fun nextHostId() = nextHostId++
  internal fun attach(hostId: Int, key: Any, ui: HostUi) {
    if (!released) engine.attach(hostId, key, ui)
  }

  internal fun update(hostId: Int, spec: HostSpec) {
    if (!released) engine.update(hostId, spec)
  }

  internal fun onPosition(hostId: Int, position: HostPosition) {
    if (!released) engine.onPosition(hostId, position)
  }

  internal fun detach(hostId: Int) {
    if (!released) engine.detach(hostId)
  }
  internal fun start() {
    if (!released) engine.start()
  }

  internal fun stop() {
    if (!released) engine.stop()
  }

  internal fun release() {
    if (released) return
    released = true
    try {
      appContext.unregisterComponentCallbacks(this)
    } finally {
      engine.release()
    }
  }

  @Suppress("DEPRECATION")
  override fun onTrimMemory(level: Int) {
    if (released) return
    when (level) {
      ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE,
      ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW,
      ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL -> engine.trimMemory()
    }
  }

  override fun onConfigurationChanged(newConfig: Configuration) = Unit

  @Deprecated("Deprecated in Java")
  override fun onLowMemory() {
    if (!released) engine.trimMemory()
  }
}
