package com.c2c

import com.c2c.model.ChatMessage
import com.c2c.model.ChatParticipant
import com.c2c.repository.*
import kotlinx.coroutines.flow.*

internal fun message(id: String, sender: String = "bob", receiver: String = "alice",
                     time: Long = 100, read: Boolean = false) =
    ChatMessage(id, sender, receiver, "Message $id", time, read)

internal class FakeChatSource : ChatDataSource {
    var account: String? = "alice"
    val events = MutableSharedFlow<ChatEvent>(extraBufferCapacity = 16)
    val stored = mutableMapOf<String, ChatMessage>()
    val sendIds = mutableListOf<String>()
    val readRequests = mutableListOf<List<String>>()
    var historyCalls = 0
    var historyOverride: (suspend () -> List<ChatMessage>)? = null
    var beforeSend: (suspend () -> Unit)? = null
    var loseNextSendResponse = false
    var failReads = false

    override fun signedInUserId() = account
    override fun observe(userId: String): Flow<ChatEvent> = flow {
        emit(ChatEvent.Connection(true))
        emitAll(events)
    }
    override suspend fun history(userId: String): List<ChatMessage> {
        historyCalls++
        return historyOverride?.invoke() ?: stored.values.filter { it.senderId == userId || it.receiverId == userId }
    }
    override suspend fun send(id: String, senderId: String, receiverId: String, content: String): ChatMessage {
        sendIds += id
        beforeSend?.invoke()
        val saved = stored.getOrPut(id) { ChatMessage(id, senderId, receiverId, content, 100, false) }
        if (loseNextSendResponse) {
            loseNextSendResponse = false
            error("Response lost after commit")
        }
        return saved
    }
    override suspend fun markRead(userId: String, peerId: String, ids: List<String>): List<ChatMessage> {
        readRequests += ids
        check(!failReads) { "Network unavailable" }
        return ids.map { stored.getValue(it).copy(isRead = true).also { read -> stored[it] = read } }
    }
}

internal class FakePeople : UserRepository by MockUserRepository() {
    var people = listOf("alice", "bob", "carol", "dan", "eve").map { ChatParticipant(it, it) }
    var failure = false
    override suspend fun getChatParticipants(): Result<List<ChatParticipant>> =
        if (failure) Result.failure(IllegalStateException("Offline")) else Result.success(people)
}
