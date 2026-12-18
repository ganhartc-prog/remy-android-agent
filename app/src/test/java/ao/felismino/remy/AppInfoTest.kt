package ao.felismino.remy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInfoTest {
    @Test
    fun loopSixIdentityIsStable() {
        assertEquals("Remy Agente", AppInfo.APP_NAME)
        assertEquals("LOOP 6", AppInfo.CURRENT_LOOP)
        assertEquals("0.6.1-loop6", AppInfo.VERSION_NAME)
    }

    @Test
    fun freeModelAndNoSpecialPermissionAreClaimed() {
        assertTrue(AppInfo.MODEL_STATUS.contains("gratuito"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("nenhuma especial"))
    }

    @Test
    fun roadmapOnlyClaimsLoopsUpToSixAreActive() {
        assertEquals(6, AppInfo.capabilities.size)
        assertEquals("LOOP 6", AppInfo.capabilities.first().loop)
        assertTrue(
            AppInfo.capabilities.take(5).all { it.status.startsWith("Activo") }
        )
        assertFalse(
            AppInfo.capabilities.drop(5).any { it.status.startsWith("Activo") }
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
