package ir.mehdisekoba.sample.ui.buckets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategies
import ir.mehdisekoba.reelix.ext.pip.ReelixPip
import ir.mehdisekoba.reelix.ext.pip.ReelixPipSource
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.ReelixVideo
import ir.mehdisekoba.reelix.ui.bucket.ReelixBucket
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.data.ReelixClips
import ir.mehdisekoba.sample.ui.components.ClipControls
import ir.mehdisekoba.sample.ui.components.ClipPoster

@Composable
fun BucketScreen(
    reelix: Reelix,
    pip: ReelixPip,
    onFullscreen: (ReelixClip) -> Unit,
) {
    var locked by remember { mutableStateOf(false) }
    val sections = listOf(
        "Videos 01–05" to ReelixClips.all.take(5),
        "Videos 06–10" to ReelixClips.all.drop(5).take(5),
        "Videos 11–14" to ReelixClips.all.drop(10),
    )

    ReelixBucket(
        reelix = reelix,
        strategy = PlaybackStrategies.ClosestToCenter,
        maxPlaying = 1,
        locked = locked,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "bucket-introduction") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Vertical parent bucket",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Nested horizontal buckets; global maxPlaying = 1",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilterChip(
                        selected = locked,
                        onClick = { locked = !locked },
                        label = { Text(if (locked) "Locked" else "Lock bucket") },
                    )
                }
            }

            items(sections, key = { it.first }) { [title, clips] ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    ReelixBucket(
                        reelix = reelix,
                        strategy = PlaybackStrategies.MostVisible,
                        maxPlaying = 1,
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(clips, key = { it.id }) { clip ->
                                Card(modifier = Modifier.width(250.dp)) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(16f / 10f)
                                                .background(Color.Black),
                                        ) {
                                            ReelixVideo(
                                                reelix = reelix,
                                                videoKey = clip.id,
                                                mediaItem = clip.mediaItem,
                                                modifier = Modifier.fillMaxSize(),
                                                visibilityThreshold = 0.6f,
                                                contentScale = ContentScale.Crop,
                                                poster = {
                                                    ClipPoster(
                                                        clip = clip,
                                                        modifier = Modifier.fillMaxSize(),
                                                    )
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
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = clip.title,
                                                modifier = Modifier.weight(1f),
                                            )
                                            IconButton(onClick = { onFullscreen(clip) }) {
                                                Icon(
                                                    imageVector = Icons.Default.Fullscreen,
                                                    contentDescription = "Fullscreen",
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
