package com.gramavasathi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gramavasathi.model.Homestay
import com.gramavasathi.ui.theme.ScoreGold
import com.gramavasathi.viewmodel.BookingViewModel
import com.gramavasathi.viewmodel.HomestayViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomestayDetailScreen(
    homestayViewModel: HomestayViewModel,
    bookingViewModel: BookingViewModel,
    authViewModel: com.gramavasathi.viewmodel.AuthViewModel,
    homestayId: String,
    userId: String,
    userName: String,
    onBack: () -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    val homestay by homestayViewModel.selectedHomestay.collectAsState()
    val isLoading by homestayViewModel.isLoading.collectAsState()
    val bookingSuccess by bookingViewModel.bookingSuccess.collectAsState()
    
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showConfirmation by remember { mutableStateOf(false) }

    val currentUser by authViewModel.currentUser.collectAsState()
    val wishlistIds = currentUser?.wishlistIds ?: emptyList()
    val isFavourited = wishlistIds.contains(homestay?.id)

    LaunchedEffect(homestayId) { homestayViewModel.loadHomestayById(homestayId) }
    LaunchedEffect(bookingSuccess) {
        if (bookingSuccess) { showConfirmation = true; bookingViewModel.resetBookingSuccess() }
    }

    // Booking confirmation dialog
    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = { showConfirmation = false },
            icon = { Text("🎉", fontSize = 48.sp) },
            title = { Text("Booking Confirmed!", fontWeight = FontWeight.Bold) },
            text = { Text("Your stay at ${homestay?.name} has been booked successfully. It has been added to your Trips history.") },
            confirmButton = { TextButton(onClick = { showConfirmation = false; onBack() }) { Text("Great!") } }
        )
    }

    // Date picker dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = datePickerState.selectedDateMillis
                    showDatePicker = false
                    // Auto-book when date selected for this demo
                    if (selectedDateMillis != null && homestay != null) {
                        bookingViewModel.createBooking(userId, homestay!!.id, homestay!!.name, userName, selectedDateMillis!!)
                    }
                }) { Text("Confirm & Book") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }

    if (isLoading || homestay == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val hs = homestay!!

    Scaffold(
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().shadow(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp).navigationBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("₹${hs.pricePerNight.toInt()}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("per night", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { showDatePicker = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp).width(140.dp)
                    ) {
                        Text("Reserve", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
        ) {
            // Hero Image Header
            Box(
                modifier = Modifier.fillMaxWidth().height(300.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(hs.imageUrl.ifBlank { null }).crossfade(true).build(),
                    contentDescription = hs.name, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Top Action Bar Overlay
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.background(Color.White, CircleShape).size(36.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, "Back", modifier = Modifier.size(20.dp))
                    }
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconButton(
                            onClick = { /* Share */ },
                            modifier = Modifier.background(Color.White, CircleShape).size(36.dp)
                        ) {
                            Icon(Icons.Default.IosShare, "Share", modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = { authViewModel.toggleWishlist(hs.id) },
                            modifier = Modifier.background(Color.White, CircleShape).size(36.dp)
                        ) {
                            Icon(
                                if (isFavourited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                "Wishlist", 
                                tint = if (isFavourited) MaterialTheme.colorScheme.primary else Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Information Section
            Column(Modifier.padding(24.dp)) {
                Text(hs.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, lineHeight = 32.sp)
                Spacer(Modifier.height(8.dp))
                
                Text("${hs.location}, ${hs.state}", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(String.format("%.2f", hs.readinessScore / 20.0), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(" · ", fontWeight = FontWeight.Bold)
                    Text("14 reviews", textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline, fontSize = 15.sp)
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(24.dp))

                // Host Section & Chat
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Person, null, modifier = Modifier.padding(12.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("Hosted by Grama Host", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Superhost · 5 years hosting", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                
                Spacer(Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(16.dp))
                    Text("+91 98765 43210", fontSize = 15.sp)
                }
                
                Spacer(Modifier.height(16.dp))
                
                OutlinedButton(
                    onClick = { onNavigateToChat(hs.name) },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Message Host")
                }
                
                Spacer(Modifier.height(12.dp))
                
                OutlinedButton(
                    onClick = { authViewModel.toggleWishlist(hs.id) },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        if (isFavourited) Icons.Default.Favorite else Icons.Default.FavoriteBorder, 
                        null, 
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isFavourited) "Saved to Wishlist" else "Save to Wishlist")
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(24.dp))

                // Details & Availability
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EventAvailable, null, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Availability", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Available year-round. Best time to visit: Oct-Mar.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(24.dp))

                // Description
                if (hs.description.isNotBlank()) {
                    Text("About this place", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(hs.description, fontSize = 15.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(24.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(24.dp))
                }

                // Activities
                if (hs.activities.isNotEmpty()) {
                    Text("What this place offers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    hs.activities.forEach { activity ->
                        Row(modifier = Modifier.padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, null, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(16.dp))
                            Text(activity, fontSize = 15.sp)
                        }
                    }
                }
                
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
