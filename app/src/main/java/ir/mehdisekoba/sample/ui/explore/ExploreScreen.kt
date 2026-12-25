package ir.mehdisekoba.sample.ui.explore

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategies
import ir.mehdisekoba.reelix.runtime.Reelix
import ir.mehdisekoba.reelix.ui.bucket.ReelixBucket
import ir.mehdisekoba.sample.data.ReelixClip
import ir.mehdisekoba.sample.data.ReelixClips

private val GridGap = 2.dp

private sealed interface ExploreBlock {
    data class Row(val clips: List<ReelixClip>) : ExploreBlock
    data class Mosaic(
        val large: ReelixClip,
        val upper: ReelixClip,
        val lower: ReelixClip,
        val largeOnStart: Boolean,
    ) : ExploreBlock
}

private fun createBlocks(clips: List<ReelixClip>): List<ExploreBlock> = buildList {
    var index = 0
    var blockIndex = 0
    while (index < clips.size) {
        if (blockIndex % 2 == 0 && clips.size - index >= 3) {
            add(
                ExploreBlock.Mosaic(
                    large = clips[index],
                    upper = clips[index + 1],
                    lower = clips[index + 2],
                    largeOnStart = blockIndex % 4 == 0,
                ),
            )
            index += 3
        } else {
            val end = minOf(index + 3, clips.size)
            add(ExploreBlock.Row(clips.subList(index, end)))
            index = end
        }
        blockIndex++
    }
}

@Composable
fun ExploreScreen(reelix: Reelix) {
    var query by rememberSaveable { mutableStateOf("") }
    var viewerIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    val visibleClips = ReelixClips.all.filter { clip ->
        query.isBlank() || clip.title.contains(query, ignoreCase = true)
    }
    val blocks = createBlocks(visibleClips)

    BackHandler(enabled = viewerIndex != null) {
        viewerIndex = null
    }

    Box(Modifier.fillMaxSize()) {
        if (viewerIndex == null) {
            ReelixBucket(
                reelix = reelix,
                strategy = PlaybackStrategies.All,
                maxPlaying = 4,
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(GridGap),
                ) {
                    // Search is deliberately inside the scrolling content, not pinned above it.
                    item(key = "explore-search") {
                        Column {
                            ExploreSearchBar(
                                query = query,
                                onQueryChange = { query = it },
                            )
                        }
                    }

                    items(
                        items = blocks,
                        key = { block ->
                            when (block) {
                                is ExploreBlock.Row -> "row-${block.clips.first().id}"
                                is ExploreBlock.Mosaic -> "mosaic-${block.large.id}"
                            }
                        },
                    ) { block ->
                        when (block) {
                            is ExploreBlock.Row -> RowBlock(reelix, block) { clip ->
                                viewerIndex = visibleClips.indexOf(clip)
                            }
                            is ExploreBlock.Mosaic -> MosaicBlock(reelix, block) { clip ->
                                viewerIndex = visibleClips.indexOf(clip)
                            }
                        }
                    }
                }
            }
        } else {
            // The grid is removed while the viewer is open, avoiding duplicate playback hosts.
            ExploreVideoScreen(
                reelix = reelix,
                clips = visibleClips,
                startIndex = viewerIndex!!.coerceIn(visibleClips.indices),
                onBack = { viewerIndex = null },
            )
        }
    }
}

@Composable
private fun RowBlock(
    reelix: Reelix,
    block: ExploreBlock.Row,
    onOpen: (ReelixClip) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GridGap),
    ) {
        block.clips.forEach { clip ->
            ExploreTile(
                reelix = reelix,
                clip = clip,
                modifier = Modifier.weight(1f).aspectRatio(1f),
                onClick = { onOpen(clip) },
            )
        }
        repeat(3 - block.clips.size) {
            Box(Modifier.weight(1f).aspectRatio(1f))
        }
    }
}

@Composable
private fun MosaicBlock(
    reelix: Reelix,
    block: ExploreBlock.Mosaic,
    onOpen: (ReelixClip) -> Unit,
) {
    @Composable
    fun RowScope.LargeTile() {
        ExploreTile(
            reelix = reelix,
            clip = block.large,
            modifier = Modifier.weight(2f).fillMaxHeight(),
            onClick = { onOpen(block.large) },
        )
    }

    @Composable
    fun RowScope.SmallTiles() {
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(GridGap),
        ) {
            ExploreTile(
                reelix = reelix,
                clip = block.upper,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onClick = { onOpen(block.upper) },
            )
            ExploreTile(
                reelix = reelix,
                clip = block.lower,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                onClick = { onOpen(block.lower) },
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().aspectRatio(1.5f),
        horizontalArrangement = Arrangement.spacedBy(GridGap),
    ) {
        if (block.largeOnStart) {
            LargeTile()
            SmallTiles()
        } else {
            SmallTiles()
            LargeTile()
        }
    }
}
