import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.model.OnDemandItem
import app.ui.ContentView
import app.ui.DurationState
import app.ui.EpisodeItemState
import app.ui.EpisodeItemType
import app.ui.EpisodeModule
import app.ui.EpisodeModuleState
import app.viewmodel.OndemandViewModel
import coil3.compose.AsyncImage
import com.hoc081098.kmp.viewmodel.koin.compose.koinKmpViewModel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rrr.composeapp.generated.resources.*
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@OptIn(ExperimentalResourceApi::class)
@Composable
@Preview
fun App() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "ondemandList",
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, spring(
                dampingRatio = 0.9f,
                stiffness = Spring.StiffnessMedium,
            ))
        },
//        exitTransition = {
//            fadeOut(animationSpec = tween(700))
//        },
//        popEnterTransition = {
//            fadeIn(animationSpec = tween(durationMillis = 700))
//        },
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
        composable("ondemandList") { OndemandList(navController) }
        composable("detail/{itemId}") { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId")
            DetailScreen(navController, itemId)
        }
    }
}

@Composable
fun OndemandList(navController: NavController, viewModel: OndemandViewModel = koinKmpViewModel()) {
    val items by viewModel.items.collectAsState()
    val state by viewModel.state.collectAsState(initial = EpisodeModuleState(
        identifier = "123",
        title = "Loading",
        episodeItemType = EpisodeItemType.Standard,
        items = emptyList()
    ))
    Box(
        modifier = Modifier
            .fillMaxSize() // Make the Box fill the entire screen
            .background(color = Color.DarkGray) // Set the background color to dark grey
            .padding(16.dp) // Add padding to the content
    ) {
        Column(
            // verticalArrangement = Alignment.spacedBy
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                EpisodeModule(
                    modifier = Modifier.padding(vertical = 16.dp),
                    state = state
                )
            }

            Carousel(
                items = items.map {
                    CarouselItem(
                        id = it.id ?: 0,
                        image = it.previewImageUrl,
                        title = "Title $it",
                        description = "Description $it"
                    )
                },
                onItemClick = { item -> print("Clicked on item ${item.id}") },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            )

            // TODO: Replace with Horizontal Carousel
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                items(items = items, itemContent = { item ->
                    OndemandItemRow(item) {
                        // navController.navigate("detail/${item.id}")
                        // viewModel.tappedItem(item)
                        viewModel.playLive()
                    }
                })
            }
        }
    }
}

@Composable
fun OndemandItemRow(item: OnDemandItem, onItemClicked: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onItemClicked() }
            .padding(16.dp)
    ) {
        AsyncImage(
            model = item.previewImageUrl,
            contentDescription = null,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = item.playerItem?.data?.title ?: "Unknown Title",
                style = MaterialTheme.typography.h6
            )
            Text(
                text = item.playerItem?.data?.subtitle ?: "Unknown Subtitle",
                style = MaterialTheme.typography.body2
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
            )            // Title view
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



data class CarouselItem(
    val id: Int,
    val image: String?,
    val title: String,
    val description: String
)

@Composable
fun Carousel(
    items: List<CarouselItem>,
    onItemClick: (CarouselItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items) { item ->
            CarouselItemView(item = item, onItemClick = onItemClick)
        }
    }
}

@Composable
fun CarouselItemView(
    item: CarouselItem,
    onItemClick: (CarouselItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(175.dp)
            .clickable { onItemClick(item) }
            .padding(horizontal = 8.dp)
    ) {
//        Image(
//            painter = painterResource(id = item.imageRes),
//            contentDescription = null,
//            modifier = Modifier
//                .size(175.dp)
//                .clip(RoundedCornerShape(8.dp)),
//            contentScale = ContentScale.Crop
//        )

        AsyncImage(
            model = item.image,
            contentDescription = null,
        )

        Text(
            text = item.title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = item.description,
            fontSize = 12.sp,
            color = Color.Gray,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
