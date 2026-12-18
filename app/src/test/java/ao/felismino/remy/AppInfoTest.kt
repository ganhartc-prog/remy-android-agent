package ao.felismino.remy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInfoTest {
    @Test
    fun loopEighteenIdentityIsStable() {
        assertEquals("Remy Agente", AppInfo.APP_NAME)
        assertEquals("LOOP 18", AppInfo.CURRENT_LOOP)
        assertEquals("1.8.0-loop18", AppInfo.VERSION_NAME)
    }

    @Test
    fun modelAndPermissionsReflectManifestAndProviders() {
        assertTrue(AppInfo.MODEL_STATUS.contains("gratuitos"))
        assertTrue(AppInfo.MODEL_STATUS.contains("Gemini"))
        assertTrue(AppInfo.MODEL_STATUS.contains("Groq"))
        assertTrue(AppInfo.MODEL_STATUS.contains("OpenRouter"))
        assertFalse(AppInfo.PERMISSION_STATUS.contains("nenhuma especial"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("notificações"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("sobreposição"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("captura de ecrã"))
    }

    @Test
    fun roadmapReflectsActiveCapabilitiesThroughLoopEighteen() {
        assertEquals(11, AppInfo.capabilities.size)
        assertEquals("LOOP 18", AppInfo.capabilities.first().loop)
        assertTrue(
            AppInfo.capabilities.all { it.status.startsWith("Activo") }
        )
    }

    @Test
    fun destinationsIncludeMemory() {
        assertEquals(
            listOf("Início", "Conversas", "Memória", "Definições"),
            AppDestination.entries.map { it.label }
        )
    }
}
