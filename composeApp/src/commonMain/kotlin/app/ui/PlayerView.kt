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
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.markturnip.expandable.MinimizableHandler
import org.jetbrains.compose.resources.painterResource
import rrr.composeapp.generated.resources.Res
import rrr.composeapp.generated.resources.tree_frog
import kotlin.math.min

@Composable
fun PlayerView(modifier: Modifier = Modifier, miniHandler: MinimizableHandler) {
    val title = "Menage Backburners 2 Snippets"
    val detail = "Ménage"
    val behindTrack = "Behind this track"

    Box(
        contentAlignment =  Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
    ) {
        Image(
            painter = painterResource(Res.drawable.tree_frog),
            contentDescription = "1",
            contentScale = ContentScale.FillHeight,
            modifier = Modifier
                .wrapContentSize(unbounded = true, align = Alignment.TopCenter)
                .height(miniHandler.settings.maximizedHeight)
                .fillMaxWidth()
                .alpha(4.0f * miniHandler.fraction.value)
                .clipToBounds()
        )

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
                        title,
                        color = Color.White,
                        modifier = Modifier.background(Color.Black),
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.subtitle1
                    )
                    Text(detail, color = Color.White, modifier = Modifier.background(Color.Black))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        behindTrack,
                        color = Color.White,
                        modifier = Modifier.background(Color.Black)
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
                Spacer(modifier = Modifier.weight(1f))
                Text("Play")
                Spacer(modifier = Modifier.weight(1f))
                Text("0:12:34")
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Top mini player:
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .height(miniHandler.settings.minimizedHeight)
                .padding(14.dp)
                .alpha(1.0f - (4.0f * miniHandler.fraction.value))
                .fillMaxWidth()
        ) {
            ProgressButton()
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
                Text(detail, color = Color.Black)
            }
        }
    }
}

@Composable
fun ProgressButton() {
    var progress by remember { mutableStateOf(0.4f) }

    Box(
        modifier = Modifier
            .aspectRatio(ratio = 1.0f)
            .clip(CircleShape)
            .background(Color.White)
            .clickable {
                progress = min(progress + 0.1f, 1f)
            },
        contentAlignment = Alignment.Center
    ) {
        val animatedProgress by animateFloatAsState(
            targetValue = progress,
            animationSpec = tween(durationMillis = 200, easing = LinearEasing)
        )

        CircularProgressIndicator(
            progress = animatedProgress,
            modifier = Modifier
                .size(45.dp),
            strokeWidth = 4.dp,
            color = Color.Green,
            backgroundColor = Color.Black
        )

        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(24.dp)
        )
    }
}
