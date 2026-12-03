package com.zouviro.cs2wiki.presentation.navigation

import androidx.compose.animation.core.Spring

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zouviro.core.database.preferences.FavoritesPreferencesRepository
import com.zouviro.cs2wiki.presentation.explore.ExploreScreen
import com.zouviro.cs2wiki.presentation.explore.ExploreViewModel
import com.zouviro.cs2wiki.presentation.favorites.FavoritesScreen
import com.zouviro.cs2wiki.presentation.favorites.FavoritesViewModel
import com.zouviro.cs2wiki.presentation.home.HomeScreen
import com.zouviro.cs2wiki.presentation.settings.SettingsScreen
import com.zouviro.games.cs2.content.Cs2ContentRepository
import kotlinx.coroutines.launch

private data class NavigationItem(
    val route: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val symbol: String? = null
)

private val navigationItems = listOf(
    NavigationItem("home", "Home", icon = Icons.Filled.Home),
    NavigationItem("explore", "Explore", symbol = "⌕"),
    NavigationItem("favorites", "Favorites", icon = Icons.Filled.Favorite),
    NavigationItem("settings", "Settings", icon = Icons.Filled.Settings)
)

@Composable
fun Cs2Navigation(
    themeMode: String,
    accentColor: Int,
    onThemeModeChange: (String) -> Unit,
    onAccentColorChange: (Int) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val contentRepository = remember(context) {
        Cs2ContentRepository(context.applicationContext)
    }

    val favoritesRepository = remember(context) {
        FavoritesPreferencesRepository(context.applicationContext)
    }

    val favoriteIds by favoritesRepository.favoriteIds.collectAsState(
        initial = emptySet()
    )

    val exploreViewModel: ExploreViewModel = viewModel(
        factory = remember(contentRepository) {
            ExploreViewModel.factory(contentRepository)
        }
    )

    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = remember(favoritesRepository, contentRepository) {
            FavoritesViewModel.factory(
                favoritesRepository,
                contentRepository
            )
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val selectedIndex = navigationItems.indexOfFirst { item ->
        currentDestination?.hierarchy?.any {
            it.route == item.route
        } == true
    }.coerceAtLeast(0)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Cs2BottomNavigation(
                selectedIndex = selectedIndex,
                onItemSelected = { item ->
                    if (item.route == "favorites") {
                        exploreViewModel.clearSelection()

                        navController.navigate("favorites") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = false
                            }
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen()
            }

            composable("explore") {
                ExploreScreen(
                    viewModel = exploreViewModel,
                    favoriteIds = favoriteIds,
                    onFavoriteToggle = { id ->
                        coroutineScope.launch {
                            val currentState = exploreViewModel.uiState.value
                            val isRemovingFavorite = id in favoriteIds

                            favoritesRepository.toggleFavorite(id)

                            if (
                                isRemovingFavorite &&
                                currentState.openedFromFavorites &&
                                currentState.selectedItem?.id == id
                            ) {
                                exploreViewModel.clearSelection()

                                navController.navigate("favorites") {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                )
            }

            composable("favorites") {
                FavoritesScreen(
                    viewModel = favoritesViewModel,
                    onItemClick = { item ->
                        exploreViewModel.openItem(
                            item = item,
                            fromFavorites = true
                        )

                        navController.navigate("explore") {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("settings") {
                SettingsScreen(
                    themeMode = themeMode,
                    accentColor = accentColor,
                    onThemeModeChange = onThemeModeChange,
                    onAccentColorChange = onAccentColorChange
                )
            }
        }
    }
}

@Composable
private fun Cs2BottomNavigation(
    selectedIndex: Int,
    onItemSelected: (NavigationItem) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            val itemWidth = maxWidth / navigationItems.size

            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "Navigation indicator"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .height(54.dp)
                    .padding(horizontal = 5.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .align(Alignment.CenterStart)
            )

            Row(
                modifier = Modifier.fillMaxSize()
            ) {
                navigationItems.forEachIndexed { index, item ->
                    val selected = selectedIndex == index

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember {
                                    MutableInteractionSource()
                                },
                                indication = null
                            ) {
                                onItemSelected(item)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            val iconTint = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            if (item.icon != null) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = iconTint
                                )
                            } else {
                                Text(
                                    text = item.symbol.orEmpty(),
                                    fontSize = 24.sp,
                                    color = iconTint
                                )
                            }

                            Text(
                                text = item.title,
                                fontSize = 10.sp,
                                color = iconTint,
                                fontWeight = if (selected) {
                                    androidx.compose.ui.text.font.FontWeight.Bold
                                } else {
                                    androidx.compose.ui.text.font.FontWeight.Normal
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}