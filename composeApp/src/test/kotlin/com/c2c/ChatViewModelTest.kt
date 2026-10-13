package com.c2c

import com.c2c.repository.*
import com.c2c.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    @Test fun failedSendRetainsDraftAndRetryReusesTheOriginalId() = runTest {
        val source = FakeChatSource()
        val repo = SupabaseChatRepository(source, backgroundScope)
        val vm = ChatViewModel(repo, FakePeople(), backgroundScope)
        vm.bindUser("alice")
        runCurrent()
        assertEquals(4, vm.state.value.conversations.size)
        vm.updateDraft("bob", "Hello Bob")
        source.loseNextSendResponse = true
        vm.sendMessage("bob")
        runCurrent()
        assertEquals("Hello Bob", vm.state.value.drafts["bob"])
        assertNotNull(vm.state.value.sendError)
        vm.sendMessage("bob")
        runCurrent()
        assertEquals(2, source.sendIds.size)
        assertEquals(source.sendIds[0], source.sendIds[1])
        assertEquals(1, source.stored.size)
        assertNull(vm.state.value.drafts["bob"])
        assertNull(vm.state.value.sendError)
        vm.clearSession()
    }

    @Test fun repeatedTapsWhileSendingOnlySubmitOnce() = runTest {
        val source = FakeChatSource()
        val sent = CompletableDeferred<Unit>()
        source.beforeSend = { sent.await() }
        val repo = SupabaseChatRepository(source, backgroundScope)
        val vm = ChatViewModel(repo, FakePeople(), backgroundScope)
        vm.bindUser("alice")
        runCurrent()
        vm.updateDraft("bob", "One message")
        vm.sendMessage("bob")
        vm.sendMessage("bob")
        runCurrent()
        vm.sendMessage("bob")
        assertEquals(1, source.sendIds.size)
        assertEquals("bob", vm.state.value.sendingPeer)
        sent.complete(Unit)
        runCurrent()
        assertNull(vm.state.value.sendingPeer)
        vm.clearSession()
    }

    @Test fun unreadMessagesAreMarkedOnlyWhileTheirConversationIsVisible() = runTest {
        val source = FakeChatSource()
        source.stored["a"] = message("a")
        val repo = SupabaseChatRepository(source, backgroundScope)
        val vm = ChatViewModel(repo, FakePeople(), backgroundScope)
        vm.bindUser("alice")
        runCurrent()
        assertEquals(1, vm.state.value.conversations.first { it.participant.id == "bob" }.unreadCount)
        assertTrue(source.readRequests.isEmpty())
        vm.setConversationVisible("bob", true)
        runCurrent()
        assertEquals(0, vm.state.value.conversations.first { it.participant.id == "bob" }.unreadCount)
        vm.setConversationVisible("bob", false)
        source.stored["b"] = message("b", time = 200)
        source.events.emit(ChatEvent.Message(source.stored.getValue("b")))
        runCurrent()
        assertEquals(1, vm.state.value.conversations.first { it.participant.id == "bob" }.unreadCount)
        vm.setConversationVisible("bob", true)
        runCurrent()
        assertEquals(2, source.readRequests.size)
        vm.clearSession()
    }

    @Test fun readFailureDoesNotSpinAndExplicitRefreshRetries() = runTest {
        val source = FakeChatSource().apply { failReads = true; stored["a"] = message("a") }
        val repo = SupabaseChatRepository(source, backgroundScope)
        val vm = ChatViewModel(repo, FakePeople(), backgroundScope)
        vm.bindUser("alice")
        runCurrent()
        vm.setConversationVisible("bob", true)
        runCurrent()
        assertEquals(1, source.readRequests.size)
        assertNotNull(vm.state.value.readError)
        source.failReads = false
        vm.refresh()
        runCurrent()
        assertEquals(2, source.readRequests.size)
        assertNull(vm.state.value.readError)
        vm.clearSession()
    }

    @Test fun switchingAccountsClearsDraftsMessagesAndPeopleBeforeReload() = runTest {
        val source = FakeChatSource().apply { stored["a"] = message("a") }
        val people = FakePeople()
        val repo = SupabaseChatRepository(source, backgroundScope)
        val vm = ChatViewModel(repo, people, backgroundScope)
        vm.bindUser("alice")
        runCurrent()
        vm.updateDraft("bob", "Private draft")
        vm.clearSession()
        runCurrent()
        assertTrue(vm.state.value.messages.isEmpty())
        assertTrue(vm.state.value.conversations.isEmpty())
        assertTrue(vm.state.value.drafts.isEmpty())
        source.account = "carol"
        vm.bindUser("carol")
        runCurrent()
        assertTrue(vm.state.value.messages.isEmpty())
        assertFalse(vm.state.value.conversations.any { it.participant.id == "carol" })
        assertEquals(4, vm.state.value.conversations.size)
        vm.clearSession()
    }

    @Test fun peopleFailureKeepsDistinctErrorAndCanBeRetried() = runTest {
        val source = FakeChatSource()
        val people = FakePeople().apply { failure = true }
        val repo = SupabaseChatRepository(source, backgroundScope)
        val vm = ChatViewModel(repo, people, backgroundScope)
        vm.bindUser("alice")
        runCurrent()
        assertNotNull(vm.state.value.peopleError)
        assertFalse(vm.state.value.isLoadingPeople)
        people.failure = false
        vm.refresh()
        runCurrent()
        assertNull(vm.state.value.peopleError)
        assertEquals(4, vm.state.value.conversations.size)
        vm.clearSession()
    }
}
