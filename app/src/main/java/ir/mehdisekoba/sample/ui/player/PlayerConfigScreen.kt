package ir.mehdisekoba.sample.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PlayerConfigScreen() {
    val rows = listOf(
        "maxPlayers" to "3 pooled players; limits decoder pressure and neighbour preloading.",
        "maxPlaying" to "1 simultaneous playback globally.",
        "startMuted" to "true; each video starts muted.",
        "strategy" to "ClosestToCenter; the default global candidate ranking.",
        "cacheBytes" to "128 MiB LRU disk cache shared by the player pool.",
        "handleAudioBecomingNoisy" to "true; pause when audio output becomes noisy.",
        "mediaSourceFactory" to "Default Media3 source factory, allowing Reelix cache integration.",
        "trackSelectionParameters" to "Can customize maximum video size, language and other Media3 track preferences.",
        "playerFactory" to "Optional complete ExoPlayer factory; overrides ReelixPlayerConfig.",
        "onPlayerReleased" to "Release external resources such as IMA loaders when a pooled player is destroyed."
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "This sample uses the following real ReelixConfig / ReelixPlayerConfig values.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(rows) { [key, value] ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = key,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(value)
                }
            }
        }

        item {
            Text(
                text = "Important: ReelixConfig is read when rememberReelix creates its ViewModel. " +
                        "Changing these values later does not rebuild the existing engine.",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}