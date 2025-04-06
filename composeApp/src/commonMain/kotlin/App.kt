import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.theme.RRRRed
import app.ui.OnDemandShowsScreen
import app.ui.PlayerView
import app.viewmodel.OnDemandShowsState
import app.viewmodel.OndemandViewModel
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import dev.markturnip.expandable.ExpandableSettings
import dev.markturnip.expandable.MinimizableHandler
import dev.markturnip.expandable.expandable
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.parameter.parametersOf

@Composable
fun App() {
    val scope = rememberCoroutineScope()
    val hazeState = remember { HazeState() }
    val settings = ExpandableSettings(
        minimizedHeight = 70.dp,
        maximizedHeight = 650.dp, // Use screen height minus min?
        bottomPadding = 100.dp,
        expandedBottomPadding = 8.dp,
        cornerRadius = 35.dp
    )
    val handler = remember { MinimizableHandler(scope, settings) }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Navigation(
            modifier = Modifier
                .haze(
                    state = hazeState,
                    style = HazeDefaults.style(
                        blurRadius = 18.dp,
                        backgroundColor = Color.Gray.copy(0.6f)
                    ),
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Red.copy(alpha = handler.transparency))
        )

        PlayerView(
            modifier = Modifier
                .fillMaxWidth()
                .expandable(handler = handler, scope = scope)
                .background(Color.RRRRed),
                //.hazeChild(state = hazeState, shape = RoundedCornerShape((35 - (20 * handler.fraction.value)).dp)),
            miniHandler = handler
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
        startDestination = "ondemandList",
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, spring(
                dampingRatio = 0.9f,
                stiffness = Spring.StiffnessMedium,
            ))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, spring(
                dampingRatio = 0.9f,
                stiffness = Spring.StiffnessMedium,
            ))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, spring(
                dampingRatio = 0.9f,
                stiffness = Spring.StiffnessMedium,
            ))                             },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, spring(
                dampingRatio = 0.9f,
                stiffness = Spring.StiffnessMedium,
            ))
        }
    ) {
        composable("ondemandList") { entry ->
            val viewModel: OndemandViewModel = koinViewModel { parametersOf(entry.lifecycleScope, navController) }
            OndemandList(state = viewModel)
        }
        composable("detail/{itemId}") { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId")
            DetailScreen(navController, itemId)
        }
    }
}

@Composable
fun OndemandList(
    state: OnDemandShowsState,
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
            OnAir()
            OnDemandShowsScreen(
                state = state
            )
        }
    }
}
@Composable
fun DetailScreen(navController: NavController, itemId: String?) {
    // Use a Box to set the background color and contain the content
    Box(
        modifier = Modifier
            .fillMaxSize() // Make the Box fill the entire screen
            .background(color = Color.DarkGray) // Set the background color to dark grey
            .padding(16.dp) // Add padding to the content
    ) {
        // Use a Column to organize the title and detail description vertically
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            TopAppBar(
                title = { Text("Detail Screen") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
            // Title view
            Text(
                text = "Item Details",
                style = MaterialTheme.typography.h5,
                color = Color.White, // Set text color to white for better contrast
                modifier = Modifier.padding(bottom = 8.dp) // Add space between the title and detail description
            )
            // Detail description
            Text(
                text = "Detail Screen for itemId: $itemId",
                style = MaterialTheme.typography.body1,
                color = Color.White // Set text color to white for better contrast
            )
        }
    }
}
