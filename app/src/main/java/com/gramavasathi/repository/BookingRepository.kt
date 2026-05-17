package com.gramavasathi.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.gramavasathi.model.Booking
import kotlinx.coroutines.tasks.await

/**
 * Repository for Booking operations against Firebase Firestore.
 */
class BookingRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("bookings")

    suspend fun addBooking(booking: Booking): String {
        return try {
            val docRef = collection.add(booking.toMap()).await()
            docRef.id
        } catch (e: Exception) {
            Log.e("BookingRepo", "Error adding booking", e)
            ""
        }
    }

    suspend fun getBookingsByUser(userId: String): List<Booking> {
        return try {
            val snapshot = collection.whereEqualTo("userId", userId).get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Booking::class.java)?.copy(bookingId = doc.id)
            }
        } catch (e: Exception) {
            Log.e("BookingRepo", "Error fetching bookings", e)
            emptyList()
        }
    }

    suspend fun getBookingsByHomestay(homestayId: String): List<Booking> {
        return try {
            val snapshot = collection.whereEqualTo("homestayId", homestayId).get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Booking::class.java)?.copy(bookingId = doc.id)
            }
        } catch (e: Exception) {
            Log.e("BookingRepo", "Error fetching bookings by homestay", e)
            emptyList()
        }
    }

    suspend fun updateBookingStatus(bookingId: String, status: String): Boolean {
        return try {
            collection.document(bookingId).update("status", status).await()
            true
        } catch (e: Exception) {
            Log.e("BookingRepo", "Error updating booking status", e)
            false
        }
    }
}
