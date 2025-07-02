package app.di

import org.koin.dsl.module
import dev.markturnip.radioplayer.PlatformMediaPlayer

val iosModule = module {
    single<PlatformMediaPlayer> { PlatformMediaPlayer() }
}