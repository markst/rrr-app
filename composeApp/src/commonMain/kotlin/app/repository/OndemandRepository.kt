package app.repository

import app.model.OnDemandItem
import app.model.Ondemand
import app.network.ApiService

class OndemandRepository(private val apiService: ApiService) {

    // In-memory cache of items keyed by id so we can look them up later without refetching
    private val itemCacheById: MutableMap<Int, OnDemandItem> = mutableMapOf()

    /**
     * Fetches the on-demand items.
     *
     * @return An [Ondemand] object containing the on-demand items, or null if the request fails.
     */
    suspend fun fetchOndemandItems(page: Int = 0): Ondemand? {
        return try {
            apiService.fetchOndemandItems(page = page)?.also { response ->
                cacheItems(response.items)
            }
        } catch (cause: Throwable) {
            println("Error fetching on-demand items: ${cause.message}")
            throw cause
        }
    }

    /**
     * Retrieves the URL of a clip for the given [OnDemandItem.PlayerItem.EpisodeItem].
     *
     * @param episodeItem The [OnDemandItem.PlayerItem.EpisodeItem] containing the necessary details.
     * @return The URL of the clip, or null if the request fails.
     */
    suspend fun getClip(episodeItem: OnDemandItem.PlayerItem.EpisodeItem): String? {
        return try {
            // First, check if audio_file is available (for audio archives)
            episodeItem.audioFile?.path?.let { audioFilePath ->
                return audioFilePath
            }

            // Fall back to timestamp-based clip URL (for clips)
            episodeItem.timestamp?.let { timestamp ->
                apiService.getClip(
                    startTime = timestamp,
                    mode = "r"
                )
            }
        } catch (cause: Throwable) {
            println("Error fetching clip URL: ${cause.message}")
            null
        }
    }

    /**
     * Retrieves the URL of a clip using individual parameters.
     *
     * @param audioFilePath The audio file path if available.
     * @param timestamp The timestamp if available.
     * @return The URL of the clip, or null if the request fails.
     */
    suspend fun getClip(audioFilePath: String?, timestamp: String?): String? {
        return try {
            // First, check if audio_file is available (for audio archives)
            audioFilePath?.let { path ->
                return path
            }

            // Fall back to timestamp-based clip URL (for clips)
            timestamp?.let { ts ->
                apiService.getClip(
                    startTime = ts,
                    mode = "r"
                )
            }
        } catch (cause: Throwable) {
            println("Error fetching clip URL: ${cause.message}")
            null
        }
    }

    /**
     * Store/merge items into the cache. Only items with a non-null id are cached.
     */
    private fun cacheItems(items: List<OnDemandItem>) {
        items.forEach { item ->
            val id = item.id
            if (id != null) {
                itemCacheById[id] = item
            }
        }
    }

    /**
     * Retrieve a cached item by id, if present.
     */
    fun getItemById(id: Int): OnDemandItem? = itemCacheById[id]
}