package app.repository

import app.model.OnDemandItem
import app.model.Ondemand
import app.network.ApiService

class OndemandRepository(private val apiService: ApiService) {

    /**
     * Fetches the on-demand items.
     *
     * @return An [Ondemand] object containing the on-demand items, or null if the request fails.
     */
    suspend fun fetchOndemandItems(page: Int = 0): Ondemand? {
        return try {
            apiService.fetchOndemandItems(page = page)
        } catch (cause: Throwable) {
            println("Error fetching on-demand items: ${cause.message}")
            null
        }
    }

    /**
     * Retrieves the URL of a clip for the given [OnDemandItem].
     *
     * @param item The [OnDemandItem] containing the necessary details.
     * @return The URL of the clip, or null if the request fails.
     */
    suspend fun getClip(item: OnDemandItem): String? {
        // TODO: Some audio types contain the audio_file path.
        return try {
            item.playerItem?.data?.timestamp?.let {
                apiService.getClip(
                    startTime = it,
                    mode = "r"
                )
            }
        } catch (cause: Throwable) {
            println("Error fetching clip URL: ${cause.message}")
            null
        }
    }
}
