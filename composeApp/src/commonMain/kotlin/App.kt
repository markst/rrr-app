import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.navigation.DetailDestination
import app.navigation.OnDemandList
import app.theme.RRRRed
import app.theme.darkGray
import app.ui.DetailScreen
import app.ui.OnDemandShowsScreen
import app.ui.PlayerView
import app.ui.PlayerViewModel
import app.ui.StandardEpisodeItem
import app.viewmodel.DetailViewModel
import app.viewmodel.LiveShowState
import app.viewmodel.LiveShowViewModel
import app.viewmodel.OnDemandShowsState
import app.viewmodel.OndemandViewModel
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import dev.markturnip.expandable.ExpandableSettings
import dev.markturnip.expandable.MinimizableHandler
import dev.markturnip.expandable.expandable
import io.github.ahmad_hamwi.compose.pagination.PaginatedLazyVerticalGrid
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.parameter.parametersOf

@Composable
fun App() {
    MaterialTheme {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { _ ->
            MainContent()
        }
    }
}

@Composable
fun MainContent(
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val hazeState = rememberHazeState()
    val playerViewModel: PlayerViewModel = koinViewModel()
    val settings = ExpandableSettings(
        minimizedHeight = 70.dp,
        maximizedHeight = 650.dp, // Use screen height minus min?
        bottomPadding = 40.dp,
        expandedBottomPadding = 8.dp,
        cornerRadius = 35.dp
    )
    val handler = remember { MinimizableHandler(scope, settings) }

    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Navigation(
            modifier = Modifier
                .hazeSource(state = hazeState)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.darkGray.copy(alpha = handler.transparency * 0.3f))
        )

        PlayerView(
            modifier = Modifier
                .fillMaxWidth()
                .expandable(handler = handler, scope = scope)
                .hazeEffect(
                    state = hazeState,
                    style = HazeStyle(
                        backgroundColor = Color.Black,
                        tints = listOf(HazeTint(Color.darkGray.copy(alpha = 0.6f))),
                        blurRadius = 8.dp,
                        noiseFactor = HazeDefaults.noiseFactor,
                    )
                ),
            miniHandler = handler,
            state = playerViewModel
        )
    }
}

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

//            OndemandList(
//                liveShowState = liveShowState,
//                onDemandShowsState = onDemandShowsState
//            )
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

@Composable
fun OndemandList(
    liveShowState: LiveShowState,
    onDemandShowsState: OnDemandShowsState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize() // Make the Box fill the entire screen
            .background(color = Color.DarkGray) // Set the background color to dark grey
            .padding(16.dp) // Add padding to the content
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OnAir(
                state = liveShowState
            )
            OnDemandShowsScreen(
                state = onDemandShowsState
            )
        }
    }
}

@Composable
fun PaginatedList(
    liveShowState: LiveShowState,
    onDemandShowsState: OnDemandShowsState,
    modifier: Modifier = Modifier
) {
    PaginatedLazyVerticalGrid(
        paginationState = onDemandShowsState.paginationState,
        columns = GridCells.Adaptive(120.dp),
        firstPageProgressIndicator = {
            PaginatedLoadingIndicator()
        },
        newPageProgressIndicator = {
            PaginatedLoadingIndicator()
        },
        firstPageErrorIndicator = { e ->
            Text("First Page Error", color = Color.Black)
        },
        newPageErrorIndicator = { e ->
            Text("New Page Error", color = Color.Black)
        },
        firstPageEmptyIndicator = {
            Text("No Items Found", color = Color.Black)
        },
        newPageEmptyIndicator = {
            Text("No More Items", color = Color.Black)
        },
        modifier = modifier.background(Color.White),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 120.dp),
        content = {
            val items = onDemandShowsState.paginationState.allItems!!
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    OnAir(state = liveShowState)
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
            itemsIndexed(items) { _, item ->
                StandardEpisodeItem(state = item, onClick = item.onClick)
            }
        }
    )
}

@Composable
fun PaginatedLoadingIndicator(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp,
            color = Color.RRRRed
        )
    }
}
