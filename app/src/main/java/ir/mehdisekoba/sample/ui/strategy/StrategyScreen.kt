package ir.mehdisekoba.sample.ui.strategy

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategies
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategy
import ir.mehdisekoba.reelix.ext.pip.ReelixPip
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.ui.feed.FeedScreen

@Composable
fun StrategyScreen(
    reelix: Reelix,
    pip: ReelixPip,
    onFullscreen: (ReelixClip) -> Unit,
) {
    var selected by remember { mutableStateOf("Closest to center") }
    var expanded by remember { mutableStateOf(false) }

    val strategies: List<Pair<String, PlaybackStrategy>> = listOf(
        "Closest to center" to PlaybackStrategies.ClosestToCenter,
        "Most visible" to PlaybackStrategies.MostVisible,
        "Top most" to PlaybackStrategies.TopMost,
        "Left most" to PlaybackStrategies.LeftMost,
        "All candidates" to PlaybackStrategies.All,
    )
    val strategy = strategies.first { it.first == selected }.second

    FeedScreen(
        reelix = reelix,
        pip = pip,
        strategy = strategy,
        onFullscreen = onFullscreen,
        header = {
            Column {
                Text(
                    text = "Playback strategy",
                    style = MaterialTheme.typography.titleLarge,
                )
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text(selected)
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    strategies.forEach { [name, _] ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selected = name
                                expanded = false
                            },
                        )
                    }
                }
                Text(
                    text = "Scroll to compare the selected candidate rule. The global maxPlaying remains 1.",
                    modifier = Modifier.padding(top = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
    )
}
