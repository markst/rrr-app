import app.di.appModule
import org.koin.core.context.startKoin

@Suppress("unused")
fun initKoin() {
    // start Koin
    startKoin {
        modules(appModule)
    }
}
