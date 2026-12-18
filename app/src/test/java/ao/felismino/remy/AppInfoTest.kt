package ao.felismino.remy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInfoTest {
    @Test
    fun loopFourIdentityIsStable() {
        assertEquals("Remy Agente", AppInfo.APP_NAME)
        assertEquals("LOOP 4", AppInfo.CURRENT_LOOP)
        assertEquals("0.4.0-loop4", AppInfo.VERSION_NAME)
    }

    @Test
    fun freeModelAndNoSpecialPermissionAreClaimed() {
        assertTrue(AppInfo.MODEL_STATUS.contains("gratuito"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("nenhuma especial"))
    }

    @Test
    fun roadmapOnlyClaimsLoopsUpToFourAreActive() {
        assertEquals(6, AppInfo.capabilities.size)
        assertEquals("LOOP 4", AppInfo.capabilities.first().loop)
        assertTrue(
            AppInfo.capabilities.take(3).all { it.status.startsWith("Activo") }
        )
        assertFalse(
            AppInfo.capabilities.drop(3).any { it.status.startsWith("Activo") }
        )
    }

    @Test
    fun destinationsAreHomeChatAndSettings() {
        assertEquals(
            listOf("Início", "Conversas", "Definições"),
            AppDestination.entries.map { it.label }
        )
    }
}
