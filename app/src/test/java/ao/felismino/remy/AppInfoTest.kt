package ao.felismino.remy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInfoTest {
    @Test
    fun loopOneIdentityIsStable() {
        assertEquals("Remy Agente", AppInfo.APP_NAME)
        assertEquals("LOOP 1", AppInfo.CURRENT_LOOP)
        assertEquals("0.1.0-loop1", AppInfo.VERSION_NAME)
    }

    @Test
    fun noModelOrSpecialPermissionIsClaimed() {
        assertTrue(AppInfo.MODEL_STATUS.contains("Nenhum modelo"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("Nenhuma permissão especial"))
    }

    @Test
    fun roadmapDoesNotClaimFutureCapabilitiesAreReady() {
        assertEquals(4, AppInfo.capabilities.size)
        assertFalse(AppInfo.capabilities.any { it.status.equals("Pronto", ignoreCase = true) })
        assertEquals("LOOP 2", AppInfo.capabilities.first().loop)
    }

    @Test
    fun destinationsAreHomeAndSettings() {
        assertEquals(
            listOf("Início", "Definições"),
            AppDestination.entries.map { it.label }
        )
    }
}
