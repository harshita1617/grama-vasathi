package com.gramavasathi.model

/**
 * Represents a booking made by a guest for a homestay.
 * Maps to the "bookings" Firestore collection.
 */
data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val homestayId: String = "",
    val homestayName: String = "",
    val guestName: String = "",
    val bookingDate: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "confirmed" // "confirmed", "completed", "cancelled"
) {
    constructor() : this(bookingId = "")

    fun toMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "homestayId" to homestayId,
        "homestayName" to homestayName,
        "guestName" to guestName,
        "bookingDate" to bookingDate,
        "createdAt" to createdAt,
        "status" to status
    )
}
