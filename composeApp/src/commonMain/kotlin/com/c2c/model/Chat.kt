package com.c2c.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatParticipant(
    val id: String,
    val username: String,
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null
) {
    val name: String get() = displayName?.takeIf { it.isNotBlank() } ?: username
}

data class ChatMessage(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val text: String,
    val timestamp: Long,
    val isRead: Boolean,
    val mediaUrl: String? = null,
    val mediaType: String? = null, // "image" or "video"
    val viewMode: String = "standard", // "standard", "view_once", "view_twice"
    val viewCount: Int = 0,
    val isExpired: Boolean = false
)

data class ConversationSummary(
    val participant: ChatParticipant,
    val latestMessage: ChatMessage?,
    val unreadCount: Int
)

data class ChatSessionState(
    val userId: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isConnected: Boolean = false,
    val signInRequired: Boolean = false
)

/** Realtime can overlap an HTTP snapshot. Reads are monotonic and IDs are unique. */
fun mergeChatMessages(current: List<ChatMessage>, incoming: List<ChatMessage>): List<ChatMessage> {
    val byId = current.associateBy { it.id }.toMutableMap()
    incoming.forEach { message ->
        byId[message.id] = message.copy(isRead = message.isRead || byId[message.id]?.isRead == true)
    }
    return byId.values.sortedWith(compareBy<ChatMessage> { it.timestamp }.thenBy { it.id })
}

fun conversationSummaries(
    participants: List<ChatParticipant>, messages: List<ChatMessage>, currentUserId: String
): List<ConversationSummary> = participants.distinctBy { it.id }.filter { it.id != currentUserId }.map { person ->
    val conversation = messages.filter {
        (it.senderId == currentUserId && it.receiverId == person.id) ||
            (it.receiverId == currentUserId && it.senderId == person.id)
    }
    ConversationSummary(person,
        conversation.maxWithOrNull(compareBy<ChatMessage> { it.timestamp }.thenBy { it.id }),
        conversation.count { it.receiverId == currentUserId && !it.isRead })
}.sortedWith(compareByDescending<ConversationSummary> { it.latestMessage != null }
    .thenByDescending { it.latestMessage?.timestamp }
    .thenBy { it.participant.name.lowercase() }.thenBy { it.participant.id })
