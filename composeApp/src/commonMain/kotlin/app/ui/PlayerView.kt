package app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.common.formatTime
import app.player.RadioPlayer
import app.ui.PlayerViewState
import coil3.compose.AsyncImage
import dev.markturnip.expandable.MinimizableHandler
import dev.markturnip.radioplayer.PlaybackState
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.resources.painterResource
import rrr.composeapp.generated.resources.Res
import rrr.composeapp.generated.resources.ic_pause
import rrr.composeapp.generated.resources.ic_play
import rrr.composeapp.generated.resources.tree_frog

enum class PlayerButtonState {
    PLAY, PAUSE, BUFFERING
}

@Composable
fun PlayerView(
    modifier: Modifier = Modifier,
    miniHandler: MinimizableHandler,
    state: PlayerViewState
) {
    val playbackState by state.playbackState.collectAsState()
    val progress by state.progress.collectAsState()
    val duration by state.duration.collectAsState()
    val progressPercentage by state.progressPercentage.collectAsState()

    val buttonState = when (playbackState) {
        PlaybackState.PLAYING -> PlayerButtonState.PAUSE
        PlaybackState.BUFFERING -> PlayerButtonState.BUFFERING
        else -> PlayerButtonState.PLAY
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
    ) {
        Box(
            modifier = Modifier
                .wrapContentSize(unbounded = true, align = Alignment.TopCenter)
                .height(miniHandler.settings.maximizedHeight)
                .fillMaxWidth()
                .alpha(4.0f * miniHandler.fraction.value)
                .clipToBounds()
                .background(Color.Gray)
        ) {
            AsyncImage(
                model = state.artworkUrl,
                contentDescription = "Artwork",
                contentScale = ContentScale.FillHeight,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .wrapContentHeight(unbounded = true, align = Alignment.Top)
                .height(miniHandler.settings.maximizedHeight)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(4.0f * miniHandler.fraction.value)
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        state.title,
                        color = Color.White,
                        modifier = Modifier.background(Color.Black),
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.subtitle1
                    )
                    Text(
                        state.artist,
                        color = Color.White,
                        modifier = Modifier.background(Color.Black)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Open Details",
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.Black)
                            .clickable {
                                state.onOpenDetails()
                            }
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("Down")
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Text(
                    formatTime(progress.toInt()),
                    color = Color.White,
                    style = MaterialTheme.typography.h4,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))
                PlayerActions(
                    buttonState = buttonState,
                    progressPercentage = progressPercentage,
                    progress = progress,
                    duration = duration,
                    isLive = state.isLive,
                    onPlayPauseClick = state::onPlayPauseClick,
                    onSeekBackward = state::onSeekBackward,
                    onSeekForward = state::onSeekForward,
                    onSeek = { value -> state.onSeek(value) }
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Top mini player
        MiniPlayer(
            buttonState = buttonState,
            progressPercentage = progressPercentage,
            title = state.title,
            artist = state.artist,
            onPlayPauseClick = state::onPlayPauseClick,
            modifier = Modifier
                .height(miniHandler.settings.minimizedHeight)
                .padding(14.dp)
                .alpha(1.0f - (4.0f * miniHandler.fraction.value))
                .fillMaxWidth()
        )
    }
}

@Composable
fun MiniPlayer(
    buttonState: PlayerButtonState,
    progressPercentage: Float,
    title: String,
    artist: String,
    onPlayPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
    ) {
        PlayerButton(
            state = buttonState,
            progress = progressPercentage,
            onClick = onPlayPauseClick,
            size = 45.dp
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(-6.dp),
            modifier = Modifier
                .background(Color.Transparent)
        ) {
            Text(
                title,
                color = Color.Black,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.subtitle1
            )
            Text(artist, color = Color.Black)
        }
    }
}

@Composable
fun PlayerActions(
    buttonState: PlayerButtonState,
    progressPercentage: Float,
    progress: Double,
    duration: Double,
    isLive: Boolean,
    onPlayPauseClick: () -> Unit,
    onSeekBackward: () -> Unit,
    onSeekForward: () -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isTracking by remember { mutableStateOf(false) }
    var trackingValue by remember { mutableStateOf(0f) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Seek backward button
            if (!isLive) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.8f))
                        .clickable { onSeekBackward() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "−10",
                        color = Color.Black,
                        style = MaterialTheme.typography.caption,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Player button
            Box(
                modifier = Modifier.size(50.dp),
                contentAlignment = Alignment.Center
            ) {
                PlayerButton(
                    state = buttonState,
                    progress = progressPercentage,
                    onClick = onPlayPauseClick,
                    size = 50.dp
                )
            }

            // Seek forward button
            if (!isLive) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.8f))
                        .clickable { onSeekForward() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+10",
                        color = Color.Black,
                        style = MaterialTheme.typography.caption,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Seek slider
        if (!isLive) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                Slider(
                    value = if (isTracking) trackingValue else progressPercentage,
                    onValueChange = { value ->
                        if (!isTracking) {
                            isTracking = true
                        }
                        trackingValue = value
                    },
                    onValueChangeFinished = {
                        onSeek(trackingValue)
                        isTracking = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material.SliderDefaults.colors(
                        thumbColor = Color.Transparent,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(progress.toInt()),
                        color = Color.White,
                        style = MaterialTheme.typography.caption
                    )
                    Text(
                        text = formatTime(duration.toInt()),
                        color = Color.White,
                        style = MaterialTheme.typography.caption
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerButton(
    state: PlayerButtonState,
    progress: Float = 0f,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp = 45.dp
) {
    Box(
        modifier = Modifier
            .aspectRatio(ratio = 1.0f)
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Progress ring
        val animatedProgress by animateFloatAsState(
            targetValue = progress,
            animationSpec = tween(durationMillis = 300, easing = LinearEasing)
        )

        CircularProgressIndicator(
            progress = animatedProgress,
            modifier = Modifier.size(size),
            strokeWidth = 4.dp,
            color = Color.Green,
            backgroundColor = Color.Black
        )

        // Center content
        when (state) {
            PlayerButtonState.BUFFERING -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(size * 0.5f),
                    strokeWidth = 2.dp,
                    color = Color.Black
                )
            }

            PlayerButtonState.PAUSE -> {
                Icon(
                    painter = painterResource(Res.drawable.ic_pause),
                    contentDescription = "Pause",
                    tint = Color.Black,
                    modifier = Modifier.size(size * 0.4f)
                )
            }

            PlayerButtonState.PLAY -> {
                Icon(
                    painter = painterResource(Res.drawable.ic_play),
                    contentDescription = "Play",
                    tint = Color.Black,
                    modifier = Modifier.size(size * 0.4f)
                )
            }
        }
    }
}
