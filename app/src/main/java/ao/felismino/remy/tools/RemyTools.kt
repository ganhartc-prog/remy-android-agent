package ao.felismino.remy.tools

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import ao.felismino.remy.chat.ChatStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local tools the model may call. Everything here runs on the phone, costs
 * nothing, and cannot send, publish, delete or pay anything. Risky actions
 * stay behind explicit approval in later loops.
 */
class RemyTools(context: Context, private val store: ChatStore) {
    private val appContext = context.applicationContext

    fun declarations(): JSONArray {
        fun tool(
            name: String,
            description: String,
            properties: JSONObject,
            required: List<String>
        ): JSONObject = JSONObject()
            .put("name", name)
            .put("description", description)
            .put(
                "parameters",
                JSONObject()
                    .put("type", "OBJECT")
                    .put("properties", properties)
                    .put("required", JSONArray(required))
            )

        fun stringProp(description: String) = JSONObject()
            .put("type", "STRING")
            .put("description", description)

        return JSONArray()
            .put(
                tool(
                    "data_hora_atual",
                    "Devolve a data e hora actuais no telemóvel do Felismino (Angola).",
                    JSONObject(),
                    emptyList()
                )
            )
            .put(
                tool(
                    "calcular",
                    "Calcula uma expressão aritmética com + - * / % e parênteses.",
                    JSONObject().put("expressao", stringProp("Ex.: (1500+2500)*0.4")),
                    listOf("expressao")
                )
            )
            .put(
                tool(
                    "guardar_nota",
                    "Guarda uma nota local no telemóvel para consulta futura.",
                    JSONObject().put("texto", stringProp("Texto da nota")),
                    listOf("texto")
                )
            )
            .put(
                tool(
                    "listar_notas",
                    "Lista as notas guardadas localmente no telemóvel.",
                    JSONObject(),
                    emptyList()
                )
            )
            .put(
                tool(
                    "guardar_memoria",
                    "Guarda um facto ou preferência durável sobre o Felismino para conversas futuras. " +
                        "Usa quando ele pedir para lembrar algo ou revelar uma preferência importante. " +
                        "Nunca guardes senhas, códigos ou dados de pagamento.",
                    JSONObject().put("texto", stringProp("Facto curto, ex.: Prefere respostas curtas")),
                    listOf("texto")
                )
            )
            .put(
                tool(
                    "listar_memorias",
                    "Lista o que está guardado na memória durável.",
                    JSONObject(),
                    emptyList()
                )
            )
            .put(
                tool(
                    "info_aparelho",
                    "Devolve modelo do telemóvel, versão do Android e nível de bateria.",
                    JSONObject(),
                    emptyList()
                )
            )
    }

    /** Executes one tool call and returns a JSON result for the model. */
    fun execute(name: String, args: JSONObject): JSONObject {
        return try {
            when (name) {
                "data_hora_atual" -> JSONObject().put(
                    "agora",
                    SimpleDateFormat(
                        "EEEE, d 'de' MMMM 'de' yyyy, HH:mm",
                        Locale.forLanguageTag("pt-AO")
                    ).format(Date())
                )
                "calcular" -> {
                    val expression = args.optString("expressao")
                    JSONObject()
                        .put("expressao", expression)
                        .put("resultado", Calculator.evaluate(expression))
                }
                "guardar_nota" -> {
                    val text = args.optString("texto").trim()
                    require(text.isNotEmpty()) { "Nota vazia" }
                    store.addNote(text)
                    JSONObject().put("guardado", true).put("nota", text)
                }
                "listar_notas" -> JSONObject().put(
                    "notas",
                    JSONArray(store.listNotes())
                )
                "guardar_memoria" -> {
                    val text = args.optString("texto").trim()
                    require(text.isNotEmpty()) { "Memória vazia" }
                    store.addMemory(text)
                    JSONObject().put("guardado", true).put("memoria", text)
                }
                "listar_memorias" -> JSONObject().put(
                    "memorias",
                    JSONArray(store.listMemories().map { it.body })
                )
                "info_aparelho" -> deviceInfo()
                else -> JSONObject().put("erro", "Ferramenta desconhecida: $name")
            }
        } catch (e: Exception) {
            JSONObject().put("erro", e.message ?: "Falha na ferramenta $name")
        }
    }

    private fun deviceInfo(): JSONObject {
        val batteryIntent = appContext.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else -1
        return JSONObject()
            .put("modelo", "${Build.MANUFACTURER} ${Build.MODEL}")
            .put("android", Build.VERSION.RELEASE)
            .put("bateria_percentagem", percent)
    }

    companion object {
        val TOOL_NAMES = listOf(
            "data_hora_atual",
            "calcular",
            "guardar_nota",
            "listar_notas",
            "guardar_memoria",
            "listar_memorias",
            "info_aparelho"
        )
    }
}

/** Small safe arithmetic parser: numbers, + - * / % and parentheses only. */
object Calculator {
    fun evaluate(expression: String): Double {
        val parser = Parser(expression.replace(',', '.').replace(" ", ""))
        val value = parser.parseExpression()
        require(parser.atEnd()) { "Expressão inválida: $expression" }
        return value
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun atEnd(): Boolean = pos >= input.length

        fun parseExpression(): Double {
            var value = parseTerm()
            while (!atEnd() && (input[pos] == '+' || input[pos] == '-')) {
                val op = input[pos++]
                val next = parseTerm()
                value = if (op == '+') value + next else value - next
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (!atEnd() && (input[pos] == '*' || input[pos] == '/' || input[pos] == '%')) {
                val op = input[pos++]
                val next = parseFactor()
                value = when (op) {
                    '*' -> value * next
                    '/' -> {
                        require(next != 0.0) { "Divisão por zero" }
                        value / next
                    }
                    else -> value % next
                }
            }
            return value
        }

        private fun parseFactor(): Double {
            require(!atEnd()) { "Expressão incompleta" }
            return when (val c = input[pos]) {
                '(' -> {
                    pos++
                    val value = parseExpression()
                    require(!atEnd() && input[pos] == ')') { "Falta fechar parêntese" }
                    pos++
                    value
                }
                '-' -> {
                    pos++
                    -parseFactor()
                }
                '+' -> {
                    pos++
                    parseFactor()
                }
                else -> {
                    require(c.isDigit() || c == '.') { "Carácter inválido: $c" }
                    val start = pos
                    while (!atEnd() && (input[pos].isDigit() || input[pos] == '.')) pos++
                    input.substring(start, pos).toDouble()
                }
            }
        }
    }
}
