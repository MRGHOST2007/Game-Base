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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import ir.mrghost.gamebase.R
import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.utils.GameItem
import ir.mrghost.gamebase.utils.HeaderIcon
import ir.mrghost.gamebase.utils.ShimmerGameCard
import ir.mrghost.gamebase.utils.TypeGameView
import ir.mrghost.gamebase.utils.Utils
import ir.mrghost.gamebase.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    navController: NavController,
    onSeeMore: (String?) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val uiState by viewModel.uiState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()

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

        // Pull to Refresh Box Wrapping Content
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.refreshHomeScreenData() },
            modifier = Modifier.fillMaxSize()
        ) {
            if (uiState.isLoading) {
                // Shimmer Loading Skeleton Screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0D0E15))
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ShimmerGameCard(TypeGameView.Big)
                    ShimmerRow()
                    ShimmerRow()
                }
            } else if (uiState.error != null && uiState.topPagerGames.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(uiState.error ?: "Unable to load games", color = MaterialTheme.colorScheme.error)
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

    ListRows(viewModel = viewModel, navController = navController, onSeeMore = onSeeMore)
                }
            }
        }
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
private fun ListRows(viewModel: HomeViewModel, navController: NavController, onSeeMore: (String?) -> Unit) {
    val gameAwards by viewModel.gameAwards.collectAsState()
    val actionGames by viewModel.actionGames.collectAsState()
    val rpgGames by viewModel.rpgGames.collectAsState()
    val adventureGames by viewModel.adventureGames.collectAsState()
    val strategyGames by viewModel.strategyGames.collectAsState()
    val platformerGames by viewModel.platformerGames.collectAsState()

    GameSectionRow("GOTY & Game Awards 🏆", gameAwards, navController, onSeeMore, genreFilter = null)
    GameSectionRow("Action Packed ⚔️", actionGames, navController, onSeeMore, genreFilter = "Action")
    GameSectionRow("RPG & Quests 🗡️", rpgGames, navController, onSeeMore, genreFilter = "RPG")
    GameSectionRow("Adventure 🏹", adventureGames, navController, onSeeMore, genreFilter = "Adventure")
    GameSectionRow("Strategy & Tactics 🧠", strategyGames, navController, onSeeMore, genreFilter = "Strategy")
    GameSectionRow("Platformer Games 🍄", platformerGames, navController, onSeeMore, genreFilter = "Platformer")
}

@Composable
private fun GameSectionRow(
    title: String,
    games: List<Game>,
    navController: NavController,
    onSeeMore: (String?) -> Unit,
    genreFilter: String? = null
) {
    if (games.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Text(
                text = "See More >",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    onSeeMore(genreFilter)
                }
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(games, key = { it.id }) { game ->
                GameItem(game, TypeGameView.Compact, navController)
            }
        }
    }
}
