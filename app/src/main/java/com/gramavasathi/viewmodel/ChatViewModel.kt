package com.gramavasathi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramavasathi.model.Chat
import com.gramavasathi.model.Message
import com.gramavasathi.repository.ChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _userChats = MutableStateFlow<List<Chat>>(emptyList())
    val userChats: StateFlow<List<Chat>> = _userChats.asStateFlow()

    private val _currentMessages = MutableStateFlow<List<Message>>(emptyList())
    val currentMessages: StateFlow<List<Message>> = _currentMessages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadUserChats(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _userChats.value = repository.getUserChats(userId)
            _isLoading.value = false
        }
    }

    fun loadMessages(chatId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _currentMessages.value = repository.getChatMessages(chatId)
            _isLoading.value = false
        }
    }

    fun getOrCreateChat(userId: String, homestayName: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val chatId = repository.getOrCreateChat(userId, homestayName)
            if (chatId.isNotEmpty()) {
                loadUserChats(userId)
                onComplete(chatId)
            }
            _isLoading.value = false
        }
    }

    fun sendMessage(chatId: String, senderId: String, text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            // Optimistically update UI
            val tempMessage = Message(
                messageId = "temp_${System.currentTimeMillis()}",
                senderId = senderId,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            _currentMessages.value = _currentMessages.value + tempMessage
            
            // Send to Firestore
            val success = repository.sendMessage(chatId, senderId, text)
            if (success) {
                // Reload real messages to get correct IDs
                _currentMessages.value = repository.getChatMessages(chatId)
                
                // Update the user's chat list so the Messages tab reflects the latest message
                if (senderId != "host") {
                    loadUserChats(senderId)
                }
                
                // Simulate host reply
                simulateHostReply(chatId, text, senderId)
            } else {
                // Remove optimistic message on failure
                _currentMessages.value = _currentMessages.value.filter { it.messageId != tempMessage.messageId }
            }
        }
    }
    
    private fun simulateHostReply(chatId: String, userMessage: String, originalSenderId: String) {
        viewModelScope.launch {
            delay(1500) // 1.5 second delay for realism
            
            val replyText = when {
                userMessage.lowercase().contains("book") -> "We'd love to host you! The dates are currently available. Let me know if you need help with the booking process."
                userMessage.lowercase().contains("food") || userMessage.lowercase().contains("meal") -> "Yes, we provide authentic local meals! Breakfast is included, and lunch/dinner can be arranged."
                userMessage.lowercase().contains("location") || userMessage.lowercase().contains("address") -> "We are located about 5km from the main town center. I can arrange a pickup for you if needed."
                userMessage.lowercase().contains("wifi") || userMessage.lowercase().contains("internet") -> "Yes, we have high-speed WiFi available for guests."
                else -> "Thank you for reaching out! I'll be happy to help you with that. Is there anything else you'd like to know?"
            }
            
            repository.sendMessage(chatId, "host", replyText)
            _currentMessages.value = repository.getChatMessages(chatId)
            
            // Update the user's chat list again after host replies
            if (originalSenderId != "host") {
                loadUserChats(originalSenderId)
            }
        }
    }
}
