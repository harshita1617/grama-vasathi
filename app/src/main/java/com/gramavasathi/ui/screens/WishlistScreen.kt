package com.gramavasathi.ui.screens

import androidx.compose.foundation.clickable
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

import com.gramavasathi.viewmodel.HomestayViewModel
import com.gramavasathi.model.Homestay
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import com.gramavasathi.ui.theme.ScoreGold

/**
 * Wishlists screen — save favourite homestays (like Airbnb Wishlists tab).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    homestayViewModel: HomestayViewModel,
    authViewModel: com.gramavasathi.viewmodel.AuthViewModel,
    onExploreClick: () -> Unit = {},
    onHomestayClick: (String) -> Unit = {}
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val wishlistIds = currentUser?.wishlistIds ?: emptyList()
    val allHomestays by homestayViewModel.filteredHomestays.collectAsState()
    val wishlistedHomestays = allHomestays.filter { wishlistIds.contains(it.id) }
    Column(modifier = Modifier.fillMaxSize().padding(top = 16.dp)) {
        // Header
        Text(
            text = "Wishlists",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(24.dp))

        if (wishlistedHomestays.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 40.dp)
                ) {
                    Text("❤️", fontSize = 64.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Create your first wishlist",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "As you explore rural homestays, tap the heart icon to save your favourites here.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("Start exploring", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(wishlistedHomestays, key = { it.id }) { homestay ->
                    WishlistCard(
                        homestay = homestay,
                        onClick = { onHomestayClick(homestay.id) },
                        onRemove = { authViewModel.toggleWishlist(homestay.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun WishlistCard(
    homestay: Homestay,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().height(140.dp).clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(homestay.imageUrl.ifBlank { null })
                    .crossfade(true).build(),
                contentDescription = homestay.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(140.dp).fillMaxHeight()
            )
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        homestay.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onRemove, modifier = Modifier.size(24.dp).offset(x = 8.dp, y = (-8).dp)) {
                        Icon(Icons.Default.Favorite, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("${homestay.location}, ${homestay.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, Modifier.size(14.dp), tint = ScoreGold)
                        Text(" ${homestay.readinessScore / 20.0}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Text("₹${homestay.pricePerNight.toInt()}/night", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
