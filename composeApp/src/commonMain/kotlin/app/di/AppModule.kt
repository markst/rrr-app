package app.di

import app.network.ApiService
import app.network.NetworkModule
import app.player.RadioPlayer
import app.repository.OnAirRepositoryImpl
import app.repository.OnAirRepository
import app.repository.OndemandRepository
import app.viewmodel.OnDemandNavigationImpl
import app.viewmodel.OnDemandShowsStateImpl
import app.viewmodel.OndemandViewModel
import app.viewmodel.LiveShowViewModel
import app.viewmodel.LiveShowStateImpl
import org.koin.compose.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { NetworkModule().createHttpClient() }
    single { ApiService(get()) }
    single { OndemandRepository(get()) }
    single<OnAirRepository> { OnAirRepositoryImpl(get()) }
    single { RadioPlayer() }

    viewModel<OndemandViewModel> { parameters ->
        OndemandViewModel(
            state = OnDemandShowsStateImpl(
                repository = get(),
                coroutineScope = parameters.get(),
                navigation = OnDemandNavigationImpl(parameters.get()),
                mediaPlayer = get()
            )
        )
    }

    viewModel<LiveShowViewModel> { parameters ->
        LiveShowViewModel(
            state = LiveShowStateImpl(
                repository = get(),
                coroutineScope = parameters.get(),
                mediaPlayer = get()
            )
        )
    }
}
