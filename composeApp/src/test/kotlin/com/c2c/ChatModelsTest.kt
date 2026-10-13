package com.c2c

import com.c2c.model.*
import org.junit.Assert.*
import org.junit.Test

class ChatModelsTest {
    @Test fun everyoneAppearsOnceWithRecentChatsFirstAndAccurateUnreadCounts() {
        val people = listOf("alice", "bob", "carol", "dan", "eve", "bob").map { ChatParticipant(it, it) }
        val chats = conversationSummaries(people, listOf(
            message("1", sender = "bob", time = 100),
            message("2", sender = "alice", receiver = "bob", time = 200),
            message("3", sender = "carol", time = 300, read = true),
            message("4", sender = "eve", receiver = "dan", time = 900)
        ), "alice")
        assertEquals(listOf("carol", "bob", "dan", "eve"), chats.map { it.participant.id })
        assertEquals(listOf(0, 1, 0, 0), chats.map { it.unreadCount })
        assertNull(chats.last().latestMessage)
    }

    @Test fun historyAndRealtimeOverlapCannotDuplicateOrUndoReadState() {
        val result = mergeChatMessages(listOf(message("a", read = true), message("b")),
            listOf(message("a", read = false), message("c", time = 50), message("b")))
        assertEquals(listOf("c", "a", "b"), result.map { it.id })
        assertTrue(result.first { it.id == "a" }.isRead)
    }

    @Test fun blankDisplayNamesFallBackToUsername() {
        assertEquals("bob", ChatParticipant("b", "bob", "  ").name)
    }
}
