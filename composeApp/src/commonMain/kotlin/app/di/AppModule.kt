package app.di

import app.player.RadioPlayer
import app.viewmodel.OndemandViewModel
import app.network.ApiService
import app.network.NetworkModule
import app.repository.OndemandRepository
import org.koin.dsl.module
import org.koin.core.module.dsl.factoryOf

val appModule = module {
    single { NetworkModule().createHttpClient() }
    single { ApiService(get()) }
    single { OndemandRepository(get()) }
    single { RadioPlayer() }
    factoryOf(::OndemandRepository)
    factoryOf(::OndemandViewModel)

//    viewModel { OndemandViewModel() }
//    scope<NavGraph> {
//        viewModel { OndemandViewModel() }
//    }
}

//expect val defaultPlatformEngine: HttpClientEngine
