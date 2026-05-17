package com.gramavasathi.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.gramavasathi.model.Chat
import com.gramavasathi.model.Message
import kotlinx.coroutines.tasks.await

/**
 * Repository for Chat and Message operations against Firebase Firestore.
 */
class ChatRepository {

    private val db = FirebaseFirestore.getInstance()
    private val chatsCollection = db.collection("chats")

    /** Get or create a chat between a user and a homestay */
    suspend fun getOrCreateChat(userId: String, homestayName: String): String {
        return try {
            // Check if chat already exists
            val snapshot = chatsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("homestayName", homestayName)
                .limit(1)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                return snapshot.documents.first().id
            }

            // Create new chat
            val newChat = Chat(
                userId = userId,
                homestayName = homestayName,
                lastMessage = "",
                timestamp = System.currentTimeMillis()
            )
            val docRef = chatsCollection.add(newChat.toMap()).await()
            docRef.id
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error getting or creating chat", e)
            ""
        }
    }

    /** Fetch all chats for a specific user */
    suspend fun getUserChats(userId: String): List<Chat> {
        return try {
            val snapshot = chatsCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
                
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Chat::class.java)?.copy(chatId = doc.id)
            }.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error fetching user chats", e)
            emptyList()
        }
    }

    /** Fetch all messages for a specific chat */
    suspend fun getChatMessages(chatId: String): List<Message> {
        return try {
            val snapshot = chatsCollection.document(chatId)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .get()
                .await()
                
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Message::class.java)?.copy(messageId = doc.id)
            }
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error fetching messages", e)
            emptyList()
        }
    }

    /** Send a message in a chat and update the chat's lastMessage/timestamp */
    suspend fun sendMessage(chatId: String, senderId: String, text: String): Boolean {
        return try {
            val timestamp = System.currentTimeMillis()
            val message = Message(
                senderId = senderId,
                text = text,
                timestamp = timestamp
            )
            
            // Add message to sub-collection
            chatsCollection.document(chatId)
                .collection("messages")
                .add(message.toMap())
                .await()
                
            // Update parent chat
            chatsCollection.document(chatId).update(
                mapOf(
                    "lastMessage" to text,
                    "timestamp" to timestamp,
                    "unread" to (senderId != "host") // if user sends it, it's unread by host (for demo purposes)
                )
            ).await()
            
            true
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error sending message", e)
            false
        }
    }
}
