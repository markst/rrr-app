import app.di.appModule
import app.network.NetworkModule
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun initKoin() {
    // start Koin
    val koinApp = startKoin {
        modules(appModule, module {
            // single { nativeModule }
        })
    }.koin
}
