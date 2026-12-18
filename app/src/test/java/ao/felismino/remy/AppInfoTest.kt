package ao.felismino.remy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInfoTest {
    @Test
    fun loopTwoIdentityIsStable() {
        assertEquals("Remy Agente", AppInfo.APP_NAME)
        assertEquals("LOOP 2", AppInfo.CURRENT_LOOP)
        assertEquals("0.2.0-loop2", AppInfo.VERSION_NAME)
    }

    @Test
    fun noModelOrSpecialPermissionIsClaimed() {
        assertTrue(AppInfo.MODEL_STATUS.contains("Nenhum modelo"))
        assertTrue(AppInfo.PERMISSION_STATUS.contains("Nenhuma permissão especial"))
    }

    @Test
    fun roadmapOnlyClaimsLoopTwoChatIsActive() {
        assertEquals(4, AppInfo.capabilities.size)
        assertEquals("Activo neste APK", AppInfo.capabilities.first().status)
        assertFalse(
            AppInfo.capabilities.drop(1).any { it.status.startsWith("Activo") }
        )
        assertEquals("LOOP 2", AppInfo.capabilities.first().loop)
    }

    @Test
    fun destinationsAreHomeChatAndSettings() {
        assertEquals(
            listOf("Início", "Conversas", "Definições"),
            AppDestination.entries.map { it.label }
        )
    }
}
