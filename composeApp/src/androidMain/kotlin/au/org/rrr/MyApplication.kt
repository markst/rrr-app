package au.org.rrr

import android.app.Application
import app.di.androidModule
import app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MyApplication)
            modules(appModule, androidModule)
//            modules(appModule, module {
//                single { PlatformMediaPlayerImpl(this@MyApplication) }
//            })
        }
    }
}
