package ao.felismino.remy

import ao.felismino.remy.model.GeminiProtocol
import ao.felismino.remy.model.ModelSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiProtocolTest {
    @Test
    fun defaultModelIsFreeTierFlashLite() {
        assertEquals("gemini-3.5-flash-lite", ModelSettings.DEFAULT_MODEL)
    }

    @Test
    fun systemPromptIsHonestAboutCurrentLimits() {
        assertTrue(GeminiProtocol.SYSTEM_PROMPT.contains("português"))
        assertTrue(GeminiProtocol.SYSTEM_PROMPT.contains("abrir_app"))
        assertTrue(GeminiProtocol.SYSTEM_PROMPT.contains("nunca digas que não consegues"))
    }

    @Test
    fun errorMessagesAreActionable() {
        assertTrue(GeminiProtocol.errorMessage(429, "").contains("Limite gratuito"))
        assertTrue(GeminiProtocol.errorMessage(403, "").contains("chave"))
        assertTrue(GeminiProtocol.errorMessage(404, "").contains("Modelo não encontrado"))
    }
}
