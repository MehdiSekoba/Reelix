@file:androidx.annotation.OptIn(
    androidx.media3.common.util.UnstableApi::class
)

package ir.mehdisekoba.sample.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ir.mehdisekoba.reelix.config.ReelixConfig
import ir.mehdisekoba.reelix.config.ReelixPlayerConfig
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategies
import ir.mehdisekoba.reelix.ext.pip.ReelixPipConfig
import ir.mehdisekoba.reelix.ext.pip.ReelixPipHost
import ir.mehdisekoba.reelix.ext.pip.rememberReelixPip
import ir.mehdisekoba.reelix.ui.ReelixFullscreenDialog
import ir.mehdisekoba.reelix.ui.rememberReelix
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.ui.ads.AdsScreen
import ir.mehdisekoba.sample.ui.buckets.BucketScreen
import ir.mehdisekoba.sample.ui.callbacks.CallbackScreen
import ir.mehdisekoba.sample.ui.explore.ExploreScreen
import ir.mehdisekoba.sample.ui.external.ExternalPlayerScreen
import ir.mehdisekoba.sample.ui.feed.FeedScreen
import ir.mehdisekoba.sample.ui.home.HomeScreen
import ir.mehdisekoba.sample.ui.pip.PipScreen
import ir.mehdisekoba.sample.ui.player.PlayerConfigScreen
import ir.mehdisekoba.sample.ui.strategy.StrategyScreen


private val reelixConfig = ReelixConfig(
    maxPlayers = 6,
    maxPlaying = 4,
    startMuted = true,
    strategy = PlaybackStrategies.ClosestToCenter,
    player = ReelixPlayerConfig(
        cacheBytes = 128L * 1024L * 1024L,
        handleAudioBecomingNoisy = true
    )
)
@Composable
fun ReelixSampleApp() {

    val reelix = rememberReelix(reelixConfig)

    val pip = rememberReelixPip(
        reelix,
        ReelixPipConfig()
    )

    var page by remember {
        mutableStateOf(DemoPage.HOME)
    }

    var fullscreen by remember {
        mutableStateOf<ReelixClip?>(null)
    }

    var fullscreenVideoKey by remember {
        mutableStateOf<Any?>(null)
    }

    MaterialTheme(colorScheme = lightColorScheme()) {

        ReelixPipHost(
            reelix = reelix,
            pip = pip,
            modifier = Modifier.fillMaxSize()
        ) {

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(page.title)
                        },
                        navigationIcon = {
                            if (page != DemoPage.HOME) {
                                TextButton(
                                    onClick = {
                                        page = DemoPage.HOME
                                    }
                                ) {
                                    Text("← Home")
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            ) { padding ->

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {

                    when (page) {

                        DemoPage.HOME -> {
                            HomeScreen(
                                onOpen = {
                                    page = it
                                }
                            )
                        }

                        DemoPage.FEED -> {
                            FeedScreen(
                                reelix = reelix,
                                pip = pip,
                                strategy = PlaybackStrategies.ClosestToCenter,
                                onFullscreen = { clip ->
                                    fullscreen = clip
                                    fullscreenVideoKey = clip.id
                                }
                            )
                        }

                        DemoPage.EXPLORE -> {
                            ExploreScreen(
                                reelix = reelix,

                            )
                        }

                        DemoPage.STRATEGY -> {
                            StrategyScreen(
                                reelix = reelix,
                                pip = pip,
                                onFullscreen = { clip ->
                                    fullscreen = clip
                                    fullscreenVideoKey = clip.id
                                }
                            )
                        }

                        DemoPage.BUCKETS -> {
                            BucketScreen(
                                reelix = reelix,
                                pip = pip,
                                onFullscreen = { clip ->
                                    fullscreen = clip
                                    fullscreenVideoKey = clip.id
                                }
                            )
                        }

                        DemoPage.PLAYER -> {
                            PlayerConfigScreen()
                        }

                        DemoPage.PIP -> {
                            PipScreen(
                                reelix = reelix,
                                pip = pip,
                                onFullscreen = { clip ->
                                    fullscreen = clip
                                    fullscreenVideoKey = clip.id
                                }
                            )
                        }

                        DemoPage.ADS -> {
                            AdsScreen()
                        }

                        DemoPage.CALLBACKS -> {
                            CallbackScreen(
                                reelix = reelix,
                                pip = pip,
                                onFullscreen = { clip ->
                                    fullscreen = clip
                                    fullscreenVideoKey = clip.id
                                }
                            )
                        }

                        DemoPage.EXTERNAL -> {
                            ExternalPlayerScreen(reelix)
                        }
                    }
                }
            }
        }

        fullscreen?.let { clip ->

            ReelixFullscreenDialog(
                reelix = reelix,
                videoKey = fullscreenVideoKey ?: clip.id,
                mediaItem = clip.mediaItem,
                onDismiss = {
                    fullscreen = null
                    fullscreenVideoKey = null
                }
            )
        }
    }
}