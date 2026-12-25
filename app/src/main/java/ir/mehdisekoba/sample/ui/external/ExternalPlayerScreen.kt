package ir.mehdisekoba.sample.ui.external


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategies
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.bucket.ReelixBucket
import ir.mehdisekoba.reelix.ui.external.ReelixExternalVideo
import ir.mehdisekoba.sample.data.ReelixClips

@Composable
fun ExternalPlayerScreen(
    reelix: Reelix
) {
    val context = LocalContext.current
    val clip = ReelixClips.all[8]

    val external = remember(context) {
        SampleExternalPlayer(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "External player integration",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "This example wraps a separately created Media3 ExoPlayer " +
                    "behind ReelixExternalPlayer. Reelix still decides when it is " +
                    "eligible and should play; the adapter reports state back to the host.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ReelixBucket(
            reelix = reelix,
            strategy = PlaybackStrategies.ClosestToCenter,
            maxPlaying = 1
        ) {
            ReelixExternalVideo(
                reelix = reelix,
                videoKey = "external-${clip.id}",
                media = clip.mediaItem,
                player = external,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                visibilityThreshold = 0.4f,
                content = { state ->
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).also(external::attach)
                        },
                        update = {
                            external.attach(it)
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(
                                androidx.compose.ui.Alignment.Center
                            )
                        )
                    }
                }
            )
        }

        Text(
            text = "This is an adapter example, not a second ReelixVideo. " +
                    "It demonstrates the public external-player contract.",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}