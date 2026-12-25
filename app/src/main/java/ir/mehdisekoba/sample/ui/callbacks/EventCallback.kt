package ir.mehdisekoba.sample.ui.callbacks


import androidx.media3.common.PlaybackException
import ir.mehdisekoba.reelix.ui.state.ReelixCallback

class EventCallback(
    private val add: (String) -> Unit
) : ReelixCallback {

    override fun onBound() {
        add("onBound")
    }

    override fun onUnbound() {
        add("onUnbound")
    }

    override fun onPlayingChanged(isPlaying: Boolean) {
        add("onPlayingChanged($isPlaying)")
    }

    override fun onFirstFrame() {
        add("onFirstFrame")
    }

    override fun onEnded() {
        add("onEnded")
    }

    override fun onError(error: PlaybackException) {
        add("onError(${error.errorCodeName})")
    }
}