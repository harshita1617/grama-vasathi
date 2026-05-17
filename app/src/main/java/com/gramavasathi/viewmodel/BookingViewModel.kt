package com.gramavasathi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramavasathi.model.Booking
import com.gramavasathi.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for booking operations (FR-GV-06).
 * Handles date selection, validation, and booking creation.
 */
class BookingViewModel : ViewModel() {

    private val repository = BookingRepository()

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private val _bookingSuccess = MutableStateFlow(false)
    val bookingSuccess: StateFlow<Boolean> = _bookingSuccess.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * Create a new booking after validating the date.
     * Invalid (past) dates produce an error — UC-GV-04 alternate flow.
     */
    fun createBooking(
        userId: String,
        homestayId: String,
        homestayName: String,
        guestName: String,
        bookingDateMillis: Long
    ) {
        // Validate: booking date must be in the future
        val today = System.currentTimeMillis()
        if (bookingDateMillis < today - 86_400_000) { // Allow same-day bookings
            _errorMessage.value = "Please select a future date for booking"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val booking = Booking(
                userId = userId,
                homestayId = homestayId,
                homestayName = homestayName,
                guestName = guestName,
                bookingDate = bookingDateMillis
            )

            val id = repository.addBooking(booking)
            if (id.isNotEmpty()) {
                _bookingSuccess.value = true
            } else {
                _errorMessage.value = "Booking failed. Please try again."
            }
            _isLoading.value = false
        }
    }

    /** Load all bookings for the current user. */
    fun loadUserBookings(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _bookings.value = repository.getBookingsByUser(userId)
            _isLoading.value = false
        }
    }

    /** Reset booking success flag after it's been consumed. */
    fun resetBookingSuccess() {
        _bookingSuccess.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }

    /** Cancel a booking and reload */
    fun cancelBooking(bookingId: String, userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val success = repository.updateBookingStatus(bookingId, "cancelled")
            if (success) {
                // Reload bookings
                _bookings.value = repository.getBookingsByUser(userId)
            } else {
                _errorMessage.value = "Failed to cancel booking"
            }
            _isLoading.value = false
        }
    }
}
