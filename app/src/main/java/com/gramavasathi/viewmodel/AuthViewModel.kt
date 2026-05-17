package com.gramavasathi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramavasathi.model.User
import com.gramavasathi.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for authentication (login/register).
 * Maps to UC-GV-01.
 */
class AuthViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * Register a new user with name, email, and role.
     * After registration, the user is automatically logged in.
     */
    fun register(name: String, email: String, role: String) {
        if (name.isBlank() || email.isBlank()) {
            _errorMessage.value = "Name and email are required"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            // Check if user already exists
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _currentUser.value = existing
                _isLoading.value = false
                return@launch
            }

            val user = User(name = name, email = email, role = role)
            val userId = repository.registerUser(user)
            if (userId.isNotEmpty()) {
                _currentUser.value = user.copy(userId = userId)
            } else {
                _errorMessage.value = "Registration failed. Please try again."
            }
            _isLoading.value = false
        }
    }

    /**
     * Simulated login — finds user by email.
     */
    fun login(email: String) {
        if (email.isBlank()) {
            _errorMessage.value = "Email is required"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val user = repository.getUserByEmail(email)
            if (user != null) {
                _currentUser.value = user
            } else {
                _errorMessage.value = "No account found. Please register first."
            }
            _isLoading.value = false
        }
    }

    /** Log out the current user. */
    fun logout() {
        _currentUser.value = null
    }

    /** Clear error message after it's been shown. */
    fun clearError() {
        _errorMessage.value = null
    }

    /** Toggle wishlist item and save to Firestore */
    fun toggleWishlist(homestayId: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val currentList = user.wishlistIds.toMutableList()
            if (currentList.contains(homestayId)) {
                currentList.remove(homestayId)
            } else {
                currentList.add(homestayId)
            }
            
            // Update local state immediately for UI responsiveness
            _currentUser.value = user.copy(wishlistIds = currentList)
            
            // Update Firestore
            repository.updateUser(user.userId, mapOf("wishlistIds" to currentList))
        }
    }
}
