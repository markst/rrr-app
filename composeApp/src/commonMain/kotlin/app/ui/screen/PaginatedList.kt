package app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.theme.RRRRed
import app.ui.episode.StandardEpisodeItem
import app.viewmodel.LiveShowState
import app.viewmodel.OnDemandShowsState
import io.github.ahmad_hamwi.compose.pagination.PaginatedLazyVerticalGrid

@Composable
fun PaginatedList(
    liveShowState: LiveShowState,
    onDemandShowsState: OnDemandShowsState,
    modifier: Modifier = Modifier
) {
    PaginatedLazyVerticalGrid(
        paginationState = onDemandShowsState.paginationState,
        columns = GridCells.Adaptive(120.dp),
        firstPageProgressIndicator = {
            PaginatedLoadingIndicator()
        },
        newPageProgressIndicator = {
            PaginatedLoadingIndicator()
        },
        firstPageErrorIndicator = { e ->
            Text("First Page Error", color = Color.Black)
        },
        newPageErrorIndicator = { e ->
            Text("New Page Error", color = Color.Black)
        },
        firstPageEmptyIndicator = {
            Text("No Items Found", color = Color.Black)
        },
        newPageEmptyIndicator = {
            Text("No More Items", color = Color.Black)
        },
        modifier = modifier.background(Color.White),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 120.dp),
        content = {
            val items = onDemandShowsState.paginationState.allItems!!
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    OnAir(state = liveShowState)
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
            itemsIndexed(items) { _, item ->
                StandardEpisodeItem(state = item, onClick = item.onClick)
            }
        }
    )
}

@Composable
fun PaginatedLoadingIndicator(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp,
            color = Color.RRRRed
        )
    }
}
