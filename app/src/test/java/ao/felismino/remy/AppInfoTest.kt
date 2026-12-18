package ao.felismino.remy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInfoTest {
    @Test
    fun loopThreeIdentityIsStable() {
        assertEquals("Remy Agente", AppInfo.APP_NAME)
        assertEquals("LOOP 3", AppInfo.CURRENT_LOOP)
        assertEquals("0.3.0-loop3", AppInfo.VERSION_NAME)
    }

    @Test
    fun freeModelAndNoSpecialPermissionAreClaimed() {
        assertTrue(AppInfo.MODEL_STATUS.contains("gratuito"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("nenhuma especial"))
    }

    @Test
    fun roadmapOnlyClaimsLoopsUpToThreeAreActive() {
        assertEquals(5, AppInfo.capabilities.size)
        assertEquals("LOOP 3", AppInfo.capabilities.first().loop)
        assertTrue(
            AppInfo.capabilities.take(2).all { it.status.startsWith("Activo") }
        )
        assertFalse(
            AppInfo.capabilities.drop(2).any { it.status.startsWith("Activo") }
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
