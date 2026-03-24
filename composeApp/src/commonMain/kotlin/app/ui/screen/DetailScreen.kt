package app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import app.ui.utils.getColorForType
import app.ui.utils.toHumanReadableFormat
import app.viewmodel.DetailScreenState
import coil3.compose.AsyncImage
import dev.markturnip.radioplayer.PlaybackState

@Composable
fun DetailScreen(navController: NavController, state: DetailScreenState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        DetailContent(
            state = state,
            onBackClick = { navController.popBackStack() }
        )
    }
}

@Composable
private fun DetailContent(
    state: DetailScreenState,
    onBackClick: () -> Unit
) {
    val playbackState by state.playbackState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top App Bar with Safe Area Padding
        Column(
            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
        ) {
            TopAppBar(
                title = { Text("Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                backgroundColor = Color(0xFF2A2A2A),
                contentColor = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Image with Play Button Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = state.imageUrl,
                    contentDescription = state.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Round Play Button
                FloatingActionButton(
                    onClick = state::onPlayClick,
                    modifier = Modifier.size(64.dp),
                    backgroundColor = Color.Black.copy(alpha = 0.8f),
                    contentColor = Color.White
                ) {
                    when (playbackState) {
                        PlaybackState.BUFFERING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        }

                        PlaybackState.PLAYING -> {
                            Icon(
                                androidx.compose.material.icons.Icons.Filled.Pause,
                                contentDescription = "Pause",
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        else -> {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Play",
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            // Title
            Text(
                text = state.title,
                style = MaterialTheme.typography.h5.copy(fontWeight = FontWeight.Bold),
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Subtitle/Date
            state.subtitle?.let { subtitle ->
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.subtitle1,
                    color = Color.Gray
                )
            }

            // Type Label
            state.typeLabel?.let { type ->
                Card(
                    modifier = Modifier.wrapContentSize(),
                    backgroundColor = getColorForType(state.displayColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = type,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.caption.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }

            // Duration
            state.duration?.let { duration ->
                Text(
                    text = "Duration: ${duration.toHumanReadableFormat()}",
                    style = MaterialTheme.typography.body2,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ErrorContent(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
        ) {
            TopAppBar(
                title = { Text("Error") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                backgroundColor = Color(0xFF2A2A2A),
                contentColor = Color.White
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Item not found",
            style = MaterialTheme.typography.h6,
            color = Color.Black
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}
