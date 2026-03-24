package app.ui.player

import androidx.lifecycle.ViewModel
import app.player.RadioPlayer
import dev.markturnip.radioplayer.PlaybackState
import kotlinx.coroutines.flow.StateFlow

interface PlayerViewState {
    val playbackState: StateFlow<PlaybackState>
    val progress: StateFlow<Double>
    val duration: StateFlow<Double>
    val progressPercentage: StateFlow<Float>
    val title: String
    val artist: String
    val artworkUrl: String?
    val detailsUrl: String?
    val isLive: Boolean
    fun onPlayPauseClick()
    fun onSeekBackward()
    fun onSeekForward()
    fun onSeek(position: Float)
    fun onOpenDetails()
}

class PlayerViewStateImpl(
    private val radioPlayer: RadioPlayer,
    private val onOpenDetailsCallback: ((String) -> Unit)? = null
) : PlayerViewState {
    override val playbackState: StateFlow<PlaybackState> = radioPlayer.playbackState
    override val progress: StateFlow<Double> = radioPlayer.progress
    override val duration: StateFlow<Double> = radioPlayer.duration
    override val progressPercentage: StateFlow<Float> = radioPlayer.progressPercentage
    override val title: String get() = radioPlayer.title
    override val artist: String get() = radioPlayer.artist
    override val artworkUrl: String? get() = radioPlayer.artworkUrl
    override val detailsUrl: String? get() = radioPlayer.detailsUrl
    override val isLive: Boolean get() = radioPlayer.isLive

    override fun onPlayPauseClick() {
        when (playbackState.value) {
            PlaybackState.PLAYING -> radioPlayer.pause()
            PlaybackState.PAUSED, PlaybackState.STOPPED -> radioPlayer.play()
            PlaybackState.BUFFERING -> { /* No action during buffering */
            }

            else -> { /* Handle any other states */
            }
        }
    }

    override fun onSeekBackward() {
        radioPlayer.skip(-10)
    }

    override fun onSeekForward() {
        radioPlayer.skip(10)
    }

    override fun onSeek(position: Float) {
        val seconds = (position * duration.value).toInt()
        radioPlayer.seekTo(seconds)
    }

    override fun onOpenDetails() {
        detailsUrl?.let { url ->
            onOpenDetailsCallback?.invoke(url) ?: println("Opening details: $url")
        }
    }
}

class PlayerViewModel(
    state: PlayerViewState
) : ViewModel(), PlayerViewState by state
