package com.gramavasathi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gramavasathi.model.Experience
import com.gramavasathi.model.Homestay
import com.gramavasathi.model.LocalService
import com.gramavasathi.ui.theme.ScoreGold
import com.gramavasathi.viewmodel.HomestayViewModel

// ─────────────────────────────────────────────────────────────────────────────
// HomeScreen — Airbnb-style
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homestayViewModel: HomestayViewModel,
    authViewModel: com.gramavasathi.viewmodel.AuthViewModel,
    onHomestayClick: (String) -> Unit
) {
    val filteredHomestays by homestayViewModel.filteredHomestays.collectAsState()
    val filteredExperiences by homestayViewModel.filteredExperiences.collectAsState()
    val filteredServices by homestayViewModel.filteredServices.collectAsState()
    val isLoading by homestayViewModel.isLoading.collectAsState()
    val selectedFilter by homestayViewModel.selectedFilter.collectAsState()
    val selectedState by homestayViewModel.selectedState.collectAsState()
    val selectedCategory by homestayViewModel.selectedCategory.collectAsState()
    var showLocationPicker by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showGuestsPicker by remember { mutableStateOf(false) }
    var guestsCount by remember { mutableStateOf(0) }
    var datesText by remember { mutableStateOf("Add dates") }
    val dateRangePickerState = rememberDateRangePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val startMillis = dateRangePickerState.selectedStartDateMillis
                        val endMillis = dateRangePickerState.selectedEndDateMillis
                        if (startMillis != null && endMillis != null) {
                            val startCal = java.util.Calendar.getInstance().apply { timeInMillis = startMillis }
                            val endCal = java.util.Calendar.getInstance().apply { timeInMillis = endMillis }
                            val startDay = startCal.get(java.util.Calendar.DAY_OF_MONTH)
                            val startMonth = startCal.get(java.util.Calendar.MONTH) + 1
                            val endDay = endCal.get(java.util.Calendar.DAY_OF_MONTH)
                            val endMonth = endCal.get(java.util.Calendar.MONTH) + 1
                            datesText = "$startDay/$startMonth - $endDay/$endMonth"
                        } else if (startMillis != null) {
                            val startCal = java.util.Calendar.getInstance().apply { timeInMillis = startMillis }
                            val startDay = startCal.get(java.util.Calendar.DAY_OF_MONTH)
                            val startMonth = startCal.get(java.util.Calendar.MONTH) + 1
                            datesText = "$startDay/$startMonth"
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showGuestsPicker) {
        GuestsPickerDialog(
            initialGuests = guestsCount,
            onDismiss = { showGuestsPicker = false },
            onSave = { count -> 
                guestsCount = count
                showGuestsPicker = false
            }
        )
    }

    if (showLocationPicker) {
        LocationPickerDialog(
            states = homestayViewModel.availableStates,
            selectedState = selectedState,
            onStateSelected = { homestayViewModel.selectState(it); showLocationPicker = false },
            onDismiss = { showLocationPicker = false }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {

        // ── Top white area with search bar ──
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {

                // Airbnb-style 3-segment search bar card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(32.dp)),
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Where
                        Column(
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight()
                                .clickable { showLocationPicker = true }
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Where", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(
                                text = if (selectedState != null) selectedState!! else "Search destinations",
                                fontSize = 13.sp,
                                color = if (selectedState != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(modifier = Modifier.width(1.dp).fillMaxHeight(0.6f).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))

                        // When
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("When", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(
                                text = datesText,
                                fontSize = 13.sp,
                                color = if (datesText == "Add dates") MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(modifier = Modifier.width(1.dp).fillMaxHeight(0.6f).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))

                        // Who + Search button
                        Row(
                            modifier = Modifier
                                .weight(1.5f)
                                .fillMaxHeight()
                                .clickable { showGuestsPicker = true }
                                .padding(start = 16.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Who", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(
                                    text = if (guestsCount > 0) "$guestsCount guests" else "Add guests",
                                    fontSize = 13.sp,
                                    color = if (guestsCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            
                            val context = LocalContext.current
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    .clickable { 
                                        android.widget.Toast.makeText(context, "Searching best stays...", android.widget.Toast.LENGTH_SHORT).show()
                                        homestayViewModel.search(guestsCount, datesText != "Add dates")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ── Airbnb-style category icon chips (Stays / Experiences / Services) ──
                AirbnbCategoryChips(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { homestayViewModel.selectCategory(it) }
                )
            }
        }

        // ── Content ──
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                when (selectedCategory) {
                    "Stays" -> StaysAirbnbContent(
                        homestayViewModel = homestayViewModel,
                        authViewModel = authViewModel,
                        allHomestays = filteredHomestays,
                        states = homestayViewModel.availableStates,
                        selectedState = selectedState,
                        onHomestayClick = onHomestayClick,
                        onPickLocation = { showLocationPicker = true }
                    )
                    "Experiences" -> ExperiencesContent(filteredExperiences)
                    "Services" -> ServicesContent(filteredServices)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Airbnb Category Icon Chips
// ─────────────────────────────────────────────────────────────────────────────

data class AirbnbCategoryItem(val label: String, val emoji: String)

@Composable
fun AirbnbCategoryChips(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val items = listOf(
        AirbnbCategoryItem("Stays", "🏡"),
        AirbnbCategoryItem("Experiences", "🎭"),
        AirbnbCategoryItem("Services", "🛠️")
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEach { item ->
            val selected = item.label == selectedCategory
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onCategorySelected(item.label) }
                    .padding(bottom = 4.dp)
            ) {
                Text(item.emoji, fontSize = 26.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    item.label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .width(if (selected) 32.dp else 0.dp)
                        .background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(1.dp))
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Stays Content — Popular homes sections by state (like Airbnb)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun StaysAirbnbContent(
    homestayViewModel: HomestayViewModel,
    authViewModel: com.gramavasathi.viewmodel.AuthViewModel,
    allHomestays: List<Homestay>,
    states: List<String>,
    selectedState: String?,
    onHomestayClick: (String) -> Unit,
    onPickLocation: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val wishlistIds = currentUser?.wishlistIds ?: emptyList<String>()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        if (allHomestays.isEmpty()) {
            item {
                Box(
                    Modifier.fillParentMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                        Text("🏡", fontSize = 64.sp)
                        Spacer(Modifier.height(16.dp))
                        Text("Find your rural escape", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(
                            "Search destinations to see available homestays",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onPickLocation,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Search, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Start searching")
                        }
                    }
                }
            }
            return@LazyColumn
        }

        if (selectedState != null) {
            // VERTICAL LIST for a specific location
            item {
                Text(
                    text = "Stays in $selectedState",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }
            items(allHomestays, key = { it.id }) { homestay ->
                val isFavourited = wishlistIds.contains(homestay.id)
                AirbnbHomestayCard(
                    homestay = homestay,
                    isFavourited = isFavourited,
                    onFavouriteClick = { authViewModel.toggleWishlist(homestay.id) },
                    onClick = { onHomestayClick(homestay.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        } else {
            // HORIZONTAL SECTIONS grouped by state
            val groupedStays = mutableListOf<Pair<String, List<Homestay>>>()
            // First add the predefined states in order
            states.forEach { s ->
                val staysInState = allHomestays.filter { it.state == s }
                if (staysInState.isNotEmpty()) {
                    groupedStays.add(s to staysInState)
                }
            }
            // Then add any other locations at the bottom
            val otherStays = allHomestays.filter { it.state.isBlank() || it.state !in states }
            if (otherStays.isNotEmpty()) {
                groupedStays.add("Other Locations" to otherStays)
            }

            groupedStays.forEach { (state, stays) ->
                item(key = "header_$state") {
                    PopularSectionHeader(
                        title = "Popular homes in $state",
                        count = stays.size
                    )
                }
                item(key = "row_$state") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(stays, key = { it.id }) { homestay ->
                            val isFavourited = wishlistIds.contains(homestay.id)
                            AirbnbHomestayCard(
                                homestay = homestay,
                                isFavourited = isFavourited,
                                onFavouriteClick = { authViewModel.toggleWishlist(homestay.id) },
                                onClick = { onHomestayClick(homestay.id) },
                                modifier = Modifier.width(260.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun PopularSectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Show all",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(16.dp).padding(start = 4.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Airbnb-style Homestay Card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AirbnbHomestayCard(
    homestay: Homestay,
    isFavourited: Boolean,
    onFavouriteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        // Image with overlays
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(homestay.imageUrl.ifBlank { null })
                    .crossfade(true)
                    .build(),
                contentDescription = homestay.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // "Guest favourite" badge (top-left)
            if (homestay.readinessScore >= 80) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White
                ) {
                    Text(
                        "Guest favourite",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Heart icon (top-right)
            IconButton(
                onClick = onFavouriteClick,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    if (isFavourited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    null,
                    tint = if (isFavourited) MaterialTheme.colorScheme.primary else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Title row: name + rating
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = homestay.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, null, tint = Color.Black, modifier = Modifier.size(12.dp))
                Text(
                    " ${homestay.readinessScore / 20.0}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Location
        Text(
            text = "${homestay.location}, ${homestay.state}",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Activities line
        if (homestay.activities.isNotEmpty()) {
            Text(
                text = homestay.activities.take(2).joinToString(" · "),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Price
        Row {
            Text(
                text = "₹${homestay.pricePerNight.toInt()}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = " for 2 nights",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Experiences Content
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ExperiencesContent(experiences: List<Experience>) {
    if (experiences.isEmpty()) {
        AirbnbEmptyState("🎭", "No experiences yet", "Try selecting a location")
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        items(experiences, key = { it.id }) { exp -> ExperienceCard(exp) }
    }
}

@Composable
fun ExperienceCard(experience: Experience) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(52.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(getCategoryEmoji(experience.category), fontSize = 24.sp) }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(experience.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${experience.location}, ${experience.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(experience.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, Modifier.size(14.dp), tint = ScoreGold)
                    Text(" ${experience.rating}  · ${experience.durationHours}h  · ${experience.hostName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("₹${experience.pricePerPerson.toInt()}/person", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Services Content
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ServicesContent(services: List<LocalService>) {
    if (services.isEmpty()) {
        AirbnbEmptyState("🛠️", "No services yet", "Try selecting a location")
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        items(services, key = { it.id }) { svc -> ServiceCard(svc) }
    }
}

@Composable
fun ServiceCard(service: LocalService) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.size(52.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(getServiceEmoji(service.category), fontSize = 24.sp) }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(service.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${service.location}, ${service.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(service.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("by ${service.providerName}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                    Text(service.priceRange, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                if (service.available) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF2E7D32).copy(alpha = 0.1f)) {
                        Text("Available", fontSize = 12.sp, color = Color(0xFF2E7D32), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AirbnbEmptyState(emoji: String, title: String, subtitle: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text(emoji, fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun LocationPickerDialog(
    states: List<String>, selectedState: String?,
    onStateSelected: (String) -> Unit, onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text("📍", fontSize = 36.sp) },
        title = { Text("Select Location", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Choose a state to explore rural India", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(4.dp))
                states.forEach { state ->
                    val isSelected = state == selectedState
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onStateSelected(state) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(getStateEmoji(state), fontSize = 22.sp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(state, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                Text(getStateTagline(state), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Helpers
// ─────────────────────────────────────────────────────────────────────────────

// Keep these for backward compat with NavGraph old Home route
@Composable fun EmptyLocationState(onPickLocation: () -> Unit) { AirbnbEmptyState("📍", "Select a location", "Choose a state to explore") }
@Composable fun EmptyState(emoji: String, title: String, subtitle: String, onAction: () -> Unit) { AirbnbEmptyState(emoji, title, subtitle) }

private fun getStateEmoji(state: String) = when (state) {
    "Karnataka" -> "☕"; "Tamil Nadu" -> "🛕"; "Kerala" -> "🌴"
    "Rajasthan" -> "🏜️"; "Himachal Pradesh" -> "🏔️"; "West Bengal" -> "🎭"; else -> "📍"
}
private fun getStateTagline(state: String) = when (state) {
    "Karnataka" -> "Coffee, temples & Western Ghats"; "Tamil Nadu" -> "Heritage, temples & Chettinad"
    "Kerala" -> "Backwaters, spices & God's Own Country"; "Rajasthan" -> "Forts, desert & royal heritage"
    "Himachal Pradesh" -> "Mountains, valleys & adventure"; "West Bengal" -> "Culture, art & Sundarbans"; else -> ""
}
private fun getCategoryEmoji(cat: String) = when (cat) {
    "Cooking" -> "🍳"; "Heritage Walk" -> "🏛️"; "Art & Craft" -> "🎨"; "Adventure" -> "⛰️"
    "Boat Tour" -> "🚣"; "Farm Tour" -> "🌿"; "Music & Culture" -> "🎵"; else -> "✨"
}
private fun getServiceEmoji(cat: String) = when (cat) {
    "Guide" -> "🧭"; "Transport" -> "🚗"; "Food" -> "🍛"; "Wellness" -> "🧘"
    "Religious" -> "🛕"; "Entertainment" -> "🎶"; else -> "🛠️"
}

// ─────────────────────────────────────────────────────────────────────────────
// Guest Picker Dialog
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun GuestsPickerDialog(
    initialGuests: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var adults by remember { mutableStateOf(if (initialGuests > 0) initialGuests else 1) }
    var children by remember { mutableStateOf(0) }
    var infants by remember { mutableStateOf(0) }
    var pets by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Guests", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                GuestRow("Adults", "Age 13+", adults) { adults = it.coerceAtLeast(1) }
                HorizontalDivider()
                GuestRow("Children", "Ages 2-12", children) { children = it.coerceAtLeast(0) }
                HorizontalDivider()
                GuestRow("Infants", "Under 2", infants) { infants = it.coerceAtLeast(0) }
                HorizontalDivider()
                GuestRow("Pets", "Bringing a service animal?", pets) { pets = it.coerceAtLeast(0) }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(adults + children) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) { Text("Save") }
        },
        dismissButton = { 
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)) { Text("Cancel") } 
        }
    )
}

@Composable
fun GuestRow(title: String, subtitle: String, count: Int, onCountChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onCountChange(count - 1) },
                modifier = Modifier.size(32.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            ) { Icon(Icons.Default.Remove, null, modifier = Modifier.size(16.dp)) }
            
            Text(count.toString(), modifier = Modifier.width(32.dp), textAlign = TextAlign.Center, fontSize = 16.sp)
            
            IconButton(
                onClick = { onCountChange(count + 1) },
                modifier = Modifier.size(32.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            ) { Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp)) }
        }
    }
}
