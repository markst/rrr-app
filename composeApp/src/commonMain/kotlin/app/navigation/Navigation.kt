package app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.ui.screen.DetailScreen
import app.ui.screen.PaginatedList
import app.viewmodel.DetailViewModel
import app.viewmodel.LiveShowViewModel
import app.viewmodel.OndemandViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.parameter.parametersOf

@OptIn(KoinExperimentalAPI::class)
@Composable
fun Navigation(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = OnDemandList,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start, spring(
                    dampingRatio = 0.9f,
                    stiffness = Spring.StiffnessMedium,
                )
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start, spring(
                    dampingRatio = 0.9f,
                    stiffness = Spring.StiffnessMedium,
                )
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End, spring(
                    dampingRatio = 0.9f,
                    stiffness = Spring.StiffnessMedium,
                )
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End, spring(
                    dampingRatio = 0.9f,
                    stiffness = Spring.StiffnessMedium,
                )
            )
        }
    ) {
        composable<OnDemandList> { entry ->
            val liveShowState: LiveShowViewModel =
                koinViewModel { parametersOf(entry.lifecycleScope) }
            val onDemandShowsState: OndemandViewModel =
                koinViewModel { parametersOf(entry.lifecycleScope, navController) }

            PaginatedList(
                liveShowState = liveShowState,
                onDemandShowsState = onDemandShowsState
            )
        }
        composable<DetailDestination> { backStackEntry ->
            val destination = backStackEntry.toRoute<DetailDestination>()
            val detailViewModel: DetailViewModel =
                koinViewModel { parametersOf(backStackEntry.lifecycleScope) }
            val detailState = detailViewModel.createDetailState(destination)
            DetailScreen(navController, detailState)
        }
    }
}
