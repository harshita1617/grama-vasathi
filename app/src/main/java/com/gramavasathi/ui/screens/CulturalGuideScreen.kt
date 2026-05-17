package com.gramavasathi.ui.screens

import androidx.compose.animation.animateContentSize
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
import androidx.compose.ui.unit.dp

/**
 * Cultural Guide screen (FR-GV-07).
 * Displays accordion-style guidelines for tourists about rural Indian customs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CulturalGuideScreen(onBack: () -> Unit) {
    val guideItems = remember { getCulturalGuideItems() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cultural Guide") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("🙏 Welcome to Rural India", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Understanding local customs and traditions will enrich your homestay experience. Here's a guide to help you connect with the community.", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            items(guideItems) { item -> GuideAccordion(item) }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

data class GuideItem(val emoji: String, val title: String, val points: List<String>)

@Composable
private fun GuideAccordion(item: GuideItem) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().animateContentSize().clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(item.emoji, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, "Toggle")
            }
            if (expanded) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                item.points.forEach { point ->
                    Row(Modifier.padding(vertical = 4.dp)) {
                        Text("•", Modifier.width(16.dp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(point, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

private fun getCulturalGuideItems() = listOf(
    GuideItem("🙏", "Greetings & Etiquette", listOf(
        "Greet elders with 'Namaste' (folded hands) as a sign of respect",
        "Remove footwear before entering homes and temples",
        "Accept food or gifts with the right hand or both hands",
        "Avoid pointing your feet at people or religious objects",
        "Ask permission before entering private areas of the home"
    )),
    GuideItem("👗", "Dress Code", listOf(
        "Wear modest clothing, especially in rural areas and temples",
        "Cover your shoulders and knees when visiting religious places",
        "Light cotton clothes are recommended for the warm climate",
        "Avoid overly flashy or revealing outfits to respect local norms"
    )),
    GuideItem("🍛", "Food & Dining", listOf(
        "Meals are often served on banana leaves or steel plates",
        "Eating with hands (right hand) is common and part of the experience",
        "Always try the local cuisine — it's fresh and home-cooked",
        "Inform your host about dietary restrictions in advance",
        "It's polite to finish all the food on your plate"
    )),
    GuideItem("🌾", "Village Life", listOf(
        "Wake up early — village life starts at sunrise",
        "Participate in daily activities like farming or cooking if invited",
        "Respect the pace of rural life — things move slower and that's okay",
        "Learn a few words in the local language — your hosts will appreciate it",
        "Embrace the simplicity — limited Wi-Fi is part of the digital detox"
    )),
    GuideItem("📸", "Photography", listOf(
        "Always ask permission before photographing people",
        "Avoid photographing inside temples without permission",
        "Don't photograph military or government installations",
        "Share your photos with the villagers — they love seeing themselves!",
        "Respect privacy, especially of women and children"
    )),
    GuideItem("🌿", "Environment", listOf(
        "Do not litter — carry your waste with you",
        "Use water sparingly as it may be a limited resource",
        "Avoid plucking flowers or plants without permission",
        "Respect wildlife and do not feed wild animals",
        "Use eco-friendly products when possible"
    ))
)
