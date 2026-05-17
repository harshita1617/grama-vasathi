package com.gramavasathi.model

/**
 * Represents a local service available in a village.
 * Maps to the "services" Firestore collection.
 */
data class LocalService(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val state: String = "",
    val description: String = "",
    val providerName: String = "",
    val category: String = "",
    val priceRange: String = "",
    val contactInfo: String = "",
    val imageUrl: String = "",
    val available: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this(id = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "title" to title, "location" to location, "state" to state,
        "description" to description, "providerName" to providerName,
        "category" to category, "priceRange" to priceRange,
        "contactInfo" to contactInfo, "imageUrl" to imageUrl,
        "available" to available, "createdAt" to createdAt
    )
}
