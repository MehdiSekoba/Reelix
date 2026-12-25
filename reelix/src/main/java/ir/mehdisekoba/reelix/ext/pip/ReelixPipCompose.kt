package ir.mehdisekoba.reelix.ext.pip

import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.PictureInPictureModeChangedInfo
import androidx.core.content.ContextCompat
import androidx.core.util.Consumer
import androidx.media3.common.MediaItem
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.ReelixVideo
import ir.mehdisekoba.reelix.ui.state.ReelixVideoState

private const val PIP_LAYER = 2

private fun Context.findComponentActivity(): ComponentActivity {
  var c: Context = this
  while (c is ContextWrapper) {
    if (c is ComponentActivity) return c
    c = c.baseContext
  }
  error("ReelixPip needs to be used inside a ComponentActivity")
}

/**
 * Creates the PiP controller of the current activity. The activity must declare, in the manifest:
 * `android:supportsPictureInPicture="true"` and
 * `android:configChanges="screenSize|smallestScreenSize|screenLayout|orientation"`.
 */
@Composable
fun rememberReelixPip(reelix: Reelix, config: ReelixPipConfig = ReelixPipConfig()): ReelixPip {
  val activity = LocalContext.current.findComponentActivity()
  val pip = remember(reelix, activity, config) { ReelixPip(reelix, activity, config) }

  DisposableEffect(pip) {
    pip.onPipModeChanged(activity.isInPictureInPictureMode)
    val listener = Consumer<PictureInPictureModeChangedInfo> {
      pip.onPipModeChanged(it.isInPictureInPictureMode)
    }
    activity.addOnPictureInPictureModeChangedListener(listener)
    onDispose { activity.removeOnPictureInPictureModeChangedListener(listener) }
  }

  DisposableEffect(pip) {
    // Android 12+ uses setAutoEnterEnabled; before that the activity has to ask for PiP itself.
    val leave = Runnable {
      if (config.enterOnUserLeave && android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) pip.enter()
    }
    activity.addOnUserLeaveHintListener(leave)
    onDispose { activity.removeOnUserLeaveHintListener(leave) }
  }

  DisposableEffect(pip) {
    val receiver = object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ReelixPip.ACTION_TOGGLE) pip.togglePlayback()
      }
    }
    ContextCompat.registerReceiver(
      activity, receiver, IntentFilter(ReelixPip.ACTION_TOGGLE), ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    onDispose { activity.unregisterReceiver(receiver) }
  }
  return pip
}

/**
 * Wraps your screen. In PiP mode the playing video is shown over it, filling the small window,
 * and takes the same player over without interruption (it is a higher layer for the same key).
 * Your content stays composed underneath, so its scroll position survives.
 */
@Composable
fun ReelixPipHost(
  reelix: Reelix,
  pip: ReelixPip,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(modifier) {
    content()
    val source = pip.current
    if (pip.isInPip && source != null) {
      ReelixVideo(
        reelix = reelix,
        videoKey = source.key,
        mediaItem = source.mediaItem,
        modifier = Modifier.fillMaxSize(),
        loop = source.loop,
        visibilityThreshold = 0.5f,
        layer = PIP_LAYER,
        overlay = { state -> PipPlayingSync(pip, state) },
      )
    }
  }
}

@Composable
private fun PipPlayingSync(pip: ReelixPip, state: ReelixVideoState) {
  LaunchedEffect(state.isPlaying) {
    pip.isPipPlaying = state.isPlaying
    pip.applyParams()
  }
}

/**
 * Put this in the `overlay` of every [ReelixVideo] that may enter PiP. It reports the video as the
 * PiP source while it is playing, and takes it back when it stops or scrolls away.
 */
@Composable
fun ReelixPipSource(
  pip: ReelixPip,
  state: ReelixVideoState,
  mediaItem: MediaItem,
  loop: Boolean = true,
) {
  val active = state.isBound && state.isPlaying
  val ratio = state.videoAspectRatio
  DisposableEffect(state, active, ratio, mediaItem) {
    if (active) {
      pip.report(state, PipSource(state.key, mediaItem, if (ratio > 0f) ratio else 16f / 9f, loop))
    }
    onDispose { pip.clear(state) }
  }
}
