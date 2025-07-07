package app.network

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

import app.model.Ondemand
import app.model.*

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.client.plugins.*
import io.ktor.http.*

// TODO: Add https://www.rrr.org.au/platforms.json
// Possibly `getclip_api_url` is relevant

// TODO: Add https://ondemand.rrr.org.au/stream/mobile-config.json
// Possibly `StreamPlaylistURL` is relevant

class ApiService(private val client: HttpClient) {

    /**
     * Fetches the on-demand items from the specified URL.
     *
     * @param page The page number to fetch, default is 1.
     * @param type The type of on-demand content to fetch.
     * @return An [Ondemand] object containing the on-demand items, or null if the request fails.
     */
    suspend fun fetchOndemandItems(page: Int = 1, type: String? = null): Ondemand? {
        // Build the URL with query parameters
        val urlBuilder = URLBuilder("https://www.rrr.org.au/on-demand.json").apply {
            // Providing 0 is a 500 response
            if (page != 0) {
                parameters.append("page", page.toString())
            }
            type?.let {
                parameters.append("type", it)
            }
        }

        val response = client.get(urlBuilder.buildString())

        return if (response.status == HttpStatusCode.OK) {
            response.body()
        } else {
            println("Error: fetchOndemandItems failed with status ${response.status}")
            null // TODO: Throw?
        }
    }

    /**
     * Retrieves information about a live program at a specified time.
     *
     * @param timestamp The time of the requested program in YYMMDDHHMMSS format.
     * @param platform The platform of interest (default is 1).
     * @param plainText Whether to return a plain text description (default is false).
     * @return An [InfoResponse] object containing the program information, or null if the request fails.
     */
    suspend fun getInfo(timestamp: String, platform: Int = 1, plainText: Boolean = false): InfoResponse? {
        val response = client.get("https://ondemand.rrr.org.au/getinfo") {
            parameter("t", timestamp)
            parameter("p", platform)
            parameter("s", if (plainText) 1 else 0)
        }

        return if (response.status == HttpStatusCode.OK) {
            try {
                response.body<InfoResponse>() // Explicitly specify the type for clarity
            } catch (e: Exception) {
                // Catch decoding or other potential exceptions
                println("Error: Failed to decode response body. Exception: ${e.message}")
                null
            }
        } else {
            println("Error: getInfo failed with status ${response.status}")
            null
        }
    }

    /**
     * Retrieves detailed information about schedules, programs, episodes, and presenters.
     *
     * @param timestamp The time of the requested information in YYMMDDHHMMSS format.
     * @param platform The platform of interest (default is 1).
     * @param lookForward The look-forward period (optional).
     * @param objectId The ID of the object of interest (optional).
     * @param objectType The type of the object of interest (default is "ep" for episode).
     * @return An [InfoNGResponse] object containing the detailed information, or null if the request fails.
     */
    suspend fun getInfoNG(
        timestamp: String,
        platform: Int = 1,
        lookForward: String? = null,
        objectId: Int? = null,
        objectType: String = "ep"
    ): InfoNGResponse? {
        val response = client.get("https://ondemand.rrr.org.au/getinfo-ng") {
            parameter("t", timestamp)
            parameter("p", platform)
            lookForward?.let { parameter("l", it) }
            objectId?.let { parameter("id", it) }
            parameter("o", objectType)
        }
        return if (response.status == HttpStatusCode.OK) {
            response.body()
        } else {
            println("Error: getInfoNG failed with status ${response.status}")
            null
        }
    }

    /**
     * Retrieves the URL of a clip for playback without following redirects.
     *
     * @param startTime The start time of the clip in YYMMDDHHMMSS format.
     * @param length The length of the clip in seconds (default is 0).
     * @param platform The platform of interest (default is 1).
     * @param mode The mode of the query ("r" for redirect by default).
     * @param diagnostics Whether to return diagnostic messages (default is false).
     * @param bandwidth The bandwidth of the returned stream ("h" for high by default).
     * @return The URL of the clip, or null if the request fails.
     */
    suspend fun getClip(
        startTime: String,
        length: Int = 0,
        platform: Int = 1,
        mode: String = "r",
        diagnostics: Boolean = false,
        bandwidth: String = "h"
    ): String? {
//        val noRedirectClient = client.config {
//            install(HttpRedirect) {
//                allowHttpsDowngrade = false
//                followRedirects = false
//            }
//        }
        return try {
            val response = client.get("https://ondemand.rrr.org.au/getclip") {
                parameter("s", startTime)
                parameter("l", length)
                parameter("p", platform)
                parameter("m", mode)
                parameter("d", if (diagnostics) 1 else 0)
                parameter("bw", bandwidth)
            }
            if (response.status == HttpStatusCode.TemporaryRedirect) {
                response.headers[HttpHeaders.Location]
            } else {
                println("Error: getClip failed with status ${response.status}")
                null
            }
        } catch (e: RedirectResponseException) {
            e.response.headers[HttpHeaders.Location]
        } catch (e: Throwable) {
            println("Error: getClip failed with exception ${e.message}")
            null
        }
    }

    /**
     * Retrieves the final streaming URL for a given stream ID and platform.
     *
     * The API responds with a 307 redirect to the actual stream URL. This method handles that
     * by extracting the `Location` header from the redirect response.
     *
     * @param id The stream ID (typically "1" for the main RRR live stream).
     * @param platform The platform ID (typically "1" for web; may vary for other clients).
     * @return The redirected stream URL as a [String], or null if the request fails or the header is missing.
     */
    suspend fun getStream(id: String, platform: Int = 1): String? {
        return try {
            val response = client.get("https://ondemand.rrr.org.au/getstream") {
                parameter("id", id)
                parameter("p", platform)
            }

            return if (response.status == HttpStatusCode.TemporaryRedirect) {
                response.headers[HttpHeaders.Location]
            } else {
                println("Error: getStream failed with status ${response.status}")
                null
            }
        } catch (e: RedirectResponseException) {
            e.response.headers[HttpHeaders.Location]
        } catch (e: Throwable) {
            println("Error: getStream failed with status ${e.message}")
            null
        }
    }
}
