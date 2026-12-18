package ao.felismino.remy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInfoTest {
    @Test
    fun loopSevenIdentityIsStable() {
        assertEquals("Remy Agente", AppInfo.APP_NAME)
        assertEquals("LOOP 7", AppInfo.CURRENT_LOOP)
        assertEquals("1.1.0-loop11", AppInfo.VERSION_NAME)
    }

    @Test
    fun freeModelAndNoSpecialPermissionAreClaimed() {
        assertTrue(AppInfo.MODEL_STATUS.contains("gratuito"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("nenhuma especial"))
    }

    @Test
    fun roadmapOnlyClaimsLoopsUpToSevenAreActive() {
        assertEquals(7, AppInfo.capabilities.size)
        assertEquals("LOOP 7", AppInfo.capabilities.first().loop)
        assertTrue(
            AppInfo.capabilities.take(6).all { it.status.startsWith("Activo") }
        )
        assertFalse(
            AppInfo.capabilities.drop(6).any { it.status.startsWith("Activo") }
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
