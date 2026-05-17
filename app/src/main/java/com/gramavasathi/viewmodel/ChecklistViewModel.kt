package com.gramavasathi.viewmodel

import androidx.lifecycle.ViewModel
import com.gramavasathi.model.ChecklistData
import com.gramavasathi.model.ChecklistItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the Host Training Checklist (FR-GV-01, FR-GV-02).
 *
 * Maintains checklist state and calculates readiness score in real-time:
 *   Score = (Completed Items / Total Items) × 100
 */
class ChecklistViewModel : ViewModel() {

    private val _checklistItems = MutableStateFlow(ChecklistData.getDefaultItems())
    val checklistItems: StateFlow<List<ChecklistItem>> = _checklistItems.asStateFlow()

    private val _readinessScore = MutableStateFlow(0)
    val readinessScore: StateFlow<Int> = _readinessScore.asStateFlow()

    private val _isComplete = MutableStateFlow(false)
    val isComplete: StateFlow<Boolean> = _isComplete.asStateFlow()

    /** Toggle a checklist item and recalculate the readiness score. */
    fun toggleItem(itemId: String) {
        _checklistItems.value = _checklistItems.value.map { item ->
            if (item.id == itemId) item.copy(isCompleted = !item.isCompleted) else item
        }
        calculateScore()
    }

    /** Mark all items in a category as completed. */
    fun completeCategory(category: String) {
        _checklistItems.value = _checklistItems.value.map { item ->
            if (item.category == category) item.copy(isCompleted = true) else item
        }
        calculateScore()
    }

    /** Reset all checklist items to uncompleted. */
    fun resetChecklist() {
        _checklistItems.value = ChecklistData.getDefaultItems()
        _readinessScore.value = 0
        _isComplete.value = false
    }

    /**
     * Calculate readiness score using the formula from FR-GV-02:
     *   Score = (Completed Items / Total Items) × 100
     */
    private fun calculateScore() {
        val items = _checklistItems.value
        val completed = items.count { it.isCompleted }
        val total = items.size
        val score = if (total > 0) (completed * 100) / total else 0
        _readinessScore.value = score
        _isComplete.value = completed == total
    }

    /** Get the distinct categories in the checklist. */
    fun getCategories(): List<String> {
        return _checklistItems.value.map { it.category }.distinct()
    }

    /** Get items filtered by category. */
    fun getItemsByCategory(category: String): List<ChecklistItem> {
        return _checklistItems.value.filter { it.category == category }
    }
}
