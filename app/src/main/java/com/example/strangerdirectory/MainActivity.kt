package com.example.strangerdirectory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.strangerdirectory.ui.theme.StrangerDirectoryTheme

private data class BottomNavItem(val title: String, val route: String, val icon: ImageVector)

private val bottomNavItems = listOf(
    BottomNavItem("База", "directory", Icons.Default.Home),
    BottomNavItem("Избранное", "favorites", Icons.Default.Favorite),
    BottomNavItem("Квиз", "quiz", Icons.AutoMirrored.Filled.Help),
    BottomNavItem("Карта", "map", Icons.Default.Map),
    BottomNavItem("Книги", "books", Icons.AutoMirrored.Filled.MenuBook),
    BottomNavItem("Профиль", "profile", Icons.Default.Person)
)

class MainActivity : ComponentActivity() {
    private val soundManager by lazy { SoundManager(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            StrangerDirectoryTheme(darkTheme = true, dynamicColor = false) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val showNavigation = bottomNavItems.any { it.route == currentRoute }

                Scaffold(
                    containerColor = Color(0xFF100D10),
                    bottomBar = {
                        if (showNavigation) {
                            NavigationBar(
                                containerColor = Color(0xFF1B171B),
                                contentColor = Color(0xFFF4EFF1)
                            ) {
                                bottomNavItems.forEach { item ->
                                    val isSelected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = {
                                            if (!isSelected) {
                                                navController.navigate(item.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },
                                        icon = { Icon(item.icon, contentDescription = item.title) },
                                        label = {
                                            Text(
                                                text = item.title,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color(0xFFFF8589),
                                            unselectedIconColor = Color(0xFFC0B4BA),
                                            selectedTextColor = Color(0xFFFF8589),
                                            unselectedTextColor = Color(0xFFC0B4BA),
                                            indicatorColor = Color(0xFF48212A)
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "directory",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("directory") {
                            MainDirectoryScreen(
                                onSettingsClick = { navController.navigate("settings") },
                                onEntityClick = { id -> navController.navigate("detail/$id") }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                onBackClick = { navController.popBackStack() },
                                isMusicEnabled = soundManager.isMusicEnabled,
                                onMusicEnabledChange = soundManager::updateMusicPreference
                            )
                        }
                        composable("detail/{entityId}") { entry ->
                            val id = entry.arguments?.getString("entityId")?.toIntOrNull()
                                ?: return@composable
                            DetailScreen(entityId = id, onBackClick = { navController.popBackStack() })
                        }
                        composable("favorites") {
                            FavoritesScreen(onEntityClick = { id -> navController.navigate("detail/$id") })
                        }
                        composable("quiz") { QuizScreen() }
                        composable("books") {
                            BooksScreen(onBookClick = { id -> navController.navigate("book_detail/$id") })
                        }
                        composable("book_detail/{bookId}") { entry ->
                            val id = entry.arguments?.getString("bookId")?.toIntOrNull()
                                ?: return@composable
                            BookDetailScreen(
                                bookId = id,
                                onBackClick = { navController.popBackStack() },
                                onReadClick = { bookId -> navController.navigate("reader/$bookId") }
                            )
                        }
                        composable("reader/{bookId}") { entry ->
                            val id = entry.arguments?.getString("bookId")?.toIntOrNull()
                                ?: return@composable
                            BookReaderScreen(bookId = id, onBackClick = { navController.popBackStack() })
                        }
                        composable("map") {
                            HawkinsMapScreen(onEntityClick = { id -> navController.navigate("detail/$id") })
                        }
                        composable("profile") { ProfileScreen() }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        soundManager.resumeMusic()
    }

    override fun onPause() {
        soundManager.pauseMusic()
        super.onPause()
    }

    override fun onDestroy() {
        soundManager.release()
        super.onDestroy()
    }
}
