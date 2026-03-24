package app.ui.episode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ShowTypePill(label: String?, modifier: Modifier = Modifier) {
    Text(
        text = label?.uppercase() ?: "None",
        color = Color.White,
        fontSize = 10.sp,
        modifier = modifier
            .background(
                color = Color.Gray.copy(alpha = 0.5f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
    )
}
