package ir.mehdisekoba.sample.ui.external


import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import ir.mehdisekoba.reelix.player.external.ExternalHost
import ir.mehdisekoba.reelix.player.external.ReelixExternalPlayer

class SampleExternalPlayer(
    context: Context
) : ReelixExternalPlayer {

    private val player = ExoPlayer.Builder(
        context.applicationContext
    ).build()

    private var host: ExternalHost? = null

    init {
        player.addListener(
            object : Player.Listener {

                override fun onIsPlayingChanged(
                    isPlaying: Boolean
                ) {
                    host?.reportExternal(
                        isPlaying = isPlaying,
                        isBuffering = player.playbackState ==
                                Player.STATE_BUFFERING
                    )
                }

                override fun onPlaybackStateChanged(
                    playbackState: Int
                ) {
                    host?.reportExternal(
                        isBuffering = playbackState ==
                                Player.STATE_BUFFERING,
                        firstFrame = playbackState ==
                                Player.STATE_READY &&
                                player.videoSize.width > 0,
                        aspectRatio = if (
                            player.videoSize.height > 0
                        ) {
                            player.videoSize.width.toFloat() /
                                    player.videoSize.height
                        } else {
                            null
                        }
                    )
                }
            }
        )
    }

    override fun prepare(
        media: Any,
        startPositionMs: Long
    ) {
        player.setMediaItem(
            media as MediaItem,
            startPositionMs.coerceAtLeast(0L)
        )

        player.prepare()
    }

    override fun setPlaying(
        playing: Boolean
    ) {
        player.playWhenReady = playing
    }

    override fun setOptions(
        loop: Boolean,
        volume: Float
    ) {
        player.repeatMode = if (loop) {
            Player.REPEAT_MODE_ONE
        } else {
            Player.REPEAT_MODE_OFF
        }

        player.volume = volume
    }

    override fun seekTo(
        positionMs: Long
    ) {
        player.seekTo(positionMs)
    }

    override fun currentPositionMs(): Long? {
        return if (
            player.playbackState == Player.STATE_ENDED
        ) {
            null
        } else {
            player.currentPosition
        }
    }

    override fun onBound(
        host: ExternalHost?
    ) {
        this.host = host
    }

    override fun onDeactivated() {
        player.release()
        host = null
    }

    fun attach(view: PlayerView) {
        view.player = player
    }
}