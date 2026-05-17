package com.gramavasathi.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gramavasathi.ui.screens.*
import com.gramavasathi.viewmodel.*

data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: String
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val homestayViewModel: HomestayViewModel = viewModel()
    val bookingViewModel: BookingViewModel = viewModel()
    val checklistViewModel: ChecklistViewModel = viewModel()
    val chatViewModel: ChatViewModel = viewModel()

    val currentUser by authViewModel.currentUser.collectAsState()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    val mainRoutes = listOf(
        Screen.Explore.route, Screen.Wishlists.route,
        Screen.Trips.route, Screen.Messages.route, Screen.Profile.route
    )
    val showBottomBar = currentUser != null && currentRoute in mainRoutes

    val navItems = listOf(
        BottomNavItem("Explore", Icons.Filled.Search, Icons.Outlined.Search, Screen.Explore.route),
        BottomNavItem("Wishlists", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, Screen.Wishlists.route),
        BottomNavItem("Trips", Icons.Filled.CardTravel, Icons.Outlined.CardTravel, Screen.Trips.route),
        BottomNavItem("Messages", Icons.Filled.Message, Icons.Outlined.Message, Screen.Messages.route),
        BottomNavItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, Screen.Profile.route)
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Screen.Explore.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    item.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Explore.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            // Main 5 tabs
            composable(Screen.Explore.route) {
                HomeScreen(
                    homestayViewModel = homestayViewModel,
                    authViewModel = authViewModel,
                    onHomestayClick = { id -> navController.navigate(Screen.HomestayDetail.createRoute(id)) }
                )
            }
            composable(Screen.Wishlists.route) {
                WishlistScreen(
                    homestayViewModel = homestayViewModel,
                    authViewModel = authViewModel,
                    onExploreClick = {
                        navController.navigate(Screen.Explore.route) {
                            popUpTo(Screen.Explore.route) { inclusive = false }
                        }
                    },
                    onHomestayClick = { id -> 
                        navController.navigate(Screen.HomestayDetail.createRoute(id)) 
                    }
                )
            }
            composable(Screen.Trips.route) {
                TripsScreen(
                    bookingViewModel = bookingViewModel,
                    userId = currentUser?.userId ?: "",
                    onExploreClick = {
                        navController.navigate(Screen.Explore.route) {
                            popUpTo(Screen.Explore.route) { inclusive = false }
                        }
                    }
                )
            }
            composable(Screen.Messages.route) {
                MessagesScreen(
                    authViewModel = authViewModel,
                    chatViewModel = chatViewModel,
                    onChatClick = { chatId, homestayName -> 
                        val encodedName = java.net.URLEncoder.encode(homestayName, "UTF-8")
                        navController.navigate(Screen.Chat.createRoute(chatId, encodedName)) 
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onCulturalGuide = { navController.navigate(Screen.CulturalGuide.route) },
                    onChecklist = { navController.navigate(Screen.Checklist.route) },
                    onBookingHistory = { navController.navigate(Screen.Trips.route) },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // Sub-screens
            composable(
                route = Screen.HomestayDetail.route,
                arguments = listOf(navArgument("homestayId") { type = NavType.StringType })
            ) { backStackEntry ->
                val homestayId = backStackEntry.arguments?.getString("homestayId") ?: ""
                HomestayDetailScreen(
                    homestayViewModel = homestayViewModel,
                    bookingViewModel = bookingViewModel,
                    authViewModel = authViewModel,
                    homestayId = homestayId,
                    userId = currentUser?.userId ?: "",
                    userName = currentUser?.name ?: "",
                    onBack = { navController.popBackStack() },
                    onNavigateToChat = { hostId -> 
                        val homestayName = homestayViewModel.selectedHomestay.value?.name ?: "Homestay"
                        chatViewModel.getOrCreateChat(currentUser?.userId ?: "", homestayName) { chatId ->
                            val encodedName = java.net.URLEncoder.encode(homestayName, "UTF-8")
                            navController.navigate(Screen.Chat.createRoute(chatId, encodedName))
                        }
                    }
                )
            }
            composable(Screen.Checklist.route) {
                ChecklistScreen(
                    checklistViewModel = checklistViewModel,
                    onBack = { navController.popBackStack() },
                    onProceed = { navController.navigate(Screen.AddHomestay.route) }
                )
            }
            composable(Screen.AddHomestay.route) {
                AddHomestayScreen(
                    homestayViewModel = homestayViewModel,
                    hostId = currentUser?.userId ?: "",
                    readinessScore = 0,
                    onBack = { navController.popBackStack() },
                    onSuccess = {
                        navController.navigate(Screen.Explore.route) {
                            popUpTo(Screen.Explore.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.CulturalGuide.route) {
                CulturalGuideScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.BookingHistory.route) {
                BookingHistoryScreen(
                    bookingViewModel = bookingViewModel,
                    userId = currentUser?.userId ?: "",
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.Chat.route,
                arguments = listOf(
                    navArgument("chatId") { type = NavType.StringType },
                    navArgument("homestayName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
                val encodedName = backStackEntry.arguments?.getString("homestayName") ?: ""
                val homestayName = java.net.URLDecoder.decode(encodedName, "UTF-8")
                ChatScreen(
                    chatId = chatId,
                    homestayName = homestayName,
                    chatViewModel = chatViewModel,
                    currentUserId = currentUser?.userId ?: "",
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
