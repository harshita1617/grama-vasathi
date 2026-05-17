package com.gramavasathi.model

/**
 * Represents a conversation between a user and a homestay host.
 * Maps to "chats" collection in Firestore.
 */
data class Chat(
    val chatId: String = "",
    val userId: String = "",
    val homestayName: String = "",
    val lastMessage: String = "",
    val timestamp: Long = 0L,
    val unread: Boolean = false
) {
    /** No-arg constructor required by Firestore deserialization. */
    constructor() : this(chatId = "")

    fun toMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "homestayName" to homestayName,
        "lastMessage" to lastMessage,
        "timestamp" to timestamp,
        "unread" to unread
    )
}

/**
 * Represents an individual message within a chat.
 * Maps to a sub-collection "messages" inside a specific chat document.
 */
data class Message(
    val messageId: String = "",
    val senderId: String = "", // "host" or userId
    val text: String = "",
    val timestamp: Long = 0L
) {
    /** No-arg constructor required by Firestore deserialization. */
    constructor() : this(messageId = "")

    fun toMap(): Map<String, Any> = mapOf(
        "senderId" to senderId,
        "text" to text,
        "timestamp" to timestamp
    )
}
