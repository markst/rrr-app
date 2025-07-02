import app.di.appModule
import app.di.iosModule
import org.koin.core.context.startKoin

fun initKoin() {
    // start Koin
    val koinApp = startKoin {
        modules(appModule)
    }.koin
}
