package ir.mehdisekoba.sample.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategy
import ir.mehdisekoba.reelix.ext.pip.ReelixPip
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.bucket.ReelixBucket
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.data.ReelixClips

@Composable
fun FeedScreen(
    reelix: Reelix,
    pip: ReelixPip,
    strategy: PlaybackStrategy,
    onFullscreen: (ReelixClip) -> Unit,
    header: (@Composable () -> Unit)? = null,
) {
    ReelixBucket(
        reelix = reelix,
        strategy = strategy,
        maxPlaying = 1,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 12.dp,
                top = 12.dp,
                end = 12.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // This introduction is part of the list, so it scrolls away with the content.
            item(key = "feed-introduction") {
                if (header != null) {
                    header()
                } else {
                    Text(
                        text = "Autoplay feed",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Playback starts when a video reaches 65% visibility. Only one feed item plays at a time.",
                        modifier = Modifier.padding(top = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            items(
                items = ReelixClips.all,
                key = { it.id },
                contentType = { "video-card" },
            ) { clip ->
                ReelixClipCard(
                    reelix = reelix,
                    pip = pip,
                    clip = clip,
                    onFullscreen = onFullscreen,
                )
            }
        }
    }
}
