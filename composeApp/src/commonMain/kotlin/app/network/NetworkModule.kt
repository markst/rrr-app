package app.network

//import app.di.defaultPlatformEngine
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlinx.serialization.ExperimentalSerializationApi

class NetworkModule {
    @OptIn(ExperimentalSerializationApi::class)
    fun createHttpClient(): HttpClient {
        return HttpClient() {
            expectSuccess = true
            followRedirects = false
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                    // namingStrategy = JsonNamingStrategy.SnakeCase
                })
            }
            install(Logging) {
                level = LogLevel.BODY
            }
        }
    }
}
