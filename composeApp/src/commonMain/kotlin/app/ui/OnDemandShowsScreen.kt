package app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import app.common.LoadingState
import app.theme.RRRRed
import app.viewmodel.OnDemandShowsState
import toDetailDestination

@Composable
fun OnDemandShowsScreen(
    state: OnDemandShowsState,
    navController: NavController,
) {
    when (state.modules) {
        is LoadingState.Loading -> {
            LoadingScreen()
        }
        is LoadingState.Error -> {
            ErrorScreen()
        }
        is LoadingState.Loaded -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White, shape = RoundedCornerShape(16.dp)),
            ) {
                val modules = (state.modules as LoadingState.Loaded<List<EpisodeModuleState>>).data
                modules.forEach {
                    EpisodeModule(
                        modifier = Modifier.padding(vertical = 16.dp),
                        state = it,
                        onClick = { episode ->
                            navController.navigate(episode.toDetailDestination())
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ErrorScreen() {
    Text("ErrorScreen")
}

@Composable
fun LoadingScreen() {
    Text("Loading")
}
