package ao.felismino.remy

import ao.felismino.remy.model.ModelSettings
import ao.felismino.remy.tools.ApprovalFormatter
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApprovalAndVisionPolicyTest {
    @Test
    fun messageActionIncludesNumberAndFullTextWithoutTruncation() {
        val longText = "Olá mãe!\n" + "Confirma a reunião às 15h30 em Luanda. ".repeat(8) + "Obrigado!"
        val detail = ApprovalFormatter.formatMessageAction(" +244912345678 ", longText)
        assertTrue(detail.contains("+244912345678"))
        assertTrue(detail.contains(longText))
    }

    @Test
    fun messageActionMarksEmptyValuesClearly() {
        assertEquals(
            "Para: (sem número)\nMensagem: (sem mensagem)",
            ApprovalFormatter.formatMessageAction("   ", "")
        )
    }

    @Test
    fun routineIncludesZeroPaddedHourAndMinute() {
        assertEquals(
            "07:05 — Tomar água (diária)",
            ApprovalFormatter.formatRoutine(7, 5, "  Tomar água  ")
        )
    }

    @Test
    fun reminderSameDayIncludesTargetHourMinutesAndRelativeMinutes() {
        val tz = TimeZone.getTimeZone("Africa/Luanda")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 18, 17, 10, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val trigger = now + 25 * 60_000L

        val detail = ApprovalFormatter.formatReminder(25, trigger, "  Ligar ao cliente  ", now, tz)
        assertEquals("17:35 (daqui a 25 min) — Ligar ao cliente", detail)
    }

    @Test
    fun reminderNextDayIncludesDateAndHour() {
        val tz = TimeZone.getTimeZone("Africa/Luanda")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 18, 23, 50, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val trigger = now + 30 * 60_000L

        val detail = ApprovalFormatter.formatReminder(30, trigger, "Enviar relatório", now, tz)
        assertEquals("19/12 às 00:20 (daqui a 30 min) — Enviar relatório", detail)
    }

    @Test
    fun visionGuardAllowsOnlyGeminiWithKey() {
        assertNull(ApprovalFormatter.visionProviderError(ModelSettings.PROVIDER_GEMINI, hasKey = true))

        val missingKey = ApprovalFormatter.visionProviderError(ModelSettings.PROVIDER_GEMINI, hasKey = false)
        assertNotNull(missingKey)
        assertTrue(missingKey!!.contains("Gemini"))

        val groqError = ApprovalFormatter.visionProviderError(ModelSettings.PROVIDER_GROQ, hasKey = true)
        assertNotNull(groqError)
        assertTrue(groqError!!.contains("Groq"))
        assertTrue(groqError.contains("Gemini"))
        assertTrue(groqError.contains("nenhuma credencial"))

        val openRouterError = ApprovalFormatter.visionProviderError(ModelSettings.PROVIDER_OPENROUTER, hasKey = true)
        assertNotNull(openRouterError)
        assertTrue(openRouterError!!.contains("OpenRouter"))
        assertTrue(openRouterError.contains("Gemini"))
        assertTrue(openRouterError.contains("nenhuma credencial"))
    }
}
