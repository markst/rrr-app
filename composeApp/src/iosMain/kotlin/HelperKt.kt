import app.di.appModule
import app.di.iosModule
import org.koin.core.context.startKoin

@Suppress("unused")
fun initKoin() {
    // start Koin
    startKoin {
        modules(appModule)
    }
}
