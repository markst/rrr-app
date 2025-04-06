package app.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

// import app.player.MediaPlayerItem
// import app.player.PlatformMediaPlayer
// import app.player.PlaybackState

import dev.markturnip.radioplayer.MediaPlayerItem
import dev.markturnip.radioplayer.PlatformMediaPlayer
import dev.markturnip.radioplayer.PlaybackState

import io.ktor.http.Url
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

// Prefer not to be a viewmodel?

class RadioPlayer : ViewModel(), KoinComponent {
    private val mediaPlayer: PlatformMediaPlayer by inject()

    private val _playbackState = MutableStateFlow(PlaybackState.STOPPED)
    val playbackState: StateFlow<PlaybackState> get() = _playbackState

    init {
        subscribeToPlaybackState()
    }

    private fun subscribeToPlaybackState() {
        viewModelScope.launch {
            mediaPlayer.subscribeProgress { progress ->
                val elapsed = progress.elapsed
                val duration = progress.duration
                println("elapsed: $elapsed - duration: $duration")
            }

            mediaPlayer.subscribeState { state ->
                println("new state: $state")
                _playbackState.value = state
            }
        }
    }

    fun play() {
        mediaPlayer.play()
    }

    fun pause() {
        mediaPlayer.pause()
    }

    fun skip(seconds: Int) {
        mediaPlayer.skip(seconds.toDouble())
    }

    fun seekTo(seconds: Int) {
        mediaPlayer.seekWithPosition(seconds.toDouble())
    }

    fun playItem(url: String) {
        playItem(MediaPlayerItemItem(url))
    }

    fun playItem(mediaPlayerItem: MediaPlayerItem) {
        mediaPlayer.playItem(mediaPlayerItem)
    }

    // val durationInSeconds: Int? get() = mediaPlayer.duration
    // val progressInSeconds: Int? get() = mediaPlayer.progress
}

class MediaPlayerItemItem(urlString: String) : MediaPlayerItem {
    override val title: String = "rrr"
    override val artist: String? = null
    override val url: String = urlString
    override val isLive: Boolean = true
    override val artworkUrl: String? = null
}
