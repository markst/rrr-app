package app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import app.common.LoadingState
import app.model.OnDemandItem
import app.player.RadioPlayer
import app.repository.OndemandRepository
import app.ui.DurationState
import app.ui.EpisodeItemState
import app.ui.EpisodeItemType
import app.ui.EpisodeModuleState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlin.time.DurationUnit
import kotlin.time.toDuration

interface OnDemandShowsState {
    val modules: LoadingState<List<EpisodeModuleState>>
}

interface OnDemandNavigation {
    fun navigateToDetails(item: OnDemandItem)
}

class OndemandViewModel(
    state: OnDemandShowsState
) : ViewModel(), OnDemandShowsState by state


class OnDemandNavigationImpl(
    private val navController: NavController
) : OnDemandNavigation {
    override fun navigateToDetails(item: OnDemandItem) {
        val route = "detail/${item.id}"
        navController.navigate(route)
    }
}

class OnDemandShowsStateImpl(
    private val repository: OndemandRepository,
    private val coroutineScope: CoroutineScope,
    private val navigation: OnDemandNavigation,
    private val mediaPlayer: RadioPlayer
) : OnDemandShowsState {

    override var modules: LoadingState<List<EpisodeModuleState>> by mutableStateOf(LoadingState.Loading)
        private set

    init {
        fetchOnDemandModules()
    }

    private fun fetchOnDemandModules() {
        coroutineScope.launch {
            modules = try {
                // TODO: Dynamically update the state as each page is fetched
                val ondemandPage0 = repository.fetchOndemandItems(page = 1)
                val ondemandPage1 = repository.fetchOndemandItems(page = 2)

                if (ondemandPage0 != null && ondemandPage1 != null) {
                    val states = listOf(ondemandPage0, ondemandPage1).mapIndexed { index, ondemand ->
                        EpisodeModuleState(
                            identifier = "item_${index}.id", // Differentiate between page 0 and 1
                            title = "On Demand Page ${index}",
                            episodeItemType = EpisodeItemType.Standard,
                            items = ondemand.items.map {
                                EpisodeItemStateImpl(
                                    title = it.playerItem?.data?.title ?: "no title",
                                    imageUri = it.previewImageUrl ?: it.playerItem?.data?.image?.path,
                                    programTitle = it.playerItem?.data?.subtitle ?: "no title",
                                    duration = flowOf(DurationState.Total(65.toDuration(unit = DurationUnit.SECONDS))),
                                    hasBeenPlayed = flowOf(false),
                                    onClick = {
                                        // For demo purposes:
                                        if (index == 0) {
                                            onSelectedItem(it)
                                        } else {
                                            onPlayItem(it)
                                        }
                                    }
                                )
                            }
                        )
                    }

                    LoadingState.Loaded(states)
                } else {
                    LoadingState.Error(Exception("Failed to fetch on-demand items"))
                }
            } catch (e: Exception) {
                LoadingState.Error(e)
            }
        }
    }

    fun onSelectedItem(item: OnDemandItem) {
        navigation.navigateToDetails(item)
    }

    fun onPlayItem(item: OnDemandItem) {
        coroutineScope.launch {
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
        coroutineScope.launch {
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

data class EpisodeItemStateImpl(
    override val title: String,
    override val imageUri: String?,
    override val programTitle: String,
    override val duration: Flow<DurationState>,
    override val hasBeenPlayed: Flow<Boolean>,
    override val onClick: () -> Unit
) : EpisodeItemState