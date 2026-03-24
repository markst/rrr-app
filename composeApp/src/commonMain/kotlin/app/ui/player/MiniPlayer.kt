package app.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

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
