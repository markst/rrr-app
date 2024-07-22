package au.org.rrr

import android.app.Application
import android.content.Context
import app.di.androidModule
import app.di.appModule
import app.player.PlatformMediaPlayer
import au.org.rrr.Player.PlatformMediaPlayerImpl

import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin
import org.koin.dsl.module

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
