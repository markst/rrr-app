package app.viewmodel

import androidx.lifecycle.ViewModel
import app.navigation.DetailDestination
import app.player.MediaPlayerItemItem
import app.player.RadioPlayer
import app.repository.OndemandRepository
import dev.markturnip.radioplayer.PlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

interface DetailScreenState {
    val title: String
    val subtitle: String?
    val imageUrl: String?
    val typeLabel: String?
    val displayColor: String?
    val duration: Float?
    val playbackState: StateFlow<PlaybackState>
    fun onPlayClick()
}

class DetailScreenStateImpl(
    private val destination: DetailDestination,
    private val repository: OndemandRepository,
    private val mediaPlayer: RadioPlayer,
    private val coroutineScope: CoroutineScope
) : DetailScreenState {

    override val title: String get() = destination.title
    override val subtitle: String? get() = destination.subtitle
    override val imageUrl: String? get() = destination.imageUrl
    override val typeLabel: String? get() = destination.typeLabel
    override val displayColor: String? get() = destination.displayColor
    override val duration: Float? get() = destination.duration

    private val isCurrentMediaItem: StateFlow<Boolean> =
        mediaPlayer.currentMediaItem.map { currentItem ->
            currentItem is MediaPlayerItemItem &&
                    (currentItem as MediaPlayerItemItem).id == destination.itemId.toString()
        }.stateIn(
            scope = coroutineScope,
            started = kotlinx.coroutines.flow.SharingStarted.Lazily,
            initialValue = false
        )

    override val playbackState: StateFlow<PlaybackState> = combine(
        isCurrentMediaItem,
        mediaPlayer.playbackState
    ) { isCurrent, playbackState ->
        if (isCurrent) playbackState else PlaybackState.STOPPED
    }.stateIn(
        scope = coroutineScope,
        started = kotlinx.coroutines.flow.SharingStarted.Lazily,
        initialValue = PlaybackState.STOPPED
    )

    override fun onPlayClick() {
        coroutineScope.launch {
            try {
                val clipUrl = repository.getClip(
                    audioFilePath = destination.audioFilePath,
                    timestamp = destination.timestamp
                )
                if (clipUrl != null) {
                    val detailsUrl = destination.path?.let { "https://www.rrr.org.au$it" }
                    val mediaItem = MediaPlayerItemItem(
                        id = destination.itemId.toString(),
                        title = destination.title,
                        artist = destination.subtitle,
                        url = clipUrl,
                        artworkUrl = destination.imageUrl,
                        detailsUrl = detailsUrl
                    )
                    mediaPlayer.playItem(mediaItem)
                }
            } catch (e: Exception) {
                println("Error playing clip: ${e.message}")
            }
        }
    }
}

class DetailViewModel(
    private val repository: OndemandRepository,
    private val mediaPlayer: RadioPlayer,
    private val coroutineScope: CoroutineScope
) : ViewModel() {

    fun createDetailState(destination: DetailDestination): DetailScreenState {
        return DetailScreenStateImpl(
            destination = destination,
            repository = repository,
            mediaPlayer = mediaPlayer,
            coroutineScope = coroutineScope
        )
    }
}
