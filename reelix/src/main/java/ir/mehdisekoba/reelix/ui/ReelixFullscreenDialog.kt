package ir.mehdisekoba.reelix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import ir.mehdisekoba.reelix.runtime.Reelix

/** Seamless fullscreen: use the same [videoKey] as the inline video. */
@Composable
fun ReelixFullscreenDialog(
  reelix: Reelix,
  videoKey: Any,
  mediaItem: MediaItem,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    ReelixVideo(
      reelix = reelix,
      videoKey = videoKey,
      mediaItem = mediaItem,
      modifier = Modifier.fillMaxSize().background(Color.Black),
      layer = 1,
    )
  }
}
