package app.ui.episode

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

interface EpisodeItemState {
    val title: String
    val imageUri: String?
    val programTitle: String
    val type: String?
    val duration: Flow<DurationState>
    val hasBeenPlayed: Flow<Boolean>
    val onClick: () -> Unit
}

sealed class DurationState {
    data class Total(val duration: Duration?) : DurationState()
}

enum class EpisodeItemType {
    Standard, Rich
}

@Immutable
data class EpisodeModuleState(
    val identifier: String,
    val title: String,
    val episodeItemType: EpisodeItemType,
    val items: List<EpisodeItemState>
) : FeedModuleState

sealed interface FeedModuleState
