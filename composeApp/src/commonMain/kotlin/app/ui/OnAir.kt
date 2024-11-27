
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.theme.RRRRed

@Composable
fun OnAir() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(color = Color.RRRRed, shape = RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Listen Live",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "ON AIR",
                    color = Color.White,
                    fontSize = 16.sp
                )
                AudioSpectrumIcon()
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "JVG Radio Method",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold // Updated to be heavier
            )
            Spacer(modifier = Modifier.height(16.dp))
            PlayButton()
        }
    }
}

@Composable
fun AudioSpectrumIcon() {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(start = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(12.dp)
                .background(Color.White)
        )
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(16.dp)
                .background(Color.White)
        )
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(24.dp)
                .background(Color.White)
        )
    }
}

@Composable
fun PlayButton() {
    Box(
        modifier = Modifier
            .size(60.dp)
            .background(Color.White, shape = CircleShape)
            .clickable { /* Handle play button click */ },
        contentAlignment = Alignment.Center
    ) {
        // You can add an icon or text for the play button here
        Text(
            text = "▶",
            color = Color.RRRRed,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
