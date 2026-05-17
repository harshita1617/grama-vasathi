package com.gramavasathi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramavasathi.model.Experience
import com.gramavasathi.model.Homestay
import com.gramavasathi.model.LocalService
import com.gramavasathi.repository.ExperienceRepository
import com.gramavasathi.repository.HomestayRepository
import com.gramavasathi.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for all home content — Stays, Experiences, Services.
 * Supports Airbnb-style category tabs + location + activity filtering.
 */
class HomestayViewModel : ViewModel() {

    private val homestayRepo = HomestayRepository()
    private val experienceRepo = ExperienceRepository()
    private val serviceRepo = ServiceRepository()

    // ── Stays ──
    private val _allHomestays = MutableStateFlow<List<Homestay>>(emptyList())
    private val _filteredHomestays = MutableStateFlow<List<Homestay>>(emptyList())
    val filteredHomestays: StateFlow<List<Homestay>> = _filteredHomestays.asStateFlow()

    // ── Experiences ──
    private val _allExperiences = MutableStateFlow<List<Experience>>(emptyList())
    private val _filteredExperiences = MutableStateFlow<List<Experience>>(emptyList())
    val filteredExperiences: StateFlow<List<Experience>> = _filteredExperiences.asStateFlow()

    // ── Services ──
    private val _allServices = MutableStateFlow<List<LocalService>>(emptyList())
    private val _filteredServices = MutableStateFlow<List<LocalService>>(emptyList())
    val filteredServices: StateFlow<List<LocalService>> = _filteredServices.asStateFlow()

    // ── UI State ──
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _selectedFilter = MutableStateFlow<String?>(null)
    val selectedFilter: StateFlow<String?> = _selectedFilter.asStateFlow()

    private val _selectedState = MutableStateFlow<String?>(null)
    val selectedState: StateFlow<String?> = _selectedState.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Stays")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedHomestay = MutableStateFlow<Homestay?>(null)
    val selectedHomestay: StateFlow<Homestay?> = _selectedHomestay.asStateFlow()

    private val _addSuccess = MutableStateFlow(false)
    val addSuccess: StateFlow<Boolean> = _addSuccess.asStateFlow()

    // ── Search State ──
    private val _searchGuests = MutableStateFlow(0)
    private val _searchHasDates = MutableStateFlow(false)

    // ── Wishlist ──
    private val _wishlistIds = MutableStateFlow<Set<String>>(emptySet())
    val wishlistIds: StateFlow<Set<String>> = _wishlistIds.asStateFlow()

    val availableStates = listOf(
        "Karnataka", "Tamil Nadu", "Kerala",
        "Rajasthan", "Himachal Pradesh", "West Bengal"
    )

    val allActivities = listOf(
        "Nature Walk", "Cooking", "Bird Watching", "Trekking",
        "Yoga", "Farming", "Pottery", "Folk Music",
        "Boat Ride", "Photography", "Temple Visit", "Stargazing",
        "Coffee Picking", "Camel Ride", "Fishing", "Cycling"
    )

    val categories = listOf("Stays", "Experiences", "Services")

    init { loadAllData() }

    /** Load all data from Firestore and seed if empty. */
    fun loadAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // Seed all collections if empty
                homestayRepo.seedIfEmpty()
                experienceRepo.seedIfEmpty()
                serviceRepo.seedIfEmpty()

                // Load all data
                _allHomestays.value = homestayRepo.getAllHomestays()
                _allExperiences.value = experienceRepo.getAllExperiences()
                _allServices.value = serviceRepo.getAllServices()

                applyFilters()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadHomestays() { loadAllData() }

    /** Switch between Stays / Experiences / Services tabs. */
    fun selectCategory(category: String) {
        _selectedCategory.value = category
        _selectedFilter.value = null
        applyFilters()
    }

    /** Select a state/location (BookMyShow-style picker). */
    fun selectState(state: String?) {
        _selectedState.value = state
        _selectedFilter.value = null
        applyFilters()
    }

    /** Filter by activity within selected state (Stays only). */
    fun filterByActivity(activity: String?) {
        _selectedFilter.value = activity
        applyFilters()
    }

    /** Apply all active filters. */
    private fun applyFilters() {
        val state = _selectedState.value
        val guests = _searchGuests.value
        val hasDates = _searchHasDates.value

        // Filter stays
        var stays = _allHomestays.value
        state?.let { s -> stays = stays.filter { it.state == s } }
        _selectedFilter.value?.let { a -> stays = stays.filter { it.activities.contains(a) } }
        
        // Mock filtering by guests and dates
        if (guests > 0) {
            stays = stays.filter { 
                // Mock capacity between 2 and 10 based on homestay name length
                val mockCapacity = (it.name.length % 9) + 2
                guests <= mockCapacity
            }
        }
        if (hasDates) {
            stays = stays.filter {
                // Mock availability: ~80% are available for the selected dates
                it.id.hashCode() % 5 != 0
            }
        }
        
        _filteredHomestays.value = stays

        // Filter experiences
        var exps = _allExperiences.value
        state?.let { s -> exps = exps.filter { it.state == s } }
        _filteredExperiences.value = exps

        // Filter services
        var svcs = _allServices.value
        state?.let { s -> svcs = svcs.filter { it.state == s } }
        _filteredServices.value = svcs
    }

    /** Search based on guests and dates, showing a loading indicator */
    fun search(guests: Int, hasDates: Boolean) {
        _searchGuests.value = guests
        _searchHasDates.value = hasDates
        
        viewModelScope.launch {
            _isLoading.value = true
            kotlinx.coroutines.delay(500) // Simulate network/search delay
            applyFilters()
            _isLoading.value = false
        }
    }

    fun loadHomestayById(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _selectedHomestay.value = homestayRepo.getHomestayById(id)
            _isLoading.value = false
        }
    }

    fun addHomestay(
        hostId: String, name: String, location: String,
        description: String, imageUrl: String,
        activities: List<String>, readinessScore: Int
    ) {
        if (name.isBlank() || location.isBlank()) {
            _errorMessage.value = "Name and location are required"; return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val homestay = Homestay(
                hostId = hostId, name = name, location = location,
                state = _selectedState.value ?: "Karnataka",
                description = description, imageUrl = imageUrl,
                activities = activities, readinessScore = readinessScore, pricePerNight = 800.0
            )
            val id = homestayRepo.addHomestay(homestay)
            if (id.isNotBlank()) { _addSuccess.value = true; loadAllData() }
            else { _errorMessage.value = "Failed to add homestay" }
            _isLoading.value = false
        }
    }

    fun resetAddSuccess() { _addSuccess.value = false }

    fun toggleWishlist(homestayId: String) {
        val current = _wishlistIds.value.toMutableSet()
        if (current.contains(homestayId)) {
            current.remove(homestayId)
        } else {
            current.add(homestayId)
        }
        _wishlistIds.value = current
    }

    fun getWishlistedHomestays(): List<Homestay> {
        val ids = _wishlistIds.value
        return _allHomestays.value.filter { ids.contains(it.id) }
    }
}
