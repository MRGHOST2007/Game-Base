package ir.mrghost.gamebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import ir.mrghost.gamebase.screens.ChatScreen
import ir.mrghost.gamebase.screens.FavoritesScreen
import ir.mrghost.gamebase.screens.GameDetailScreen
import ir.mrghost.gamebase.screens.HomeScreen
import ir.mrghost.gamebase.screens.NewsScreen
import ir.mrghost.gamebase.screens.WebPageScreen
import ir.mrghost.gamebase.screens.ReviewsScreen
import ir.mrghost.gamebase.screens.SearchScreen
import ir.mrghost.gamebase.ui.theme.GameBaseTheme
import ir.mrghost.gamebase.utils.Utils
import kotlinx.coroutines.launch
import java.net.URLDecoder

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameBaseTheme(darkTheme = true, dynamicColor = false) {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "main") {
                    composable("main") {
                        MainScreen(navController)
                    }

                    composable(
                        "detail/{gameId}", arguments = listOf(
                            navArgument("gameId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val gameId = backStackEntry.arguments?.getLong("gameId") ?: 0L
                        GameDetailScreen(gameID = gameId, navController = navController)
                    }

                    composable(
                        "webPage/{webPageUrl}", arguments = listOf(
                            navArgument("webPageUrl") {
                                type = NavType.StringType
                                defaultValue = ""
                            })
                    ) { backStackEntry ->
                        val encodedUrl = backStackEntry.arguments?.getString("webPageUrl") ?: ""
                        if (encodedUrl.isNotBlank()) {
                            val decodedUrl = URLDecoder.decode(encodedUrl, "UTF-8")
                            WebPageScreen(decodedUrl)
                        }
                    }

                    composable(
                        "search?genre={genre}",
                        arguments = listOf(
                            navArgument("genre") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val genre = backStackEntry.arguments?.getString("genre")
                        SearchScreen(initialGenre = genre, navController = navController)
                    }
                }
            }
        }
    }

    @Composable
    fun MainScreen(navController: NavController) {
        val pagerState = rememberPagerState(pageCount = { 6 }, initialPage = 0)
        var searchGenre by remember { mutableStateOf<String?>(null) }
        val coroutine = rememberCoroutineScope()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            floatingActionButtonPosition = FabPosition.Center,
            floatingActionButton = {
                CustomBottomBarLayout(pagerState)
            }
        ) { paddingValues ->
            HomeScreensPager(
                pagerState = pagerState,
                navController = navController,
                onSeeMore = { genre ->
                    searchGenre = genre
                    coroutine.launch {
                        pagerState.animateScrollToPage(
                            1, animationSpec = spring(stiffness = Spring.StiffnessLow)
                        )
                    }
                },
                searchGenre = searchGenre,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }

    @Composable
    fun HomeScreensPager(
        pagerState: PagerState,
        navController: NavController,
        onSeeMore: (String?) -> Unit,
        searchGenre: String?,
        modifier: Modifier
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = modifier
        ) { page ->
            when (page) {
                0 -> HomeScreen(navController, onSeeMore)
                1 -> SearchScreen(initialGenre = searchGenre, navController = navController)
                2 -> FavoritesScreen(navController)
                3 -> ReviewsScreen(navController)
                4 -> NewsScreen(navController)
                5 -> ChatScreen(navController)
            }
        }
    }

    @Composable
    fun CustomBottomBarLayout(pagerState: PagerState) {
        val coroutine = rememberCoroutineScope()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            val isAiSelected = pagerState.currentPage == 5
            Surface(
                onClick = {
                    coroutine.launch {
                        pagerState.animateScrollToPage(
                            5, animationSpec = spring(stiffness = Spring.StiffnessLow)
                        )
                    }
                },
                shape = CircleShape,
                color = Color(0xEC141522),
                border = if (isAiSelected) Utils.NeonBorder else Utils.CustomBorder,
                shadowElevation = 12.dp,
                tonalElevation = 8.dp,
                modifier = Modifier.size(52.dp).visible(!isAiSelected)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ai_sparkle),
                        contentDescription = "AI Chat",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = CircleShape,
                color = Color(0xEC141522),
                border = Utils.CustomBorder,
                shadowElevation = 12.dp,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavItem(
                        iconRes = R.drawable.home_24,
                        label = "Home",
                        isSelected = pagerState.currentPage == 0,
                        onClick = {
                            coroutine.launch {
                                pagerState.animateScrollToPage(
                                    0, animationSpec = spring(stiffness = Spring.StiffnessLow)
                                )
                            }
                        }
                    )

                    NavItem(
                        iconRes = R.drawable.search_24,
                        label = "Search",
                        isSelected = pagerState.currentPage == 1,
                        onClick = {
                            coroutine.launch {
                                pagerState.animateScrollToPage(
                                    1, animationSpec = spring(stiffness = Spring.StiffnessLow)
                                )
                            }
                        }
                    )

                    NavItem(
                        iconRes = R.drawable.star_24,
                        label = "Favorites",
                        isSelected = pagerState.currentPage == 2,
                        onClick = {
                            coroutine.launch {
                                pagerState.animateScrollToPage(
                                    2, animationSpec = spring(stiffness = Spring.StiffnessLow)
                                )
                            }
                        }
                    )

                    NavItem(
                        iconRes = R.drawable.article_24,
                        label = "Reviews",
                        isSelected = pagerState.currentPage == 3,
                        onClick = {
                            coroutine.launch {
                                pagerState.animateScrollToPage(
                                    3, animationSpec = spring(stiffness = Spring.StiffnessLow)
                                )
                            }
                        }
                    )

                    NavItem(
                        iconRes = R.drawable.article_24,
                        label = "News",
                        isSelected = pagerState.currentPage == 4,
                        onClick = {
                            coroutine.launch {
                                pagerState.animateScrollToPage(
                                    4, animationSpec = spring(stiffness = Spring.StiffnessLow)
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    @Composable
    private fun NavItem(
        iconRes: Int,
        label: String,
        isSelected: Boolean,
        onClick: () -> Unit
    ) {
        val backgroundColor = if (isSelected) Color(0x33A855F7) else Color.Transparent
        val contentColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray

        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(100),
            color = backgroundColor,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(100))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}
