package com.c2c

import com.c2c.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatRepositoryTest {
    @Test fun liveEventsDuringHistoryLoadAreMergedWithoutLosingReads() = runTest {
        val source = FakeChatSource()
        val snapshot = CompletableDeferred<List<com.c2c.model.ChatMessage>>()
        source.historyOverride = { snapshot.await() }
        val repo = SupabaseChatRepository(source, backgroundScope)
        repo.startSession("alice")
        runCurrent()
        source.events.emit(ChatEvent.Message(message("a", read = true)))
        source.events.emit(ChatEvent.Message(message("b")))
        source.events.emit(ChatEvent.Message(message("private", "carol", "dan")))
        runCurrent()
        snapshot.complete(listOf(message("a")))
        runCurrent()
        assertEquals(listOf("a", "b"), repo.state.value.messages.map { it.id })
        assertTrue(repo.state.value.messages.first().isRead)
        repo.stopSession()
    }

    @Test fun reconnectReloadsMessagesMissedWhileOffline() = runTest {
        val source = FakeChatSource()
        val repo = SupabaseChatRepository(source, backgroundScope)
        repo.startSession("alice")
        runCurrent()
        source.events.emit(ChatEvent.Connection(false))
        runCurrent()
        source.stored["missed"] = message("missed")
        source.events.emit(ChatEvent.Connection(true))
        runCurrent()
        assertEquals(2, source.historyCalls)
        assertEquals("missed", repo.state.value.messages.single().id)
        repo.stopSession()
    }

    @Test fun lateSnapshotFromOldSessionCannotPopulateNewAccount() = runTest {
        val source = FakeChatSource()
        val snapshot = CompletableDeferred<List<com.c2c.model.ChatMessage>>()
        source.historyOverride = { withContext(NonCancellable) { snapshot.await() } }
        val repo = SupabaseChatRepository(source, backgroundScope)
        repo.startSession("alice")
        runCurrent()
        repo.stopSession()
        source.account = "carol"
        source.historyOverride = null
        repo.startSession("carol")
        snapshot.complete(listOf(message("old")))
        runCurrent()
        assertEquals("carol", repo.state.value.userId)
        assertTrue(repo.state.value.messages.isEmpty())
        repo.stopSession()
    }

    @Test fun localFallbackCannotLoadOrSendMessages() = runTest {
        val source = FakeChatSource().apply { account = null }
        val repo = SupabaseChatRepository(source, backgroundScope)
        repo.startSession("local_fake_account")
        runCurrent()
        assertTrue(repo.state.value.signInRequired)
        assertEquals(0, source.historyCalls)
        assertTrue(repo.sendMessage("id", "bob", "hello").isFailure)
        assertTrue(source.sendIds.isEmpty())
    }

    @Test fun readUpdatesOnlyIncludeIncomingMessagesFromTheChosenPerson() = runTest {
        val source = FakeChatSource()
        listOf(message("incoming"), message("outgoing", "alice", "bob"), message("other", "carol"))
            .forEach { source.stored[it.id] = it }
        val repo = SupabaseChatRepository(source, backgroundScope)
        repo.startSession("alice")
        runCurrent()
        assertTrue(repo.markRead("bob", listOf("incoming", "outgoing", "other")).isSuccess)
        assertEquals(listOf(listOf("incoming")), source.readRequests)
        assertFalse(repo.state.value.messages.first { it.id == "other" }.isRead)
        repo.stopSession()
    }

    @Test fun historyFailureIsVisibleAndRetryRecovers() = runTest {
        val source = FakeChatSource().apply { historyOverride = { error("Offline") } }
        val repo = SupabaseChatRepository(source, backgroundScope)
        repo.startSession("alice")
        runCurrent()
        assertNotNull(repo.state.value.error)
        assertFalse(repo.state.value.isLoading)
        source.historyOverride = null
        assertTrue(repo.refresh().isSuccess)
        assertNull(repo.state.value.error)
        repo.stopSession()
    }
}
