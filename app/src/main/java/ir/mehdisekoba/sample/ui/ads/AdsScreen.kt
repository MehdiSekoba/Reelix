package ir.mehdisekoba.sample.ui.ads


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import ir.mehdisekoba.reelix.config.ReelixConfig
import ir.mehdisekoba.reelix.ext.ads.ReelixAdOverlay
import ir.mehdisekoba.reelix.ext.ads.ReelixAds
import ir.mehdisekoba.sample.ui.components.ClipControls
import ir.mehdisekoba.reelix.ui.ReelixVideo
import ir.mehdisekoba.reelix.ui.rememberReelix
import ir.mehdisekoba.sample.data.ReelixClips

@Composable
fun AdsScreen() {
    val adsOwner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }

    DisposableEffect(adsOwner) {
        onDispose {
            adsOwner.viewModelStore.clear()
        }
    }

    CompositionLocalProvider(
        LocalViewModelStoreOwner provides adsOwner
    ) {
        AdsScreenContent()
    }
}

@Composable
private fun AdsScreenContent() {
    val adReelix = rememberReelix(
        ReelixConfig(
            maxPlayers = 1,
            maxPlaying = 1,
            playerFactory = ReelixAds::createPlayer,
            onPlayerReleased = ReelixAds::onPlayerReleased
        )
    )

    var contentUrl by remember {
        mutableStateOf(ReelixClips.all[3].videoUrl)
    }

    var adTag by remember {
        mutableStateOf("")
    }

    var start by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "IMA client-side ad insertion",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Paste a valid Google IMA VAST/VMAP ad tag URL. " +
                    "Without a real tag this feature cannot be demonstrated.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = contentUrl,
            onValueChange = {
                contentUrl = it
            },
            label = {
                Text("Content video URL")
            },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2
        )

        OutlinedTextField(
            value = adTag,
            onValueChange = {
                adTag = it
            },
            label = {
                Text("VAST / VMAP ad tag URL")
            },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        Button(
            onClick = {
                start = true
            },
            enabled = contentUrl.startsWith("http") &&
                    adTag.startsWith("http")
        ) {
            Text("Load ad-enabled player")
        }

        if (start) {
            val item = remember(contentUrl, adTag) {
                ReelixAds.mediaItem(
                    contentUrl.toUri(),
                    adTag.toUri()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                ReelixVideo(
                    reelix = adReelix,
                    videoKey = "ima-demo-${contentUrl.hashCode()}-${adTag.hashCode()}",
                    mediaItem = item,
                    modifier = Modifier.fillMaxSize(),
                    overlay = { state ->
                        Box(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            ClipControls(state)
                            ReelixAdOverlay(state)
                        }
                    }
                )
            }
        }
    }
}