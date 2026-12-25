package ir.mehdisekoba.sample.ui.feed


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.ext.pip.ReelixPip
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.ReelixVideo
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.data.ReelixClips
import ir.mehdisekoba.sample.ui.components.ClipPoster

@Composable
fun ReelixClipCard(
    reelix: Reelix,
    pip: ReelixPip,
    clip: ReelixClip,
    onFullscreen: (ReelixClip) -> Unit,
    strategyLabel: String = "Autoplay · 65%"
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = clip.title,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = strategyLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 12f)
                    .background(Color.Black)
            ) {
                ReelixVideo(
                    reelix = reelix,
                    videoKey = clip.id,
                    mediaItem = clip.mediaItem,
                    modifier = Modifier.fillMaxSize(),
                    autoPlay = true,
                    loop = true,
                    visibilityThreshold = 0.65f,
                    contentScale = ContentScale.Crop,
                    playDelayMs = if (
                        clip.id == ReelixClips.all.first().id
                    ) {
                        350L
                    } else {
                        0L
                    },
                    poster = {
                        ClipPoster(
                            clip = clip,
                            modifier = Modifier.fillMaxSize()
                        )
                    },
                    overlay = { state ->
                        ClipOverlay(
                            reelix = reelix,
                            state = state,
                            pip = pip,
                            clip = clip,
                            onFullscreen = onFullscreen
                        )
                    }
                )
            }

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = clip.title,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

            }
        }
    }
}