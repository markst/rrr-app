import app.di.appModule
import app.network.NetworkModule
import app.player.PlatformMediaPlayer
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun initKoin(nativeModule: PlatformMediaPlayer) {
    // start Koin
    val koinApp = startKoin {
        modules(appModule, module {
            single { nativeModule }
        })
    }.koin
}
