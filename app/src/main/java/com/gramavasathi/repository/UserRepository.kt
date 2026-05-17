package com.gramavasathi.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.gramavasathi.model.User
import kotlinx.coroutines.tasks.await

/**
 * Repository for User operations against Firebase Firestore.
 */
class UserRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("users")

    suspend fun registerUser(user: User): String {
        return try {
            val docRef = collection.add(user.toMap()).await()
            docRef.id
        } catch (e: Exception) {
            Log.e("UserRepo", "Error registering user", e)
            ""
        }
    }

    suspend fun getUserByEmail(email: String): User? {
        return try {
            val snapshot = collection.whereEqualTo("email", email).limit(1).get().await()
            snapshot.documents.firstOrNull()?.let { doc ->
                doc.toObject(User::class.java)?.copy(userId = doc.id)
            }
        } catch (e: Exception) {
            Log.e("UserRepo", "Error fetching user by email", e)
            null
        }
    }

    suspend fun getUserById(id: String): User? {
        return try {
            val doc = collection.document(id).get().await()
            doc.toObject(User::class.java)?.copy(userId = doc.id)
        } catch (e: Exception) {
            Log.e("UserRepo", "Error fetching user by id", e)
            null
        }
    }

    suspend fun updateUser(id: String, data: Map<String, Any>) {
        try {
            collection.document(id).update(data).await()
        } catch (e: Exception) {
            Log.e("UserRepo", "Error updating user", e)
        }
    }
}
