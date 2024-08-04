package app.viewmodel

import app.player.RadioPlayer
import app.model.OnDemandItem
import app.repository.OndemandRepository
import app.ui.DurationState
import app.ui.EpisodeItemState
import app.ui.EpisodeItemType
import app.ui.EpisodeModuleState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.hoc081098.kmp.viewmodel.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlin.time.DurationUnit
import kotlin.time.toDuration

class OndemandViewModel(
    private val repository: OndemandRepository,
    private val mediaPlayer: RadioPlayer
) : ViewModel() {
    // private val viewModelScope = CoroutineScope(Dispatchers.Main)
    // private val job = SupervisorJob()
    // private val viewModelScope = CoroutineScope(Dispatchers.Main + job)

    private val _items = MutableStateFlow<List<OnDemandItem>>(emptyList())
    private val _state = Channel<EpisodeModuleState>()

    val items: StateFlow<List<OnDemandItem>> = _items
    val state: Flow<EpisodeModuleState> = _state.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                val response = repository.fetchOndemandItems()
                _items.value = response?.items ?: emptyList()

                val state = response?.items?.map {
                    it.playerItem?.data?.let { it1 ->
                        EpisodeItemState(
                            title = it1.title,
                            imageUri = it.playerItem.data.image?.path,
                            programTitle = it.playerItem.data.subtitle,
                            duration = flowOf(DurationState.Total(65.toDuration(unit = DurationUnit.SECONDS))),
                            hasBeenPlayed = flowOf(false),
                            onClick =  { print("Clicked on item ${it.id}") }
                        )
                    }
                }?.let {
                    EpisodeModuleState(
                        identifier = "1",
                        title = "On Demand",
                        episodeItemType = EpisodeItemType.Standard,
                        items = it.mapNotNull { it } ?: emptyList()
                    )
                }?.let {
                    _state.send(it)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun tappedItem(item: OnDemandItem) {
        viewModelScope.launch {
            val clipUrl = repository.getClip(item)
            if (clipUrl != null) {
                // Update UI or state with the clip URL
                println("Clip URL: $clipUrl")
                mediaPlayer.playItem(clipUrl)
            } else {
                println("Failed to get clip URL")
            }
        }
    }

    fun playLive() {
        viewModelScope.launch {
            val stream = "https://mediaserviceslive.akamaized.net/hls/live/2038308/triplejnsw/index.m3u8"
            // val stream = "https://as-hls-ww-live.akamaized.net/pool_904/live/ww/bbc_radio_scotland_fm/bbc_radio_scotland_fm.isml/bbc_radio_scotland_fm-audio%3d96000.norewind.m3u8"
            // val stream = "https://as-hls-ww-live.akamaized.net/pool_904/live/ww/bbc_radio_suffolk/bbc_radio_suffolk.isml/bbc_radio_suffolk-audio%3d96000.norewind.m3u8"
            mediaPlayer.playItem(stream)
        }
    }

//    override fun onDestroy() {
//        viewModelScope.cancel()
//    }
}
