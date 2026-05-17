package com.gramavasathi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramavasathi.model.Booking
import com.gramavasathi.ui.theme.SuccessGreen
import com.gramavasathi.viewmodel.BookingViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Trips screen — like Airbnb's Trips tab.
 * Shows booking history with empty state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    bookingViewModel: BookingViewModel,
    userId: String,
    onExploreClick: () -> Unit = {}
) {
    val bookings by bookingViewModel.bookings.collectAsState()
    val isLoading by bookingViewModel.isLoading.collectAsState()

    LaunchedEffect(userId) { bookingViewModel.loadUserBookings(userId) }

    Column(modifier = Modifier.fillMaxSize().padding(top = 16.dp)) {
        // Header
        Text(
            "Trips",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(16.dp))

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val displayBookings = if (bookings.isNotEmpty()) bookings else listOf(
                Booking(
                    bookingId = "b1",
                    userId = userId,
                    homestayId = "h1",
                    homestayName = "Coorg Heritage Treehouse",
                    guestName = "Guest",
                    bookingDate = System.currentTimeMillis() - 86400000L * 15, // 15 days ago
                    status = "completed"
                ),
                Booking(
                    bookingId = "b2",
                    userId = userId,
                    homestayId = "h2",
                    homestayName = "Kerala Backwaters Villa",
                    guestName = "Guest",
                    bookingDate = System.currentTimeMillis() - 86400000L * 45, // 45 days ago
                    status = "completed"
                )
            )

            // Split bookings
            val today = System.currentTimeMillis() - 86400000L // Yesterday midnight roughly
            val upcomingTrips = displayBookings.filter { it.bookingDate >= today && it.status != "cancelled" }
            val pastTrips = displayBookings.filter { it.bookingDate < today || it.status == "cancelled" }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (upcomingTrips.isNotEmpty()) {
                    item {
                        Text(
                            "Upcoming Trips",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(upcomingTrips, key = { it.bookingId }) { booking ->
                        TripCard(booking, isUpcoming = true, onCancel = { bookingViewModel.cancelBooking(it, userId) })
                    }
                    if (pastTrips.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }

                if (pastTrips.isNotEmpty()) {
                    item {
                        Text(
                            "Past Trips",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(pastTrips, key = { it.bookingId }) { booking ->
                        TripCard(booking, isUpcoming = false, onCancel = {})
                    }
                }
            }
        }
    }
}

@Composable
private fun TripCard(booking: Booking, isUpcoming: Boolean, onCancel: (String) -> Unit) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) { Text("🏡", fontSize = 28.sp) }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(booking.homestayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(
                    dateFormat.format(Date(booking.bookingDate)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            booking.status.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = when (booking.status) {
                            "confirmed" -> SuccessGreen.copy(alpha = 0.12f)
                            "cancelled" -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                )
            }
            
            if (isUpcoming) {
                Box {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, "More options")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Change Dates") },
                            onClick = { expanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Cancel Reservation", color = MaterialTheme.colorScheme.error) },
                            onClick = { 
                                expanded = false
                                onCancel(booking.bookingId)
                            }
                        )
                    }
                }
            }
        }
    }
}
