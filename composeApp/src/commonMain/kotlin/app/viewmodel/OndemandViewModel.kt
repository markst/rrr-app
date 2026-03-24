package app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import app.common.LoadingState
import app.model.OnDemandItem
import app.navigation.toDetailDestination
import app.player.MediaPlayerItemItem
import app.player.RadioPlayer
import app.repository.OndemandRepository
import app.ui.episode.DurationState
import app.ui.episode.EpisodeItemState
import app.ui.episode.EpisodeItemType
import app.ui.episode.EpisodeModuleState
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

interface OnDemandShowsState {
    val modules: LoadingState<List<EpisodeModuleState>>
    val paginationState: PaginationState<Int, EpisodeItemState>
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
        navController.navigate(item.toDetailDestination())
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

    override val paginationState = PaginationState<Int, EpisodeItemState>(
        initialPageKey = 1,
        onRequestPage = { loadPage(it) }
    )

    init {
        fetchOnDemandModules()
    }

    private fun loadPage(pageKey: Int) {
        coroutineScope.launch {
            try {
                val ondemandPage = repository.fetchOndemandItems(page = pageKey)
                val pages = ondemandPage?.items?.mapNotNull {
                    it.toEpisodeItemStateImpl(
                        onClick = {
                            onSelectedItem(it)
                        }
                    )
                } ?: emptyList()

                paginationState.appendPage(
                    items = pages,
                    isLastPage = false,
                    nextPageKey = pageKey + 1
                )
            } catch (e: Exception) {
                paginationState.setError(e)
            }
        }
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
                            title = "On Demand Page $index",
                            episodeItemType = EpisodeItemType.Standard,
                            items = ondemand.items.mapIndexedNotNull { _, item ->
                                item.toEpisodeItemStateImpl(
                                    onClick = {
                                        if (index == 0) {
                                            onSelectedItem(item)
                                        } else {
                                            onPlayItem(item)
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
            item.playerItem?.data?.let { episodeItem ->
                val clipUrl = repository.getClip(episodeItem)
                if (clipUrl != null && item.id != null) {
                    // Update UI or state with the clip URL
                    println("Clip URL: $clipUrl")

                    val detailsUrl = item.path?.let { "https://www.rrr.org.au$it" }
                    val mediaItem = MediaPlayerItemItem(
                        id = item.id.toString(),
                        title = item.playerItem?.data?.title ?: "RRR",
                        artist = item.playerItem?.data?.subtitle,
                        url = clipUrl,
                        artworkUrl = item.previewImageUrl,
                        detailsUrl = detailsUrl
                    )
                    mediaPlayer.playItem(mediaItem)
                } else {
                    println("Failed to get clip URL ${item.id}")
                }
            }
        }
    }
    /*
    override fun onDestroy() {
        viewModelScope.cancel()
    }
    */
}

data class EpisodeItemStateImpl(
    override val title: String,
    override val imageUri: String?,
    override val programTitle: String,
    override val type: String?,
    override val duration: Flow<DurationState>,
    override val hasBeenPlayed: Flow<Boolean>,
    override val onClick: () -> Unit
) : EpisodeItemState

fun OnDemandItem.PlayerItem.EpisodeItem.toDuration(): Duration? {
    return duration?.toDouble()?.toDuration(unit = DurationUnit.SECONDS)
}

fun OnDemandItem.toEpisodeItemStateImpl(
    hasBeenPlayedFlow: Flow<Boolean> = flowOf(false),
    onClick: () -> Unit = {}
): EpisodeItemState? {
    val episode = this.playerItem?.data ?: return null
    return EpisodeItemStateImpl(
        title = episode.title ?: "no title",
        imageUri = episode.image?.path,
        programTitle = episode.subtitle,
        type = typeLabel,
        duration = flowOf(DurationState.Total(episode.toDuration())),
        hasBeenPlayed = hasBeenPlayedFlow,
        onClick = onClick
    )
}
