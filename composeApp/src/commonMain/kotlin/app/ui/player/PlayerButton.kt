package app.ui.player

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import rrr.composeapp.generated.resources.Res
import rrr.composeapp.generated.resources.ic_pause
import rrr.composeapp.generated.resources.ic_play

enum class PlayerButtonState {
    PLAY, PAUSE, BUFFERING
}

/**
 * Circular play/pause button with an animated progress ring.
 * Used in both [MiniPlayer] and [PlayerActions] (expanded player controls).
 */
@Composable
fun PlayerButton(
    state: PlayerButtonState,
    progress: Float = 0f,
    onClick: () -> Unit,
    size: Dp = 45.dp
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
