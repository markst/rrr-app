package app.repository

import app.model.InfoResponse
import app.network.ApiService

interface OnAirRepository {
    suspend fun getLiveStreamUrl(): String?
    suspend fun getCurrentShowInfo(): InfoResponse?
}

class OnAirRepositoryImpl(
    private val apiService: ApiService
) : OnAirRepository {

    override suspend fun getLiveStreamUrl(): String? {
        return apiService.getStream(id = "1", platform = 1)
    }

    override suspend fun getCurrentShowInfo(): InfoResponse? {
        return apiService.getInfo("0")
    }
}
