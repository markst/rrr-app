package app.navigation

import app.model.OnDemandItem
import app.ui.EpisodeItemState
import kotlinx.serialization.Serializable

@Serializable
object OnDemandList

@Serializable
data class DetailDestination(
    val itemId: Int,
    val title: String,
    val subtitle: String? = null,
    val imageUrl: String? = null,
    val typeLabel: String? = null,
    val displayColor: String? = null,
    val duration: Float? = null,
    val path: String? = null,
    val timestamp: String? = null,
    val audioFilePath: String? = null
)

fun OnDemandItem.toDetailDestination(): DetailDestination {
    return DetailDestination(
        itemId = this.id ?: 0,
        title = this.playerItem?.data?.title ?: "No Title",
        subtitle = this.playerItem?.data?.subtitle,
        imageUrl = this.previewImageUrl,
        typeLabel = this.typeLabel,
        displayColor = this.displayColor,
        duration = this.playerItem?.data?.duration,
        path = this.path,
        timestamp = this.playerItem?.data?.timestamp,
        audioFilePath = this.playerItem?.data?.audioFile?.path
    )
}
