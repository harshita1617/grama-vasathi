package com.gramavasathi.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.unit.sp
import com.gramavasathi.model.ChecklistItem
import com.gramavasathi.ui.components.ReadinessScoreIndicator
import com.gramavasathi.ui.theme.Secondary
import com.gramavasathi.ui.theme.SuccessGreen
import com.gramavasathi.viewmodel.ChecklistViewModel

/**
 * Host Training Checklist screen (FR-GV-01, FR-GV-02).
 * Shows checklist items grouped by category with a real-time readiness score.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(
    checklistViewModel: ChecklistViewModel,
    onBack: () -> Unit,
    onProceed: () -> Unit
) {
    val items by checklistViewModel.checklistItems.collectAsState()
    val score by checklistViewModel.readinessScore.collectAsState()
    val isComplete by checklistViewModel.isComplete.collectAsState()
    val categories = remember { checklistViewModel.getCategories() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Host Training Checklist") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp) {
                Button(
                    onClick = onProceed,
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = score >= 70,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (score >= 70) SuccessGreen else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Icon(Icons.Default.CheckCircle, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (score >= 70) "Proceed to Add Homestay" else "Complete at least 70% to proceed", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Score indicator
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Readiness Score", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        ReadinessScoreIndicator(score = score)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = when {
                                score == 100 -> "🎉 Perfect! You're fully ready!"
                                score >= 70 -> "✅ Good! You meet the minimum requirements."
                                score >= 50 -> "⚠️ Almost there! Complete more items."
                                else -> "❌ Please complete more checklist items."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Checklist categories
            categories.forEach { category ->
                item {
                    Text(
                        text = getCategoryEmoji(category) + " " + category,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                val categoryItems = items.filter { it.category == category }
                items(categoryItems, key = { it.id }) { item ->
                    ChecklistItemCard(item = item, onToggle = { checklistViewModel.toggleItem(item.id) })
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChecklistItemCard(item: ChecklistItem, onToggle: () -> Unit) {
    val bgColor by animateColorAsState(
        if (item.isCompleted) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(300), label = "bg"
    )
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        onClick = onToggle
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = item.isCompleted, onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = Secondary))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (item.isCompleted) {
                Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(24.dp))
            }
        }
    }
}

private fun getCategoryEmoji(category: String): String = when (category) {
    "Hygiene" -> "🧼"
    "Safety" -> "🛡️"
    "Facilities" -> "🏠"
    "Hospitality" -> "🤝"
    else -> "📋"
}
