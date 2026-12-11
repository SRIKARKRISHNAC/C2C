package com.c2c.repository

import com.c2c.model.ChatMessage
import com.c2c.model.ChatSessionState
import com.c2c.model.mergeChatMessages
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Instant

sealed interface ChatEvent {
    data class Connection(val connected: Boolean) : ChatEvent
    data class Message(val message: ChatMessage) : ChatEvent
}

/** Separates server I/O from synchronization so account isolation can be tested. */
interface ChatDataSource {
    fun signedInUserId(): String?
    fun observe(userId: String): Flow<ChatEvent>
    suspend fun history(userId: String): List<ChatMessage>
    suspend fun send(id: String, senderId: String, receiverId: String, content: String): ChatMessage
    suspend fun sendMedia(id: String, senderId: String, receiverId: String, content: String, mediaUrl: String, mediaType: String, viewMode: String): ChatMessage
    suspend fun updateViewStatus(id: String, newViewCount: Int, isExpired: Boolean): ChatMessage?
    suspend fun markRead(userId: String, peerId: String, ids: List<String>): List<ChatMessage>
}

class SupabaseChatRepository(
    private val source: ChatDataSource = SupabaseChatDataSource(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : ChatRepository {
    private val mutableState = MutableStateFlow(ChatSessionState())
    override val state: StateFlow<ChatSessionState> = mutableState.asStateFlow()
    private var sessionJob: Job? = null
    @Volatile private var generation = 0L
    private val refreshMutex = Mutex()

    override fun startSession(userId: String) {
        if (state.value.userId == userId && sessionJob?.isActive == true && source.signedInUserId() == userId) return
        stopSession()
        val epoch = generation
        if (source.signedInUserId() != userId) {
            mutableState.value = ChatSessionState(signInRequired = true)
            return
        }
        mutableState.value = ChatSessionState(userId = userId, isLoading = true)
        sessionJob = scope.launch {
            var retryDelay = 1_000L
            while (isActive && isCurrent(epoch, userId)) {
                try {
                    source.observe(userId).collect { event ->
                        if (!isCurrent(epoch, userId)) return@collect
                        when (event) {
                            is ChatEvent.Message -> merge(epoch, userId, listOf(event.message))
                            is ChatEvent.Connection -> {
                                mutableState.update { current ->
                                    if (current.userId != userId || generation != epoch) current
                                    else current.copy(isConnected = event.connected,
                                        error = if (event.connected) null else if (current.isConnected)
                                            "Connection interrupted. Reconnecting…" else current.error)
                                }
                                if (event.connected) {
                                    retryDelay = 1_000L
                                    launch { refresh() }
                                }
                            }
                        }
                    }
                    throw IllegalStateException("Live connection ended")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (!isCurrent(epoch, userId)) break
                    refresh()
                    mutableState.update {
                        if (it.userId == userId && generation == epoch)
                            it.copy(isConnected = false, isLoading = false,
                                error = "Live chat is unavailable. Reconnecting…") else it
                    }
                    delay(retryDelay)
                    retryDelay = (retryDelay * 2).coerceAtMost(30_000L)
                }
            }
        }
    }

    override fun stopSession() {
        generation++
        sessionJob?.cancel()
        sessionJob = null
        mutableState.value = ChatSessionState()
    }

    private fun isCurrent(epoch: Long, userId: String): Boolean =
        generation == epoch && state.value.userId == userId && source.signedInUserId() == userId

    private fun merge(epoch: Long, userId: String, incoming: List<ChatMessage>) {
        val relevant = incoming.filter { it.senderId == userId || it.receiverId == userId }
        mutableState.update {
            if (!isCurrent(epoch, userId) || it.userId != userId) it
            else it.copy(messages = mergeChatMessages(it.messages, relevant))
        }
    }

    override suspend fun refresh(): Result<Unit> {
        val userId = state.value.userId ?: return Result.failure(IllegalStateException("Sign in to chat."))
        val epoch = generation
        return refreshMutex.withLock {
            try {
                check(isCurrent(epoch, userId)) { "Sign in to chat." }
                mutableState.update { if (it.userId == userId && generation == epoch) it.copy(isLoading = true) else it }
                val history = source.history(userId)
                check(isCurrent(epoch, userId)) { "Account changed." }
                merge(epoch, userId, history)
                mutableState.update { if (it.userId == userId && generation == epoch)
                    it.copy(isLoading = false, error = if (it.isConnected) null else it.error) else it }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutableState.update { if (it.userId == userId && generation == epoch)
                    it.copy(isLoading = false, error = "Couldn’t load messages. Try again.") else it }
                Result.failure(e)
            }
        }
    }

    override suspend fun sendMessage(messageId: String, receiverId: String, content: String): Result<Unit> {
        val userId = state.value.userId ?: return Result.failure(IllegalStateException("Sign in to chat."))
        val epoch = generation
        return try {
            check(isCurrent(epoch, userId)) { "Sign in to chat." }
            require(receiverId != userId && content.isNotBlank()) { "Choose a person and enter a message." }
            val message = source.send(messageId, userId, receiverId, content)
            check(isCurrent(epoch, userId)) { "Account changed." }
            merge(epoch, userId, listOf(message))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendMediaMessage(
        messageId: String,
        receiverId: String,
        content: String,
        mediaUrl: String,
        mediaType: String,
        viewMode: String
    ): Result<Unit> {
        val userId = state.value.userId ?: return Result.failure(IllegalStateException("Sign in to chat."))
        val epoch = generation
        return try {
            check(isCurrent(epoch, userId)) { "Sign in to chat." }
            val message = source.sendMedia(messageId, userId, receiverId, content, mediaUrl, mediaType, viewMode)
            check(isCurrent(epoch, userId)) { "Account changed." }
            merge(epoch, userId, listOf(message))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateMessageViewCount(messageId: String, newViewCount: Int, isExpired: Boolean): Result<Unit> {
        val userId = state.value.userId ?: return Result.failure(IllegalStateException("Sign in to chat."))
        val epoch = generation
        return try {
            check(isCurrent(epoch, userId)) { "Sign in to chat." }
            val updated = source.updateViewStatus(messageId, newViewCount, isExpired)
            check(isCurrent(epoch, userId)) { "Account changed." }
            if (updated != null) {
                merge(epoch, userId, listOf(updated))
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markRead(peerId: String, messageIds: List<String>): Result<Unit> {
        val userId = state.value.userId ?: return Result.failure(IllegalStateException("Sign in to chat."))
        val epoch = generation
        val receivedIds = state.value.messages.filter {
            it.receiverId == userId && it.senderId == peerId && !it.isRead && it.id in messageIds
        }.map { it.id }
        if (receivedIds.isEmpty()) return Result.success(Unit)
        return try {
            check(isCurrent(epoch, userId)) { "Sign in to chat." }
            val readMessages = source.markRead(userId, peerId, receivedIds)
            check(isCurrent(epoch, userId)) { "Account changed." }
            merge(epoch, userId, readMessages)
            check(receivedIds.all { id -> readMessages.any { it.id == id && it.isRead } }) { "Read update failed." }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

private class SupabaseChatDataSource : ChatDataSource {
    private val client get() = SupabaseModule.client
    override fun signedInUserId(): String? = client.auth.currentUserOrNull()?.id

    override fun observe(userId: String): Flow<ChatEvent> = channelFlow {
        val channel = client.realtime.channel("chat-$userId-" + java.util.UUID.randomUUID())
        val changes = channel.postgresChangeFlow<PostgresAction>(schema = "public") { table = "chat_messages" }
        try {
            launch(start = CoroutineStart.UNDISPATCHED) {
                changes.collect { action ->
                    val dto = when (action) {
                        is PostgresAction.Insert -> action.decodeRecord<ChatMessageDto>()
                        is PostgresAction.Update -> action.decodeRecord<ChatMessageDto>()
                        else -> null
                    }
                    if (dto != null && (dto.senderId == userId || dto.receiverId == userId)) {
                        send(ChatEvent.Message(dto.toMessage()))
                    }
                }
            }
            launch(start = CoroutineStart.UNDISPATCHED) {
                var wasConnected = false
                channel.status.collect { status ->
                    val connected = status == RealtimeChannel.Status.SUBSCRIBED
                    send(ChatEvent.Connection(connected))
                    if (wasConnected && !connected) {
                        throw IllegalStateException("Live connection interrupted")
                    }
                    wasConnected = connected
                }
            }
            // Timeout is a connection failure, rather than cancellation of the entire session.
            try {
                withTimeout(15_000) { channel.subscribe(blockUntilSubscribed = true) }
            } catch (e: TimeoutCancellationException) {
                throw IllegalStateException("Live connection timed out", e)
            }
            awaitCancellation()
        } finally {
            withContext(NonCancellable) { withTimeoutOrNull(5_000) { client.realtime.removeChannel(channel) } }
        }
    }

    override suspend fun history(userId: String): List<ChatMessage> {
        // Fetch the full demo history even after it exceeds the server's per-request row limit.
        val messages = mutableListOf<ChatMessage>()
        var offset = 0L
        do {
            val page = client.postgrest["chat_messages"].select {
                filter { or { eq("sender_id", userId); eq("receiver_id", userId) } }
                order("created_at", Order.ASCENDING)
                order("id", Order.ASCENDING)
                range(offset, offset + 499)
            }.decodeList<ChatMessageDto>()
            messages.addAll(page.map { it.toMessage() })
            offset += page.size
        } while (page.isNotEmpty())
        return messages
    }

    private suspend fun find(id: String): ChatMessageDto? = client.postgrest["chat_messages"].select {
        filter { eq("id", id) }
    }.decodeSingleOrNull<ChatMessageDto>()

    override suspend fun send(id: String, senderId: String, receiverId: String, content: String): ChatMessage {
        val existing = find(id)
        val dto = existing ?: try {
            client.postgrest["chat_messages"].insert(
                mapOf("id" to id, "sender_id" to senderId, "receiver_id" to receiverId, "content" to content)
            ) { select() }.decodeSingle<ChatMessageDto>()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            find(id) ?: throw e
        }
        check(dto.senderId == senderId && dto.receiverId == receiverId && dto.content == content) {
            "Message ID belongs to a different message."
        }
        return dto.toMessage()
    }

    override suspend fun sendMedia(
        id: String,
        senderId: String,
        receiverId: String,
        content: String,
        mediaUrl: String,
        mediaType: String,
        viewMode: String
    ): ChatMessage {
        val contentToUse = content.ifBlank { if (mediaType == "video") "🎥 Video" else "📷 Photo" }
        val existing = find(id)
        if (existing != null) return existing.toMessage()

        return try {
            val dto = client.postgrest["chat_messages"].insert(
                mapOf(
                    "id" to id,
                    "sender_id" to senderId,
                    "receiver_id" to receiverId,
                    "content" to contentToUse,
                    "media_url" to mediaUrl,
                    "media_type" to mediaType,
                    "view_mode" to viewMode,
                    "view_count" to 0,
                    "is_expired" to false
                )
            ) { select() }.decodeSingle<ChatMessageDto>()
            dto.toMessage()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Supabase chat media send fallback: ${e.message}")
            ChatMessage(
                id = id,
                senderId = senderId,
                receiverId = receiverId,
                text = contentToUse,
                timestamp = System.currentTimeMillis(),
                isRead = false,
                mediaUrl = mediaUrl,
                mediaType = mediaType,
                viewMode = viewMode,
                viewCount = 0,
                isExpired = false
            )
        }
    }

    override suspend fun updateViewStatus(id: String, newViewCount: Int, isExpired: Boolean): ChatMessage? {
        return try {
            val dto = client.postgrest["chat_messages"].update(
                mapOf(
                    "view_count" to newViewCount,
                    "is_expired" to isExpired
                )
            ) {
                select()
                filter { eq("id", id) }
            }.decodeSingleOrNull<ChatMessageDto>()
            dto?.toMessage()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun markRead(userId: String, peerId: String, ids: List<String>): List<ChatMessage> {
        val updated = mutableListOf<ChatMessage>()
        // Bound URL length and returned rows when an account has a long unread history.
        for (batch in ids.chunked(100)) {
            updated += client.postgrest["chat_messages"].update(mapOf("is_read" to true)) {
                select()
                filter { eq("receiver_id", userId); eq("sender_id", peerId); isIn("id", batch) }
            }.decodeList<ChatMessageDto>().map { it.toMessage() }
        }
        return updated
    }
}

private fun ChatMessageDto.toMessage() = ChatMessage(
    id = requireNotNull(id), senderId = senderId, receiverId = receiverId, text = content,
    timestamp = Instant.parse(requireNotNull(createdAt)).toEpochMilliseconds(), isRead = isRead,
    mediaUrl = mediaUrl, mediaType = mediaType, viewMode = viewMode ?: "standard",
    viewCount = viewCount ?: 0, isExpired = isExpired ?: false
)
