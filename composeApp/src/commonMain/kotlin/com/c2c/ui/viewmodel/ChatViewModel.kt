package com.c2c.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.c2c.repository.ChatRepository
import com.c2c.ui.screen.ChatMessage
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel(private val repository: ChatRepository) : ViewModel() {

    fun getMessagesForUser(userId: String): StateFlow<List<ChatMessage>> {
        return repository.getMessagesForUser(userId)
    }

    fun sendMessage(receiverId: String, content: String, onSuccess: () -> Unit = {}, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.sendMessage(receiverId, content).onSuccess {
                onSuccess()
            }.onFailure {
                onError(it.message ?: "Failed to send message")
            }
        }
    }
}
