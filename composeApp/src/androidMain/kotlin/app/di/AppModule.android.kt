package app.di

import app.player.PlatformMediaPlayer
import au.org.rrr.Player.PlatformMediaPlayerImpl
import io.ktor.client.engine.HttpClientEngine
import org.koin.dsl.module

//actual val defaultPlatformEngine: HttpClientEngine = Android.create()

val androidModule = module {
    single<PlatformMediaPlayer> { PlatformMediaPlayerImpl(get()) }
}