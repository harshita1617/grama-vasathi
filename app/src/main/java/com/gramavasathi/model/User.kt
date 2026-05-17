package com.gramavasathi.model

/**
 * Represents a user in the Grama-Vasathi system.
 * Maps to the "users" Firestore collection.
 */
data class User(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "guest", // "host" or "guest"
    val checklistCompleted: Boolean = false,
    val wishlistIds: List<String> = emptyList()
) {
    /** No-arg constructor required by Firestore deserialization. */
    constructor() : this(userId = "")

    fun toMap(): Map<String, Any> = mapOf(
        "name" to name,
        "email" to email,
        "role" to role,
        "checklistCompleted" to checklistCompleted,
        "wishlistIds" to wishlistIds
    )
}
