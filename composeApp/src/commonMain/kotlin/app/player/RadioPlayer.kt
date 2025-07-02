package app.player

import dev.markturnip.radioplayer.MediaPlayerItem
import dev.markturnip.radioplayer.PlatformMediaPlayer
import dev.markturnip.radioplayer.PlaybackState
import io.ktor.http.Url
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class RadioPlayer(
    private val coroutineScope: CoroutineScope
) : KoinComponent {
    private val mediaPlayer: PlatformMediaPlayer by inject()

    private val _playbackState = MutableStateFlow(PlaybackState.STOPPED)
    val playbackState: StateFlow<PlaybackState> get() = _playbackState

    private val _currentMediaItem = MutableStateFlow<MediaPlayerItem?>(null)
    val currentMediaItem: StateFlow<MediaPlayerItem?> get() = _currentMediaItem

    private val _progress = MutableStateFlow(0.0)
    val progress: StateFlow<Double> get() = _progress

    private val _duration = MutableStateFlow(0.0)
    val duration: StateFlow<Double> get() = _duration

    // Computed property from progress and duration
    val progressPercentage: StateFlow<Float> = progress.combine(duration) { prog, dur ->
        if (dur > 0) (prog / dur).toFloat() else 0f
    }.stateIn(
        scope = coroutineScope,
        started = kotlinx.coroutines.flow.SharingStarted.Lazily,
        initialValue = 0f
    )

    // Convenience properties for UI
    val title: String get() = _currentMediaItem.value?.title ?: "RRR"
    val artist: String get() = _currentMediaItem.value?.artist ?: ""
    val artworkUrl: String? get() = _currentMediaItem.value?.artworkUrl
    val detailsUrl: String? get() = (_currentMediaItem.value as? MediaPlayerItemItem)?.detailsUrl
    val isLive: Boolean get() = _currentMediaItem.value?.isLive ?: false

    init {
        subscribeToPlaybackState()
    }

    private fun subscribeToPlaybackState() {
        coroutineScope.launch {
            mediaPlayer.subscribeProgress { progress ->
                val elapsed = progress.elapsed
                val duration = progress.duration
                _progress.value = elapsed
                _duration.value = duration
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
        playItem(MediaPlayerItemItem(title = "RRR", url = url, isLive = true, id = "live"))
    }

    fun playItem(mediaPlayerItem: MediaPlayerItem) {
        _currentMediaItem.value = mediaPlayerItem
        mediaPlayer.playItem(mediaPlayerItem)
    }
}

class MediaPlayerItemItem(
    override val id: String,
    override val title: String,
    override val artist: String? = null,
    override val url: String,
    override val isLive: Boolean = false,
    override val artworkUrl: String? = null,
    val detailsUrl: String? = null
) : MediaPlayerItem
