package app.ui.episode

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState

@Composable
fun EpisodeModule(
    state: EpisodeModuleState,
    modifier: Modifier = Modifier,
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
                EpisodeItemType.Standard -> StandardEpisodeItem(state = episodeState, onClick = episodeState.onClick)
                EpisodeItemType.Rich -> RichEpisodeItem(state = episodeState, onClick = episodeState.onClick)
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
