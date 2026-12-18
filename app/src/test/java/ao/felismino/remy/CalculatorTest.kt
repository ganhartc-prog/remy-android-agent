package ao.felismino.remy

import ao.felismino.remy.tools.Calculator
import ao.felismino.remy.tools.RemyTools
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorTest {
    @Test
    fun evaluatesWithPrecedenceAndParentheses() {
        assertEquals(1600.0, Calculator.evaluate("(1500+2500)*0.4"), 0.001)
        assertEquals(14.0, Calculator.evaluate("2+3*4"), 0.001)
        assertEquals(2.5, Calculator.evaluate("10/4"), 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDivisionByZero() {
        Calculator.evaluate("1/0")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsCodeLikeInput() {
        Calculator.evaluate("System.exit(1)")
    }

    @Test
    fun toolRegistryIsLocalAndSafe() {
        assertTrue(RemyTools.TOOL_NAMES.contains("calcular"))
        assertTrue(RemyTools.TOOL_NAMES.contains("guardar_nota"))
        assertEquals(27, RemyTools.TOOL_NAMES.size)
        assertTrue(RemyTools.TOOL_NAMES.contains("ler_ecra"))
        assertTrue(RemyTools.TOOL_NAMES.contains("abrir_app"))
        assertTrue(RemyTools.TOOL_NAMES.contains("guardar_memoria"))
    }
}
