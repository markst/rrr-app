package app.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.viewmodel.EpisodeItemStateImpl
import coil3.compose.AsyncImage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Composable
fun EpisodeModule(
    state: EpisodeModuleState,
    modifier: Modifier = Modifier,
    onClick: (EpisodeItemState) -> Unit,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    CarouselFeedModule(
        modifier = modifier,
        contentPadding = contentPadding,
        title = { Text(text = state.title) },
        titleStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium)
    ) {
        state.items.forEach { episodeState ->
            when (state.episodeItemType) {
                EpisodeItemType.Standard -> StandardEpisodeItem(state = episodeState, onClick = { onClick(episodeState) }) //, onClick = episodeState.onClick)
                EpisodeItemType.Rich -> RichEpisodeItem(state = episodeState, onClick = { onClick(episodeState) }) //, onClick = episodeState.onClick)
            }
        }
    }
}

@Composable
fun CarouselFeedModule(
    title: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    titleSpacing: Dp = 8.dp,
    titleStyle: TextStyle,
    scrollState: ScrollState = rememberScrollState(),
    scrollEnabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    itemSpacing: Dp = 8.dp,
    content: @Composable RowScope.() -> Unit
) {
    FeedModule(
        modifier = modifier,
        title = title,
        titleSpacing = titleSpacing,
        titleStyle = titleStyle,
        contentPadding = contentPadding,
        content = {
            Carousel(
                scrollState = scrollState,
                scrollEnabled = scrollEnabled,
                contentPadding = contentPadding,
                itemSpacing = itemSpacing,
                items = content
            )
        }
    )
}

@Composable
fun Carousel(
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    scrollEnabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    itemSpacing: Dp = 8.dp,
    items: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .semantics(mergeDescendants = true) {}
            .horizontalScroll(state = scrollState, enabled = scrollEnabled)
            .padding(contentPadding)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            content = items
        )
    }
}

@Composable
fun FeedModule(
    title: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    titleSpacing: Dp = 8.dp,
    titleStyle: TextStyle,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    content: @Composable (PaddingValues) -> Unit
) {
    Column(
        modifier = modifier
            .semantics(mergeDescendants = true) {}
            .padding(contentPadding.vertical()),
        verticalArrangement = Arrangement.spacedBy(titleSpacing),
        horizontalAlignment = Alignment.Start
    ) {
        val titleAlign = when (Alignment.Start) {
            Alignment.CenterHorizontally -> TextAlign.Center
            Alignment.End -> TextAlign.End
            else -> TextAlign.Start
        }
        ProvideTextStyle(titleStyle.copy(textAlign = titleAlign)) {
            Row(
                modifier = Modifier
                    .semantics { heading() }
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom
            ) { title() }
        }

        content(contentPadding.horizontal())
    }
}

@Composable
private fun PaddingValues.horizontal(
    layoutDirection: LayoutDirection = LocalLayoutDirection.current
) = PaddingValues(
    start = calculateStartPadding(layoutDirection),
    end = calculateEndPadding(layoutDirection)
)

private fun PaddingValues.vertical() = PaddingValues(
    top = calculateTopPadding(),
    bottom = calculateBottomPadding()
)

// Define the EpisodeItemState data class
interface EpisodeItemState {
    val title: String
    val imageUri: String?
    val programTitle: String
    val type: String?
    val duration: Flow<DurationState>
    val hasBeenPlayed: Flow<Boolean>

    val onClick: () -> Unit
}

// Define the DurationState sealed class
sealed class DurationState {
    data class Total(val duration: Duration?) : DurationState()
}

enum class EpisodeItemType {
    Standard, Rich
}

@Immutable
data class EpisodeModuleState(
    val identifier: String,
    val title: String,
    val episodeItemType: EpisodeItemType,
    val items: List<EpisodeItemState>
) : FeedModuleState

sealed interface FeedModuleState

@Composable
fun StandardEpisodeItem(
    state: EpisodeItemState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(shape)
            .clickable(
                onClick = onClick,
                interactionSource = interactionSource,
                indication = ripple()
            )
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shape)
                .background(Color.Red)
        ) {
            AsyncImage(
                model = state.imageUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            ShowTypePill(
                label = state.type,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            )
        }

        Text(
            text = state.title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = state.programTitle,
            fontSize = 12.sp,
            color = Color.Gray,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )

        // Spacer to push bottom margin (if needed)
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
fun RichEpisodeItem(
    state: EpisodeItemState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .width(175.dp)
            .clip(shape)
            .clickable(
                onClick = onClick,
                interactionSource = interactionSource,
                indication = ripple()
            )
            .padding(horizontal = 8.dp)
    ) {
        Text(
            text = state.title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = state.programTitle,
            fontSize = 12.sp,
            color = Color.Gray,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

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

//// @Preview
//@Composable
//private fun EpisodeModulePreview() = MaterialTheme {
//    Surface {
//        EpisodeModule(
//            modifier = Modifier.padding(vertical = 16.dp),
//            state = EpisodeModuleState(
//                identifier = "episode-identifier",
//                title = "Episode Collection",
//                episodeItemType = EpisodeItemType.Standard,
//                items = List(10) {
//                    EpisodeItemStateImpl(
//                        title = "Episode Title that is really long and will get truncated at 3 lines, surely this time",
//                        imageUri = null,
//                        type = "Audio Archive",
//                        programTitle = "Program Title",
//                        duration = flowOf(DurationState.Total(65.toDuration(unit = DurationUnit.SECONDS))),
//                        hasBeenPlayed = flowOf(false),
////                        onClick = {}
//                    )
//                }
//            )
//        )
//    }
//}
