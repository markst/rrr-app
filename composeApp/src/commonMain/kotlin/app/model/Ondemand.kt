package app.model

import kotlinx.serialization.Serializable

@Serializable
data class Ondemand(
    val items: List<OnDemandItem>
)

@Serializable
data class OnDemandItem(
    val id: Int?,
    val typeLabel: String?,
    val path: String?,
    val previewImageUrl: String?,
    val playerItem: PlayerItem?
) {
    @Serializable
    data class PlayerItem(
        val type: String?,
        val sourceId: Int?,
        val playerItemId: Int?,
        val data: EpisodeItem?
    ) {
        @Serializable
        data class EpisodeItem(
            val title: String,
            val subtitle: String,
            val timestamp: String? = null,
            val duration: Float? = null,
            val image: ImageItem? = null // Make image optional
        ) {
            @Serializable
            data class ImageItem(
                val title: String?,
                val path: String?
            )
        }
    }
}
