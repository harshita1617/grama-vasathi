package com.gramavasathi.navigation

/**
 * Sealed class defining all navigation routes in the app.
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Explore : Screen("explore")
    /** Alias kept for backward compatibility — same route as Explore */
    object Home : Screen("explore")
    object Wishlists : Screen("wishlists")
    object Trips : Screen("trips")
    object Messages : Screen("messages")
    object Profile : Screen("profile")
    object AddHomestay : Screen("add_homestay")
    object HomestayDetail : Screen("homestay_detail/{homestayId}") {
        fun createRoute(homestayId: String) = "homestay_detail/$homestayId"
    }
    object Checklist : Screen("checklist")
    object CulturalGuide : Screen("cultural_guide")
    object BookingHistory : Screen("booking_history")
    object Chat : Screen("chat/{chatId}/{homestayName}") {
        fun createRoute(chatId: String, homestayName: String) = "chat/$chatId/$homestayName"
    }
}
