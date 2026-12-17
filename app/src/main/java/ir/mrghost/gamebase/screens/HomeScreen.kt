package ir.mrghost.gamebase.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ir.mrghost.gamebase.R
import ir.mrghost.gamebase.utils.GameItem
import ir.mrghost.gamebase.utils.HeaderIcon
import ir.mrghost.gamebase.utils.ShimmerGameCard
import ir.mrghost.gamebase.utils.TypeGameView
import ir.mrghost.gamebase.utils.Utils
import ir.mrghost.gamebase.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel()
) {
    val scrollState = rememberScrollState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val query by viewModel.query.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
    val selectedSortOption by viewModel.selectedSortOption.collectAsState()

    val sheetState = rememberModalBottomSheetState()
    var showFilterSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HeaderIcon()

        // Offline Network Status Banner
        AnimatedVisibility(visible = !isConnected) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFD32F2F))
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Offline Mode — Showing Cached Games",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Home Search Bar & Filter Button
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            TextField(
                value = query,
                onValueChange = { viewModel.updateQuery(it) },
                placeholder = { Text("Search games...") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.search_24),
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        Text(
                            text = "✕",
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .clickable { viewModel.updateQuery("") }
                        )
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    errorIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    errorContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .border(
                        Utils.CustomBorder,
                        shape = CircleShape
                    )
            )

            Spacer(Modifier.width(8.dp))

            // Filter Button
            Button(
                onClick = { showFilterSheet = true },
                modifier = Modifier
                    .size(56.dp)
                    .border(
                        Utils.CustomBorder,
                        shape = CircleShape
                    )
                    .clip(CircleShape),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = CircleShape,
                contentPadding = PaddingValues(12.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.filter_24),
                    contentDescription = "Filter",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Recent Searches History Chips
        if (query.isBlank() && recentSearches.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Searches",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Clear All",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { viewModel.clearSearchHistory() }
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    items(recentSearches) { recent ->
                        SuggestionChip(
                            onClick = { viewModel.updateQuery(recent.query) },
                            label = { Text(recent.query, style = MaterialTheme.typography.bodySmall) }
                        )
                    }
                }
            }
        }

        // Pull to Refresh Box Wrapping Content
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshHomeScreenData() },
            modifier = Modifier.fillMaxSize()
        ) {
            // Content Area: Search Results or Categories
            if (query.isNotBlank()) {
                if (isSearching) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (searchResults.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No games found for \"$query\"",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 100.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = searchResults,
                            key = { it.id }
                        ) { game ->
                            GameItem(game, TypeGameView.Big, navController)
                        }

                        item {
                            HorizontalDivider(thickness = 80.dp, color = Color.Transparent)
                        }
                    }
                }
            } else if (isLoading) {
                // Shimmer Loading Skeleton Screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ShimmerGameCard(TypeGameView.Big)
                    ShimmerRow()
                    ShimmerRow()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 16.dp, end = 16.dp, bottom = 128.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TopPager(viewModel = viewModel, navController = navController)
                    }

                    ListRows(viewModel = viewModel, navController = navController)
                }
            }
        }
    }

    // Filter & Sort Bottom Sheet
    if (showFilterSheet) {
        FilterBottomSheet(
            sheetState = sheetState,
            currentSort = selectedSortOption,
            onDismiss = { showFilterSheet = false },
            onSortSelected = { sortOption ->
                viewModel.updateSortOption(sortOption)
                showFilterSheet = false
            }
        )
    }
}

@Composable
private fun ShimmerRow() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Gray.copy(alpha = 0.3f))
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(3) {
                ShimmerGameCard(TypeGameView.Compact)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheet(
    sheetState: SheetState,
    currentSort: String,
    onDismiss: () -> Unit,
    onSortSelected: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Sort Games By",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            val sortOptions = listOf(
                "-rating" to "⭐ Highest Rated",
                "-metacritic" to "🟢 Metacritic Score",
                "-released" to "📅 Latest Release Year"
            )

            sortOptions.forEach { (key, label) ->
                val selected = currentSort == key
                FilterChip(
                    selected = selected,
                    onClick = { onSortSelected(key) },
                    label = {
                        Text(
                            text = label,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    },
                    shape = CircleShape,
                    border = if (selected) FilterChipDefaults.filterChipBorder(
                        selectedBorderColor = Color.Transparent,
                        enabled = true,
                        selected = selected
                    ) else Utils.CustomBorder,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TopPager(viewModel: HomeViewModel, navController: NavController) {
    val topPagerGames by viewModel.topPagerGames.collectAsState()

    if (topPagerGames.isEmpty()) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { topPagerGames.size }
    )

    Box(
        Modifier
            .width(320.dp)
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        HorizontalPager(pagerState, modifier = Modifier.fillMaxSize()) { page ->
            GameItem(topPagerGames[page], TypeGameView.Big, navController = navController)
        }
    }

    LaunchedEffect(topPagerGames) {
        if (topPagerGames.isNotEmpty()) {
            while (true) {
                delay(3000)
                if (pagerState.pageCount > 0) {
                    val nextPage = (pagerState.currentPage + 1) % pagerState.pageCount
                    pagerState.animateScrollToPage(
                        nextPage,
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    )
                }
            }
        }
    }
}

@Composable
private fun ListRows(viewModel: HomeViewModel, navController: NavController) {
    val gameAwards by viewModel.gameAwards.collectAsState()
    val actionGames by viewModel.actionGames.collectAsState()
    val rpgGames by viewModel.rpgGames.collectAsState()
    val adventureGames by viewModel.adventureGames.collectAsState()
    val strategyGames by viewModel.strategyGames.collectAsState()
    val platformerGames by viewModel.platformerGames.collectAsState()

    if (gameAwards.isNotEmpty()) {
        Text(
            text = "Game Awards & Metacritic Hits",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                items = gameAwards,
                key = { it.id }
            ) { game ->
                GameItem(game, TypeGameView.Compact, navController)
            }
        }
    }

    if (actionGames.isNotEmpty()) {
        Text(
            text = "Action & Shooters",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = actionGames,
                key = { it.id }
            ) { game ->
                GameItem(game, TypeGameView.Compact, navController)
            }
        }
    }

    if (rpgGames.isNotEmpty()) {
        Text(
            text = "RPGs & Fantasy",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = rpgGames,
                key = { it.id }
            ) { game ->
                GameItem(game, TypeGameView.Compact, navController)
            }
        }
    }

    if (adventureGames.isNotEmpty()) {
        Text(
            text = "Adventure & Exploration",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = adventureGames,
                key = { it.id }
            ) { game ->
                GameItem(game, TypeGameView.Compact, navController)
            }
        }
    }

    if (strategyGames.isNotEmpty()) {
        Text(
            text = "Strategy & Tactics",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = strategyGames,
                key = { it.id }
            ) { game ->
                GameItem(game, TypeGameView.Compact, navController)
            }
        }
    }

    if (platformerGames.isNotEmpty()) {
        Text(
            text = "Platformers & Indie",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = platformerGames,
                key = { it.id }
            ) { game ->
                GameItem(game, TypeGameView.Compact, navController)
            }
        }
    }
}
