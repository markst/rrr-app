package app.viewmodel

import androidx.lifecycle.ViewModel
import app.navigation.DetailDestination
import app.player.MediaPlayerItemItem
import app.player.RadioPlayer
import app.repository.OndemandRepository
import app.model.OnDemandItem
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
    private val item: OnDemandItem,
    private val repository: OndemandRepository,
    private val mediaPlayer: RadioPlayer,
    private val coroutineScope: CoroutineScope
) : DetailScreenState {

    override val title: String
        get() = item.playerItem?.data?.title ?: "No Title"
    override val subtitle: String?
        get() = item.playerItem?.data?.subtitle
    override val imageUrl: String?
        get() = item.previewImageUrl ?: item.playerItem?.data?.image?.path
    override val typeLabel: String?
        get() = item.typeLabel
    override val displayColor: String?
        get() = item.displayColor
    override val duration: Float?
        get() = item.playerItem?.data?.duration

    private val itemId: Int get() = item.id ?: 0

    private val isCurrentMediaItem: StateFlow<Boolean> =
        mediaPlayer.currentMediaItem.map { currentItem ->
            (currentItem as? MediaPlayerItemItem)?.id == itemId.toString()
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
                val episodeItem = item.playerItem?.data
                val clipUrl = episodeItem?.let { repository.getClip(it) }
                if (clipUrl != null) {
                    val detailsUrl = item.path?.let { "https://www.rrr.org.au$it" }
                    val mediaItem = MediaPlayerItemItem(
                        id = itemId.toString(),
                        title = title,
                        artist = subtitle,
                        url = clipUrl,
                        artworkUrl = imageUrl,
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

class NotFoundDetailScreenState(
    private val destination: DetailDestination,
    private val mediaPlayer: RadioPlayer,
    private val coroutineScope: CoroutineScope
) : DetailScreenState {
    override val title: String = "Item not found"
    override val subtitle: String? = null
    override val imageUrl: String? = null
    override val typeLabel: String? = null
    override val displayColor: String? = null
    override val duration: Float? = null

    override val playbackState: StateFlow<PlaybackState> = mediaPlayer.playbackState
        .map { PlaybackState.STOPPED }
        .stateIn(
            scope = coroutineScope,
            started = kotlinx.coroutines.flow.SharingStarted.Lazily,
            initialValue = PlaybackState.STOPPED
        )

    override fun onPlayClick() { /* no-op */
    }
}

class DetailViewModel(
    private val repository: OndemandRepository,
    private val mediaPlayer: RadioPlayer,
    private val coroutineScope: CoroutineScope
) : ViewModel() {

    fun createDetailState(destination: DetailDestination): DetailScreenState {
        val item = repository.getItemById(destination.itemId)
        return if (item != null) {
            DetailScreenStateImpl(
                item = item,
                repository = repository,
                mediaPlayer = mediaPlayer,
                coroutineScope = coroutineScope
            )
        } else {
            NotFoundDetailScreenState(
                destination = destination,
                mediaPlayer = mediaPlayer,
                coroutineScope = coroutineScope
            )
        }
    }
}
