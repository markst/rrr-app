package app.ui.screen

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
import app.common.LoadingState
import app.theme.RRRRed
import app.ui.episode.EpisodeModule
import app.ui.episode.EpisodeModuleState
import app.viewmodel.OnDemandShowsState

@Composable
fun OnDemandShowsScreen(state: OnDemandShowsState) {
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
                        state = it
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
