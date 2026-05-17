package com.gramavasathi.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Horizontal scrolling row of activity filter chips (FR-GV-05).
 * Shows an "All" chip plus one chip per activity.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityFilterChips(
    activities: List<String>,
    selectedActivity: String?,
    onActivitySelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // "All" chip to clear filter
        item {
            FilterChip(
                selected = selectedActivity == null,
                onClick = { onActivitySelected(null) },
                label = { Text("All") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }

        items(activities) { activity ->
            FilterChip(
                selected = selectedActivity == activity,
                onClick = {
                    onActivitySelected(if (selectedActivity == activity) null else activity)
                },
                label = { Text(activity) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}
