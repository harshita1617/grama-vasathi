package com.gramavasathi.model

/**
 * Represents a homestay listing created by a host.
 * Maps to the "homestays" Firestore collection.
 */
data class Homestay(
    val id: String = "",
    val hostId: String = "",
    val name: String = "",
    val location: String = "",
    val state: String = "",
    val description: String = "",
    val activities: List<String> = emptyList(),
    val imageUrl: String = "",
    val readinessScore: Int = 0,
    val pricePerNight: Double = 500.0,
    val createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this(id = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "hostId" to hostId,
        "name" to name,
        "location" to location,
        "state" to state,
        "description" to description,
        "activities" to activities,
        "imageUrl" to imageUrl,
        "readinessScore" to readinessScore,
        "pricePerNight" to pricePerNight,
        "createdAt" to createdAt
    )
}
