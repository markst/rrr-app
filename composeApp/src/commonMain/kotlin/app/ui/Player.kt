package app.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isFinite
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.compose.ui.unit.toSize
import app.theme.*
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import rrr.composeapp.generated.resources.*
import kotlin.math.max
import kotlin.math.min

@Composable
fun ContentView(
    mainComposable: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val miniHandler = remember { MinimizableViewHandler(scope) }
    val expandableSettings = ExpandableSettings(
        minimizedHeight = 70.dp,
        maximizedHeight = 550.dp,
        bottomPadding = 100.dp,
        expandedBottomPadding = 8.dp,
        cornerRadius = 35.dp
    )

    // val offset = remember { Animatable(0.0f, 0.0f) }

    var startDrag by remember { mutableStateOf(0f) }
    val density = LocalDensity.current
    val animatedDraggedDelta by animateFloatAsState(
        targetValue = miniHandler.draggedDelta, // * (550 - 100),
        // animationSpec = tween(durationMillis = 1000)// spring<Float>(dampingRatio = Spring.DampingRatioHighBouncy)
    )

    val hazeState = remember { HazeState() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { unit ->
                        startDrag = unit.y
                    },
                    onDrag = { change, _ ->
                        // TODO: Move drag gesture to modifier and reference global geo?
                        val totalDrag = with(density) { change.position.y - startDrag }.toDp()

                        /*miniHandler.draggedDelta = calculateDragPercentage(
                            totalDrag.value,
                            miniHandler,
                            expandableSettings
                        */
                        miniHandler.updateDraggedDelta(calculateDragPercentage(
                            totalDrag.value,
                            miniHandler,
                            expandableSettings
                        ))
                        change.consume()
                    },
                    onDragEnd = {
                        val percentage = miniHandler.draggedDelta
                        miniHandler.scope.launch {
                            miniHandler.expanded = percentage >= 0.5
                            // miniHandler.draggedDelta = if (miniHandler.expanded) 1.0f else 0f
                            miniHandler.updateDraggedDelta(if (miniHandler.expanded) 1.0f else 0f)
                        }
                    }
                )
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Replace with your list content
        /*
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Yellow)
                .padding(20.dp)
        ) {
            Text("Item 1")
            Text("Item 2")
            Text("Item 3")
        }*/

        Box(
            modifier = Modifier
                .haze(
                    state = hazeState,
                    style = HazeDefaults.style(
                        blurRadius = 18.dp,
                        backgroundColor = Color.Gray.copy(0.6f)
                    ),
                )
        ) {
            mainComposable()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.darkGray.copy(alpha = animatedDraggedDelta)) // TODO: Use animated animateFloatAsState?
        )

        PlayerView(
            modifier = Modifier
                .expandable(miniHandler, expandableSettings)
                .hazeChild(state = hazeState, shape = RoundedCornerShape((35 - (20 * animatedDraggedDelta)).dp))
                .pointerInput(Unit) {
                    detectTapGestures {
                        miniHandler.toggle()
                    }
                },
            miniHandler = miniHandler
        )
    }
}

// Simplified drag percentage calculation
fun calculateDragPercentage(
    translationHeight: Float,
    miniHandler: MinimizableViewHandler,
    settings: ExpandableSettings
): Float {
    val maxDragHeight = settings.maximizedHeight.value - settings.minimizedHeight.value
    val delta = (if (miniHandler.expanded) translationHeight else -translationHeight) / maxDragHeight
    return min(1.0f, max(0.0f, if (miniHandler.expanded) 1.0f - delta else delta))
}

@Composable
fun PlayerView(modifier: Modifier = Modifier, miniHandler: MinimizableViewHandler) {
    val animatedDraggedDelta by animateFloatAsState(
        targetValue = miniHandler.draggedDelta, // * (550 - 100),
        // animationSpec = tween(durationMillis = 1000)// spring<Float>(dampingRatio = Spring.DampingRatioHighBouncy)
    )

    val title = "Menage Backburners 2 Snippets"
    val detail = "Ménage"
    val behindTrack = "Behind this track"

    Box(
        contentAlignment =  Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
//            .height(70.dp + (animatedDraggedDelta * (550 - 70).dp)) // TODO: Pass settings `maximizedHeight` - `minimizedHeight`
//            .border(width = 1.dp, color = Color.White.copy(alpha = 1.0f - animatedDraggedDelta), shape = RoundedCornerShape((35 - (20 * animatedDraggedDelta)).dp))
//            .clip(RoundedCornerShape((35 - (20 * animatedDraggedDelta)).dp))
    ) {
        Image(
            painter = painterResource(Res.drawable.tree_frog),
            contentDescription = "1",
            contentScale = ContentScale.FillHeight,
            modifier = Modifier
                .wrapContentSize(unbounded = true, align = Alignment.TopCenter)
                .height(550.dp)
                .fillMaxWidth()
                .alpha(4.0f * animatedDraggedDelta)
                .clipToBounds()
        )

        Column(
            modifier = Modifier
                .wrapContentHeight(unbounded = true, align = Alignment.Top)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(4.0f * animatedDraggedDelta)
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
                    Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.weight(1f))
                DownChevronButton(onClick = {
                    miniHandler.toggle()
                })
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(120.dp))
                PlayButton()
                Spacer(modifier = Modifier.height(120.dp))
                ProgressBarWithLabels("0:12:34", "1:12:45", 0.3f)
                Spacer(modifier = Modifier.weight(1f))
            }

        }


        // Top mini player:
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .height(70.dp) // TODO: Pass `minimizedHeight`
                // .background(Color.Gray.copy((1.0f - 4.0f * animatedDraggedDelta)))
                .padding(14.dp)
                .alpha(1.0f - (4.0f * animatedDraggedDelta))
                .fillMaxWidth()
        ) {
            ProgressButton()
            Column(
                verticalArrangement = Arrangement.Center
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

class MinimizableViewHandler(val scope: CoroutineScope) {
    var expanded by mutableStateOf(false)
    var draggedDelta by mutableStateOf(0f)
        private set
    var shouldAnimate by mutableStateOf(true)
        private set

    fun toggle() {
        scope.launch {
            shouldAnimate = true
            expanded = !expanded
            draggedDelta = if (expanded) 1.0f else 0f
        }
    }

    fun updateDraggedDelta(delta: Float) {
        shouldAnimate = false
        draggedDelta = delta
    }
}

data class ExpandableSettings(
    val minimizedHeight: Dp,
    val maximizedHeight: Dp,
    val bottomPadding: Dp,
    val expandedBottomPadding: Dp,
    val cornerRadius: Dp
)

//fun Modifier.expandable(
//    handler: MinimizableViewHandler,
//    settings: ExpandableSettings
//): Modifier = this.then(
//    // TODO: Share shape between clip and border?
//    Modifier
//        .padding(horizontal = 10 * (1.0 - handler.draggedDelta).dp)
//        .padding(bottom = settings.bottomPadding + (settings.expandedBottomPadding * handler.draggedDelta))
////        .clip(RoundedCornerShape((settings.cornerRadius.value - (20 * handler.draggedDelta)).dp))
////        .border(width = 2.dp, color = Color.Red, shape = RoundedCornerShape((settings.cornerRadius.value - (20 * handler.draggedDelta)).dp))
////        .animateContentSize()
////        .height((settings.minimizedHeight.value + (handler.draggedDelta * (settings.maximizedHeight.value - settings.minimizedHeight.value))).dp)
//)

fun Modifier.expandable(
    handler: MinimizableViewHandler,
    settings: ExpandableSettings
): Modifier = composed {
    // Conditionally animate draggedDelta
    val animatedDraggedDelta by if (handler.shouldAnimate) {
        animateFloatAsState(targetValue = handler.draggedDelta)
    } else {
        derivedStateOf { handler.draggedDelta }
    }

    // Conditionally animate other properties based on shouldAnimate
    val animatedHorizontalPadding by if (handler.shouldAnimate) {
        animateFloatAsState(targetValue = 10 * (1.0f - handler.draggedDelta))
    } else {
        derivedStateOf { 10 * (1.0f - handler.draggedDelta) }
    }

    val animatedBottomPadding by if (handler.shouldAnimate) {
        animateFloatAsState(targetValue = settings.bottomPadding.value + (settings.expandedBottomPadding.value * handler.draggedDelta))
    } else {
        derivedStateOf { settings.bottomPadding.value + (settings.expandedBottomPadding.value * handler.draggedDelta) }
    }

    val animatedHeight by if (handler.shouldAnimate) {
        animateFloatAsState(targetValue = settings.minimizedHeight.value + (handler.draggedDelta * (settings.maximizedHeight.value - settings.minimizedHeight.value)))
    } else {
        derivedStateOf { settings.minimizedHeight.value + (handler.draggedDelta * (settings.maximizedHeight.value - settings.minimizedHeight.value)) }
    }

    val animatedCornerRadius by if (handler.shouldAnimate) {
        animateFloatAsState(targetValue = settings.cornerRadius.value - (20 * handler.draggedDelta))
    } else {
        derivedStateOf { settings.cornerRadius.value - (20 * handler.draggedDelta) }
    }

    val animatedBorderAlpha by if (handler.shouldAnimate) {
        animateFloatAsState(targetValue = 1.0f - handler.draggedDelta)
    } else {
        derivedStateOf { 1.0f - handler.draggedDelta }
    }

    Modifier
        .padding(horizontal = animatedHorizontalPadding.dp)
        .padding(bottom = animatedBottomPadding.dp)
        .height(animatedHeight.dp)
        .border(
            width = 1.dp,
            color = Color.White.copy(alpha = animatedBorderAlpha),
            shape = RoundedCornerShape(animatedCornerRadius.dp)
        )
        .clip(RoundedCornerShape(animatedCornerRadius.dp))
}


@Composable
fun ProgressButton() {
    var progress by remember { mutableStateOf(0.2f) }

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
            color = Color.Yellow,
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

@Composable
fun DownChevronButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(45.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .clickable {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun PlayButton() {
// Uncaught Kotlin exception: kotlin.native.internal.IrLinkageError: Function 'clickable' can not be called: No function found for symbol 'androidx.compose.foundation/clickable|clickable@androidx.compose.ui.Modifier(androidx.compose.foundation.interaction.MutableInteractionSource;androidx.compose.foundation.Indication?;kotlin.Boolean;kotlin.String?;androidx.compose.ui.semantics.Role?;kotlin.Function0<kotlin.Unit>){}[0]'
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(70.dp)
            .aspectRatio(1f)
            .background(color = Color.Black, shape = CircleShape)
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = "Play",
            tint = Color.White,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
fun ProgressBarWithLabels(elapsedTime: String, totalDuration: String, progress: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = elapsedTime,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = " | ",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Text(
                text = totalDuration,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
            color = Color.orange
        )
    }
}
