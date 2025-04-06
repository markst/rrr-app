package app.di

import org.koin.dsl.module
import dev.markturnip.radioplayer.PlatformMediaPlayer

val androidModule = module {
    single<PlatformMediaPlayer> { PlatformMediaPlayer() } // get()) }
}