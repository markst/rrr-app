package app.navigation

import Platform
import app.model.OnDemandItem
import getPlatform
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
        imageUrl = this.previewImageUrl?.let { if (getPlatform().iOS && it.length > 135) null else it }, // CMP-7180
        typeLabel = this.typeLabel,
        displayColor = this.displayColor,
        duration = this.playerItem?.data?.duration,
        path = this.path,
        timestamp = this.playerItem?.data?.timestamp,
        audioFilePath = this.playerItem?.data?.audioFile?.path
    )
}