package com.gramavasathi.model

/**
 * Represents a cultural experience offered in a village.
 * Maps to the "experiences" Firestore collection.
 */
data class Experience(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val state: String = "",
    val description: String = "",
    val hostName: String = "",
    val durationHours: Int = 2,
    val pricePerPerson: Double = 300.0,
    val category: String = "",
    val imageUrl: String = "",
    val maxGuests: Int = 6,
    val rating: Double = 4.5,
    val createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this(id = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "title" to title, "location" to location, "state" to state,
        "description" to description, "hostName" to hostName,
        "durationHours" to durationHours, "pricePerPerson" to pricePerPerson,
        "category" to category, "imageUrl" to imageUrl,
        "maxGuests" to maxGuests, "rating" to rating, "createdAt" to createdAt
    )
}
