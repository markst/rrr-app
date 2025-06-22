package app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Serializable
data class Ondemand(
    @SerialName("items") val items: List<OnDemandItem>
)

@Serializable
data class OnDemandItem(
    @SerialName("id") val id: Int?,
    @SerialName("type_label") val typeLabel: String?,
    @SerialName("path") val path: String?,
    @SerialName("preview_image_url") val previewImageUrl: String?,
    @SerialName("player_item") val playerItem: PlayerItem?
) {
    @Serializable
    data class PlayerItem(
        @SerialName("type") val type: String?,
        @SerialName("source_id") val sourceId: Int?,
        @SerialName("player_item_id") val playerItemId: Int?,
        @SerialName("data") val data: EpisodeItem?
    ) {
        @Serializable
        data class EpisodeItem(
            @SerialName("title") val title: String,
            @SerialName("subtitle") val subtitle: String,
            @SerialName("timestamp") val timestamp: String? = null,
            @SerialName("duration") val duration: Float? = null,
            @SerialName("image") val image: ImageItem? = null
        ) {
            @Serializable
            data class ImageItem(
                @SerialName("title") val title: String?,
                @SerialName("path") val path: String?
            )
        }
    }
}
