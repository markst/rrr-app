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
    @SerialName("display_color") val displayColor: String?,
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
            @SerialName("audio_file") val audioFile: AudioFile? = null,
            @SerialName("image") val image: ImageItem? = null
        ) {
            @Serializable
            data class AudioFile(
                @SerialName("path") val path: String,
                @SerialName("content_type") val contentType: String?,
                @SerialName("size") val size: Long?,
                @SerialName("duration") val duration: Double?
            )

            @Serializable
            data class ImageItem(
                @SerialName("title") val title: String?,
                @SerialName("path") val path: String?
            )
        }
    }
}
