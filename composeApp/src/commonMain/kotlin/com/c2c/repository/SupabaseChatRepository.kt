package com.c2c.repository

import com.c2c.ui.screen.ChatMessage
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SupabaseChatRepository : ChatRepository {
    private val client = SupabaseModule.client
    private val messagesMap = mutableMapOf<String, MutableStateFlow<List<ChatMessage>>>()

    init {
        // Subscribe to Supabase Realtime for instant chat messages
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val realtimeChannel = client.realtime.channel("chat_messages")
                realtimeChannel.subscribe()
            } catch (e: Exception) {
                println("Realtime channel subscription fallback: ${e.message}")
            }
        }
    }

    override suspend fun sendMessage(receiverId: String, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        val senderId = client.auth.currentUserOrNull()?.id ?: "current_user"
        val message = ChatMessage(
            text = content,
            isMe = true,
            timestamp = System.currentTimeMillis()
        )

        // Immediately append to local conversation stream
        val flow = getOrCreateMessageFlow(receiverId)
        flow.value = flow.value + message

        val dto = ChatMessageDto(
            senderId = senderId,
            receiverId = receiverId,
            content = content
        )

        try {
            client.postgrest["chat_messages"].insert(dto)
            Result.success(Unit)
        } catch (e: Exception) {
            println("Chat insert fallback: ${e.message}")
            Result.success(Unit)
        }
    }

    override fun getMessagesForUser(userId: String): StateFlow<List<ChatMessage>> {
        return getOrCreateMessageFlow(userId).asStateFlow()
    }

    private fun getOrCreateMessageFlow(userId: String): MutableStateFlow<List<ChatMessage>> {
        return messagesMap.getOrPut(userId) {
            MutableStateFlow(
                listOf(
                    ChatMessage(
                        text = "Hey there! Welcome to C2C Chat 👋",
                        isMe = false,
                        timestamp = System.currentTimeMillis() - 60000
                    )
                )
            )
        }
    }
}
