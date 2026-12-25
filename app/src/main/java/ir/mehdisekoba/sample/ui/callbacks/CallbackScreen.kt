package ir.mehdisekoba.sample.ui.callbacks

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.ext.pip.ReelixPip
import ir.mehdisekoba.reelix.ext.pip.ReelixPipSource
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.ReelixVideo
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.data.ReelixClips
import ir.mehdisekoba.sample.ui.components.ClipControls
import ir.mehdisekoba.sample.ui.components.ClipPoster

private const val TAG = "ReelixSample"

@Composable
fun CallbackScreen(
    reelix: Reelix,
    pip: ReelixPip,
    onFullscreen: (ReelixClip) -> Unit,
) {
    val events = remember { mutableStateListOf<String>() }
    val callback = remember {
        EventCallback { event ->
            events.add(0, "${System.currentTimeMillis() % 100000}: $event")
            if (events.size > 40) events.removeAt(events.lastIndex)
            Log.d(TAG, event)
        }
    }
    val clip = ReelixClips.all[0]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "callback-description") {
            Text(
                text = "Scroll away and return, play, pause, or wait for the clip to end. Events are also written to Logcat ($TAG).",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item(key = "callback-player") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
            ) {
                ReelixVideo(
                    reelix = reelix,
                    videoKey = clip.id,
                    mediaItem = clip.mediaItem,
                    modifier = Modifier.fillMaxSize(),
                    callback = callback,
                    visibilityThreshold = 0.1f,
                    loop = false,
                    poster = {
                        ClipPoster(clip = clip, modifier = Modifier.fillMaxSize())
                    },
                    overlay = { state ->
                        Box(Modifier.fillMaxSize()) {
                            ReelixPipSource(
                                pip = pip,
                                state = state,
                                mediaItem = clip.mediaItem,
                            )
                            ClipControls(state)
                        }
                    },
                )
            }
        }
        item(key = "callback-log-header") {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Callback event log",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )
                TextButton(onClick = { events.clear() }) {
                    Text("Clear")
                }
            }
        }
        if (events.isEmpty()) {
            item(key = "callback-empty") {
                Text(
                    text = "No events yet. Start playback to see callbacks.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(events) { event ->
                Text(text = event, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
