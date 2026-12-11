package com.c2c.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.c2c.model.*
import com.c2c.repository.ChatRepository
import com.c2c.repository.UserRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID

data class ChatUiState(
    val userId: String? = null,
    val conversations: List<ConversationSummary> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val isLoadingPeople: Boolean = false,
    val isLoadingMessages: Boolean = false,
    val peopleError: String? = null,
    val messageError: String? = null,
    val readError: String? = null,
    val sendError: String? = null,
    val sendingPeer: String? = null,
    val signInRequired: Boolean = false,
    val drafts: Map<String, String> = emptyMap()
)

private data class ChatLocalState(
    val userId: String? = null,
    val people: List<ChatParticipant> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val readError: String? = null,
    val sendError: String? = null,
    val sendingPeer: String? = null,
    val drafts: Map<String, String> = emptyMap()
)

class ChatViewModel(
    private val repository: ChatRepository,
    private val users: UserRepository,
    // Tests supply their own scope; production uses the lifecycle-owned ViewModel scope.
    testScope: CoroutineScope? = null
) : ViewModel() {
    private val scope = testScope ?: viewModelScope
    private val local = MutableStateFlow(ChatLocalState())
    private var epoch = 0L
    private var refreshJob: Job? = null
    private var sendJob: Job? = null
    private var readJob: Job? = null
    private var visiblePeer: String? = null
    private var failedReadIds: List<String> = emptyList()
    private data class PendingSend(val id: String, val text: String)
    private val pending = mutableMapOf<String, PendingSend>()

    val state: StateFlow<ChatUiState> = combine(local, repository.state) { own, remote ->
        val messages = if (own.userId != null && remote.userId == own.userId) remote.messages else emptyList()
        ChatUiState(
            userId = own.userId,
            conversations = own.userId?.let { conversationSummaries(own.people, messages, it) } ?: emptyList(),
            messages = messages,
            isLoadingPeople = own.loading,
            isLoadingMessages = remote.isLoading,
            peopleError = own.error,
            messageError = remote.error,
            readError = own.readError,
            sendError = own.sendError,
            sendingPeer = own.sendingPeer,
            signInRequired = remote.signInRequired,
            drafts = own.drafts
        )
    }.stateIn(scope, SharingStarted.Eagerly, ChatUiState())

    init {
        scope.launch { repository.state.collect { markVisibleMessagesRead() } }
    }

    fun bindUser(userId: String?) {
        if (userId == local.value.userId) return
        epoch++
        refreshJob?.cancel()
        sendJob?.cancel()
        readJob?.cancel()
        refreshJob = null
        sendJob = null
        readJob = null
        visiblePeer = null
        pending.clear()
        failedReadIds = emptyList()
        repository.stopSession()
        local.value = ChatLocalState(userId = userId, loading = userId != null)
        if (userId != null) {
            repository.startSession(userId)
            refresh()
        }
    }

    fun refresh() {
        val userId = local.value.userId ?: return
        if (refreshJob?.isActive == true) return
        repository.startSession(userId)
        if (repository.state.value.signInRequired) {
            local.update { it.copy(loading = false) }
            return
        }
        val requestEpoch = epoch
        failedReadIds = emptyList()
        local.update { it.copy(loading = true, error = null, readError = null) }
        refreshJob = scope.launch {
            val people = users.getChatParticipants()
            if (epoch != requestEpoch) return@launch
            people.fold(
                onSuccess = { list -> local.update {
                    it.copy(people = list.distinctBy { person -> person.id }.filter { person -> person.id != userId },
                        loading = false, error = null)
                } },
                onFailure = { local.update { it.copy(loading = false, error = "Couldn’t load people. Try again.") } }
            )
            repository.refresh()
            if (epoch == requestEpoch) markVisibleMessagesRead()
        }
    }

    fun setConversationVisible(peerId: String, visible: Boolean) {
        if (visible) {
            visiblePeer = peerId
            failedReadIds = emptyList()
            markVisibleMessagesRead()
        } else if (visiblePeer == peerId) {
            visiblePeer = null
            readJob?.cancel()
            readJob = null
        }
    }

    private fun markVisibleMessagesRead() {
        val peer = visiblePeer ?: return
        val userId = local.value.userId ?: return
        val remote = repository.state.value
        if (remote.userId != userId || readJob?.isActive == true) return
        val ids = remote.messages.filter {
            it.senderId == peer && it.receiverId == userId && !it.isRead
        }.map { it.id }
        if (ids.isEmpty() || ids == failedReadIds) return
        val requestEpoch = epoch
        // Assign the job before it can run on Main.immediate and observe its own state update.
        readJob = scope.launch(start = CoroutineStart.LAZY) {
            val result = repository.markRead(peer, ids)
            if (requestEpoch != epoch) return@launch
            if (result.isFailure) failedReadIds = ids
            local.update { it.copy(readError = if (result.isFailure) "Couldn’t update unread messages. Try again." else null) }
            readJob = null
            if (result.isSuccess) markVisibleMessagesRead()
        }
        readJob?.start()
    }

    fun updateDraft(peerId: String, text: String) {
        if (local.value.sendingPeer == peerId) return
        local.update { it.copy(drafts = it.drafts + (peerId to text), sendError = null) }
    }

    fun sendMessage(peerId: String) {
        val userId = local.value.userId ?: return
        val text = local.value.drafts[peerId].orEmpty()
        if (text.isBlank() || sendJob?.isActive == true || repository.state.value.signInRequired) return
        if (local.value.people.none { it.id == peerId } || repository.state.value.userId != userId) return
        val attempt = pending[peerId]?.takeIf { it.text == text } ?: PendingSend(UUID.randomUUID().toString(), text)
            .also { pending[peerId] = it }
        val requestEpoch = epoch
        local.update { it.copy(sendingPeer = peerId, sendError = null) }
        sendJob = scope.launch {
            val result = repository.sendMessage(attempt.id, peerId, text)
            if (requestEpoch != epoch) return@launch
            if (result.isSuccess) pending.remove(peerId)
            local.update { it.copy(
                sendingPeer = null,
                sendError = if (result.isFailure) "Message wasn’t confirmed. Tap send to retry." else null,
                drafts = if (result.isSuccess) it.drafts - peerId else it.drafts
            ) }
        }
    }

    fun sendMediaMessage(
        peerId: String,
        mediaUrl: String,
        mediaType: String,
        viewMode: String,
        caption: String = ""
    ) {
        val userId = local.value.userId ?: return
        if (sendJob?.isActive == true || repository.state.value.signInRequired) return
        val messageId = UUID.randomUUID().toString()
        val requestEpoch = epoch
        local.update { it.copy(sendingPeer = peerId, sendError = null) }
        sendJob = scope.launch {
            val result = repository.sendMediaMessage(
                messageId = messageId,
                receiverId = peerId,
                content = caption,
                mediaUrl = mediaUrl,
                mediaType = mediaType,
                viewMode = viewMode
            )
            if (requestEpoch != epoch) return@launch
            local.update { it.copy(
                sendingPeer = null,
                sendError = if (result.isFailure) "Media message wasn’t confirmed. Tap send to retry." else null
            ) }
        }
    }

    fun recordMediaViewed(messageId: String, currentViewCount: Int, maxViewsAllowed: Int) {
        val newViewCount = currentViewCount + 1
        val isExpired = newViewCount >= maxViewsAllowed
        scope.launch {
            repository.updateMessageViewCount(messageId, newViewCount, isExpired)
        }
    }

    fun clearSession() {
        bindUser(null)
        repository.stopSession()
    }

    override fun onCleared() {
        repository.stopSession()
        super.onCleared()
    }
}
