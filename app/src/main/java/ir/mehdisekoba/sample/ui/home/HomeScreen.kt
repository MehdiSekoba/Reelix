package ir.mehdisekoba.sample.ui.home


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.sample.data.ReelixClips
import ir.mehdisekoba.sample.ui.DemoPage

@Composable
fun HomeScreen(
    onOpen: (DemoPage) -> Unit
) {
    val pages = listOf(
        DemoPage.FEED,
        DemoPage.EXPLORE,
        DemoPage.STRATEGY,
        DemoPage.BUCKETS,
        DemoPage.PLAYER,
        DemoPage.PIP,
        DemoPage.ADS,
        DemoPage.CALLBACKS,
        DemoPage.EXTERNAL
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Automatic playback engine for Compose feeds",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "This sample is wired to the video records supplied with the project. " +
                        "Reelix selects eligible visible items and manages a bounded player pool.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "${ReelixClips.all.size} source clips loaded",
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(
            items = pages,
            key = { it.name }
        ) { demo ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpen(demo)
                    },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = demo.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = demo.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "Open →",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

    }
}