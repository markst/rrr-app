package app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InfoResponse(
    @SerialName("title") val title: String,
    @SerialName("nowTime") val nowTime: String,
    @SerialName("nowDate") val nowDate: String,
    @SerialName("nowZoneOffset") val nowZoneOffset: String,
    @SerialName("startTime") val startTime: String,
    @SerialName("endTime") val endTime: String, // "02:00"
    @SerialName("timestamp") val timestamp: String,
    @SerialName("hosts") val hosts: String,
    @SerialName("details") val details: String,
    @SerialName("nextTitle") val nextTitle: String
)

@Serializable
data class InfoNGResponse(
    val safename: String,
    val is_broadcast: Boolean,
    val is_podcast: Boolean,
    val is_online: Boolean,
    val id: Int,
    val title: String,
    val duration: Int,
    val description: String,
    val episode: Episode?,
    val short_description: String,
    val feature_image: Image?,
    val preview_image: List<Image>?,
    val presenters: List<Presenter>
)

@Serializable
data class Episode(
    val id: Int,
    // other fields if available
)

@Serializable
data class Image(
    val asset_id: Int,
    val title: String,
    val path: String,
    val default_caption: String?,
    val display_caption: String?,
    val height: Int,
    val width: Int,
    val orientation: String,
    val content_type: String,
    val smart_crop: Boolean,
    val flip: Boolean,
    val grayscale: Boolean,
    val h_crop_align: String?,
    val v_crop_align: String?
)

@Serializable
data class Presenter(
    val id: Int,
    val position: Int,
    val role: String?,
    val safename: String
)

@Serializable
data class ClipResponse(
    val fragmented: String,
    val fragments: List<Fragment>?
)

@Serializable
data class Fragment(
    val start: String,
    val length: Int
)
