package ir.mehdisekoba.reelix.ext.pip

import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import ir.mehdisekoba.reelix.runtime.Reelix

/** Everything is on by default; turn off what you do not want. */
data class ReelixPipConfig(
  /** Android 12+: enter PiP by itself when the user goes home while a video plays. */
  val autoEnter: Boolean = true,
  /** Before Android 12: enter PiP from `onUserLeaveHint`. */
  val enterOnUserLeave: Boolean = true,
  /** Adds a play/pause button to the PiP window. */
  val showPlayPauseAction: Boolean = true,
  val playLabel: String = "Play",
  val pauseLabel: String = "Pause",
)

/** The video that PiP would show. */
data class PipSource(
  val key: Any,
  val mediaItem: MediaItem,
  val aspectRatio: Float = 16f / 9f,
  val loop: Boolean = true,
) {
  init {
    require(aspectRatio.isFinite() && aspectRatio > 0f) {
      "aspectRatio must be finite and greater than zero"
    }
  }
}

/**
 * Picture-in-Picture for the video that is playing. Optional: nothing in Reelix depends on this
 * module. Get it with [rememberReelixPip].
 */
@Stable
class ReelixPip internal constructor(
  internal val reelix: Reelix,
  private val activity: ComponentActivity,
  internal val config: ReelixPipConfig,
) {
  /** True while the activity is shown in the small PiP window. */
  var isInPip: Boolean by mutableStateOf(false)
    internal set

  /** The playing video that can enter PiP; null when none plays. */
  var current: PipSource? by mutableStateOf(null)
    private set

  internal var isPipPlaying: Boolean by mutableStateOf(true)
  private var owner: Any? = null
  private var pendingClearOwner: Any? = null

  /** The device and the activity allow PiP (needs `supportsPictureInPicture` in the manifest). */
  val isSupported: Boolean
    get() = activity.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)

  /** Enters PiP with the current video. Returns false if there is none or PiP is not possible. */
  fun enter(): Boolean {
      return !(!isSupported || current == null || isInPip) && try {
          activity.enterPictureInPictureMode(buildParams())
      } catch (_: IllegalStateException) {
          false // manifest does not declare supportsPictureInPicture
      }
  }

  internal fun report(owner: Any, source: PipSource) {
    this.owner = owner
    pendingClearOwner = null
    current = source
    applyParams()
  }

  internal fun clear(owner: Any) {
    if (this.owner !== owner) return
    // Inline content may be unbound while the PiP host takes over the same video.
    // Defer clearing until PiP exits, unless a new owner reports the source first.
    if (isInPip) {
      pendingClearOwner = owner
      return
    }
    clearNow(owner)
  }

  internal fun onPipModeChanged(inPip: Boolean) {
    isInPip = inPip
    if (!inPip) {
      pendingClearOwner?.let(::clearNow)
    }
    applyParams()
  }

  private fun clearNow(owner: Any) {
    if (this.owner !== owner) return
    this.owner = null
    pendingClearOwner = null
    current = null
    applyParams()
  }

  internal fun togglePlayback() {
    val key = current?.key ?: return
    if (isPipPlaying) reelix.pause(key) else reelix.play(key)
  }

  internal fun applyParams() {
    if (!isSupported) return
    try {
      activity.setPictureInPictureParams(buildParams())
    } catch (_: IllegalStateException) {
      // activity is finishing, or PiP is not declared
    }
  }

  private fun buildParams(): PictureInPictureParams {
    val source = current
    val ratio = (source?.aspectRatio ?: (16f / 9f)).coerceIn(MIN_RATIO, MAX_RATIO)
    val builder = PictureInPictureParams.Builder()
      .setAspectRatio(Rational((ratio * 1000).toInt(), 1000))
    if (config.showPlayPauseAction && source != null) builder.setActions(listOf(playPauseAction()))
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      builder.setAutoEnterEnabled(config.autoEnter && source != null)
      builder.setSeamlessResizeEnabled(true)
    }
    return builder.build()
  }

  private fun playPauseAction(): RemoteAction {
    val playing = isPipPlaying
    val label = if (playing) config.pauseLabel else config.playLabel
    val icon = Icon.createWithResource(
      activity,
      if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
    )
    val intent = PendingIntent.getBroadcast(
      activity, 0,
      Intent(ACTION_TOGGLE).setPackage(activity.packageName),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    return RemoteAction(icon, label, label, intent)
  }

  internal companion object {
    const val ACTION_TOGGLE = "ir.mehdisekoba.reelix.ext.pip.TOGGLE"
    // Android rejects ratios outside 1:2.39 .. 2.39:1.
    const val MIN_RATIO = 0.42f
    const val MAX_RATIO = 2.39f
  }
}
