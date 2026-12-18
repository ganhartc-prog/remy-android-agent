package ao.felismino.remy

import ao.felismino.remy.chat.ChatLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatLogicTest {
    @Test
    fun titleComesFromFirstMessage() {
        assertEquals("Plano para a loja", ChatLogic.titleFor("  Plano   para a loja  "))
    }

    @Test
    fun emptyMessageKeepsDefaultTitle() {
        assertEquals(ChatLogic.DEFAULT_TITLE, ChatLogic.titleFor("   "))
    }

    @Test
    fun longTitleIsTruncatedWithEllipsis() {
        val title = ChatLogic.titleFor("a".repeat(80))
        assertEquals(ChatLogic.MAX_TITLE_LENGTH, title.length)
        assertTrue(title.endsWith("…"))
    }

    @Test
    fun localReplyIsHonestAboutMissingModel() {
        val reply = ChatLogic.localReply("Olá Remy")
        assertTrue(reply.contains("Definições"))
        assertTrue(reply.contains("guardado"))
    }
}
