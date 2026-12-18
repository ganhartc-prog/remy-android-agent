package ao.felismino.remy.tools

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.net.Uri
import android.os.Build
import ao.felismino.remy.accessibility.RemyAccessibilityService
import ao.felismino.remy.chat.ChatStore
import ao.felismino.remy.model.GeminiClient
import ao.felismino.remy.model.ModelResult
import ao.felismino.remy.model.ModelSettings
import ao.felismino.remy.reminders.Reminders
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local tools the model may call. Everything here runs on the phone, costs
 * nothing, and cannot send, publish, delete or pay anything. Risky actions
 * stay behind explicit approval in later loops.
 */
class RemyTools(
    context: Context,
    private val store: ChatStore,
    private val approvalHandler: (title: String, detail: String) -> Boolean = { _, _ -> false }
) {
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
                    "abrir_ligacao",
                    "Abre uma ligação web no navegador. Requer aprovação do Felismino no ecrã.",
                    JSONObject().put("url", stringProp("URL completa, começa por https://")),
                    listOf("url")
                )
            )
            .put(
                tool(
                    "abrir_app",
                    "Abre uma app pelo nome: qualquer app instalada pelo nome (ex.: whatsapp business, youtube, tiktok). Chama esta ferramenta sempre que o Felismino pedir para abrir uma destas apps; a app pede a aprovação dele automaticamente.",
                    JSONObject().put("nome", stringProp("Nome da app")),
                    listOf("nome")
                )
            )
            .put(
                tool(
                    "partilhar_texto",
                    "Abre a folha de partilha do Android com um texto para o Felismino escolher o destino. Requer aprovação. Nunca envia sozinho.",
                    JSONObject().put("texto", stringProp("Texto a partilhar")),
                    listOf("texto")
                )
            )
            .put(
                tool(
                    "pesquisar_youtube",
                    "Abre o YouTube já com a pesquisa feita pelo termo. Usa quando pedirem para pesquisar/procurar algo no YouTube. Requer aprovação.",
                    JSONObject().put("termo", stringProp("Termo de pesquisa, ex.: MrBeast")),
                    listOf("termo")
                )
            )
            .put(
                tool(
                    "ler_ecra",
                    "Lê os textos visíveis no ecrã actual (requer acessibilidade activada pelo Felismino e aprovação dele). Nunca lê senhas.",
                    JSONObject(),
                    emptyList()
                )
            )
            .put(
                tool(
                    "tocar_texto",
                    "Toca no botão ou elemento com este texto exacto no ecrã. Requer aprovação.",
                    JSONObject().put("texto", stringProp("Texto exacto do elemento")),
                    listOf("texto")
                )
            )
            .put(
                tool(
                    "escrever_texto",
                    "Escreve texto no campo focado no ecrã. Nunca em campos de senha. Requer aprovação. Não envia nada.",
                    JSONObject().put("texto", stringProp("Texto a escrever")),
                    listOf("texto")
                )
            )
            .put(
                tool(
                    "ver_ecra",
                    "Tira uma captura do ecrã e descreve-a visualmente respondendo à pergunta. Requer acessibilidade e aprovação. A imagem vai para o Gemini (apenas com o provedor Gemini activo).",
                    JSONObject().put("pergunta", stringProp("O que queres saber do ecrã")),
                    listOf("pergunta")
                )
            )
            .put(
                tool(
                    "tocar_elemento",
                    "Toca no elemento numerado da última leitura do ecrã (ler_ecra). Valida ao vivo antes de tocar. Requer aprovação.",
                    JSONObject().put("numero", JSONObject().put("type", "integer").put("description", "Número do elemento")),
                    listOf("numero")
                )
            )
            .put(
                tool(
                    "rolar_ecra",
                    "Desliza o ecrã numa direcção: cima, baixo, esquerda ou direita. Requer acessibilidade e aprovação.",
                    JSONObject().put("direcao", stringProp("cima, baixo, esquerda ou direita")),
                    listOf("direcao")
                )
            )
            .put(
                tool(
                    "toque_longo",
                    "Toque longo no elemento com este texto exacto. Requer aprovação.",
                    JSONObject().put("texto", stringProp("Texto exacto do elemento")),
                    listOf("texto")
                )
            )
            .put(tool("criar_rotina", "Cria rotina diária: notificação todos os dias à hora indicada. Requer aprovação.", JSONObject().put("texto", stringProp("Texto")).put("hora", JSONObject().put("type", "integer")).put("minuto", JSONObject().put("type", "integer")), listOf("texto", "hora", "minuto")))
            .put(tool("listar_rotinas", "Lista as rotinas diárias.", JSONObject(), emptyList()))
            .put(tool("cancelar_rotina", "Cancela a rotina com este texto. Requer aprovação.", JSONObject().put("texto", stringProp("Texto da rotina")), listOf("texto")))
            .put(tool("criar_evento", "Abre o calendário com um evento pré-preenchido para o Felismino confirmar. Requer aprovação.", JSONObject().put("titulo", stringProp("Título")).put("daqui_minutos", JSONObject().put("type", "integer")).put("duracao_minutos", JSONObject().put("type", "integer")), listOf("titulo", "daqui_minutos")))
            .put(tool("ligar", "Abre o marcador com o número pronto; o Felismino prime para ligar. Requer aprovação.", JSONObject().put("numero", stringProp("Número de telefone")), listOf("numero")))
            .put(tool("preparar_sms", "Abre o SMS com texto pré-preenchido; nunca envia sozinho. Requer aprovação.", JSONObject().put("numero", stringProp("Número")).put("texto", stringProp("Texto")), listOf("numero", "texto")))
            .put(tool("preparar_whatsapp", "Abre o WhatsApp com mensagem pré-preenchida para o número; nunca envia sozinho. Requer aprovação.", JSONObject().put("numero", stringProp("Número com indicativo, ex.: 2449XXXXXXXX")).put("texto", stringProp("Texto")), listOf("numero", "texto")))
            .put(tool("apps_recentes", "Abre a lista de aplicações recentes/abertas e lê os nomes visíveis. Usa quando perguntarem quantas/quais apps estão abertas. Requer aprovação.", JSONObject(), emptyList()))
            .put(tool("voltar", "Prime o botão Voltar do Android. Requer aprovação.", JSONObject(), emptyList()))
            .put(tool("inicio", "Vai para o ecrã inicial do Android. Requer aprovação.", JSONObject(), emptyList()))
            .put(
                tool(
                    "criar_lembrete",
                    "Cria um lembrete local que toca como notificação daqui a X minutos. Requer aprovação.",
                    JSONObject()
                        .put("texto", stringProp("Texto do lembrete"))
                        .put("minutos", JSONObject().put("type", "integer").put("description", "Minutos a partir de agora (1 a 10080)")),
                    listOf("texto", "minutos")
                )
            )
            .put(
                tool(
                    "listar_lembretes",
                    "Lista os lembretes pendentes.",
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
                "abrir_ligacao" -> gated("abrir_ligacao", args.optString("url")) {
                    openUrl(args.optString("url"))
                }
                "abrir_app" -> gated("abrir_app", args.optString("nome")) {
                    openApp(args.optString("nome"))
                }
                "partilhar_texto" -> gated("partilhar_texto", args.optString("texto")) {
                    shareText(args.optString("texto"))
                }
                "pesquisar_youtube" -> gated("pesquisar_youtube", args.optString("termo")) {
                    val term = args.optString("termo").trim()
                    require(term.isNotEmpty()) { "Termo vazio" }
                    openUrl(
                        "https://www.youtube.com/results?search_query=" +
                            java.net.URLEncoder.encode(term, "UTF-8")
                    )
                }
                "ler_ecra" -> gated("ler_ecra", "textos visíveis no ecrã") {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    val elements = service.readElements()
                    JSONObject()
                        .put("elementos", JSONArray(elements.map {
                            "[${it.index}] ${it.label}" + if (it.editable) " (campo)" else ""
                        }))
                        .put("textos", JSONArray(service.readScreenTexts()))
                }
                "tocar_texto" -> gated("tocar_texto", args.optString("texto")) {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    JSONObject().put(
                        "tocado",
                        service.clickByText(args.optString("texto"))
                    )
                }
                "escrever_texto" -> gated("escrever_texto", args.optString("texto")) {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    JSONObject().put(
                        "escrito",
                        service.typeText(args.optString("texto"))
                    )
                }
                "ver_ecra" -> {
                    val settings = ModelSettings(appContext)
                    val provider = settings.provider
                    val providerError = ApprovalFormatter.visionProviderError(provider, hasKey = true)
                    if (providerError != null) {
                        JSONObject().put("erro", providerError)
                    } else {
                        val key = settings.apiKey()
                        if (key == null) {
                            JSONObject().put(
                                "erro",
                                ApprovalFormatter.visionProviderError(provider, hasKey = false)
                                    ?: "Sem chave Gemini configurada nas Definições."
                            )
                        } else {
                            gated("ver_ecra", "captura do ecrã (enviada para o Gemini)") {
                                val service = RemyAccessibilityService.instance
                                    ?: return@gated accessibilityOff()
                                val image = service.screenshotBase64()
                                    ?: return@gated JSONObject().put(
                                        "erro",
                                        "Captura falhou (ecrã protegido ou acessibilidade sem permissão de captura; desactiva e volta a activar o serviço)."
                                    )
                                when (val r = GeminiClient(key, settings.modelName)
                                    .describeImage(image, args.optString("pergunta"))) {
                                    is ModelResult.Success -> JSONObject().put("descricao", r.text)
                                    is ModelResult.Failure -> JSONObject().put("erro", r.message)
                                }
                            }
                        }
                    }
                }
                "tocar_elemento" -> gated("tocar_elemento", "elemento " + args.optInt("numero")) {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    JSONObject().put("resultado", service.clickElement(args.optInt("numero")))
                }
                "rolar_ecra" -> gated("rolar_ecra", args.optString("direcao")) {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    JSONObject().put("rolado", service.swipe(args.optString("direcao")))
                }
                "toque_longo" -> gated("toque_longo", args.optString("texto")) {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    JSONObject().put("toque_longo", service.longPressByText(args.optString("texto")))
                }
                "criar_rotina" -> {
                    val hour = args.optInt("hora", -1)
                    val minute = args.optInt("minuto", 0)
                    require(hour in 0..23 && minute in 0..59) { "Hora inválida" }
                    val text = args.optString("texto").trim()
                    require(text.isNotEmpty()) { "Texto vazio" }
                    val detail = ApprovalFormatter.formatRoutine(hour, minute, text)
                    gated("criar_rotina", detail) {
                        val id = store.addRoutine(text, hour, minute)
                        Reminders.scheduleDaily(appContext, id, text, hour, minute)
                        JSONObject().put("rotina", text).put("hora", "%02d:%02d".format(hour, minute))
                    }
                }
                "listar_rotinas" -> JSONObject().put("rotinas",
                    JSONArray(store.listRoutines().map { "%02d:%02d — %s".format(it.hour, it.minute, it.text) }))
                "cancelar_rotina" -> gated("cancelar_rotina", args.optString("texto")) {
                    val target = store.listRoutines().firstOrNull {
                        it.text.equals(args.optString("texto").trim(), ignoreCase = true)
                    } ?: return@gated JSONObject().put("erro", "Rotina não encontrada.")
                    Reminders.cancelDaily(appContext, target.id, target.text)
                    store.deleteRoutine(target.id)
                    JSONObject().put("cancelada", target.text)
                }
                "criar_evento" -> gated("criar_evento", args.optString("titulo")) {
                    val start = System.currentTimeMillis() + args.optInt("daqui_minutos", 60) * 60_000L
                    val dur = args.optInt("duracao_minutos", 60).coerceAtLeast(5) * 60_000L
                    val intent = Intent(Intent.ACTION_INSERT)
                        .setData(android.provider.CalendarContract.Events.CONTENT_URI)
                        .putExtra(android.provider.CalendarContract.Events.TITLE, args.optString("titulo"))
                        .putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
                        .putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME, start + dur)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    appContext.startActivity(intent)
                    JSONObject().put("evento_preparado", args.optString("titulo"))
                }
                "ligar" -> gated("ligar", args.optString("numero")) {
                    val intent = Intent(Intent.ACTION_DIAL,
                        android.net.Uri.parse("tel:" + args.optString("numero").filter { it.isDigit() || it == '+' }))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    appContext.startActivity(intent)
                    JSONObject().put("marcador_aberto", true)
                }
                "preparar_sms" -> {
                    val numero = args.optString("numero").trim()
                    val texto = args.optString("texto")
                    val detail = ApprovalFormatter.formatMessageAction(numero, texto)
                    gated("preparar_sms", detail) {
                        val intent = Intent(
                            Intent.ACTION_SENDTO,
                            android.net.Uri.parse("smsto:" + numero.filter { it.isDigit() || it == '+' })
                        )
                            .putExtra("sms_body", texto)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        appContext.startActivity(intent)
                        JSONObject().put("sms_preparado", true)
                    }
                }
                "preparar_whatsapp" -> {
                    val numero = args.optString("numero").trim()
                    val texto = args.optString("texto")
                    val detail = ApprovalFormatter.formatMessageAction(numero, texto)
                    gated("preparar_whatsapp", detail) {
                        val num = numero.filter { it.isDigit() }
                        openUrl(
                            "https://wa.me/" + num + "?text=" +
                                java.net.URLEncoder.encode(texto, "UTF-8")
                        )
                    }
                }
                "apps_recentes" -> gated("apps_recentes", "aplicações recentes") {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    service.globalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_RECENTS)
                    Thread.sleep(900)
                    JSONObject()
                        .put("elementos", JSONArray(service.readElements().map { "[${it.index}] ${it.label}" }))
                        .put("textos", JSONArray(service.readScreenTexts()))
                }
                "voltar" -> gated("voltar", "botão Voltar") {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    JSONObject().put("voltou", service.globalAction(
                        android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                }
                "inicio" -> gated("inicio", "ecrã inicial") {
                    val service = RemyAccessibilityService.instance
                        ?: return@gated accessibilityOff()
                    JSONObject().put("inicio", service.globalAction(
                        android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME))
                }
                "criar_lembrete" -> {
                    val minutes = args.optInt("minutos", 0)
                    require(minutes in 1..10080) { "Minutos fora do intervalo 1-10080" }
                    val text = args.optString("texto").trim()
                    require(text.isNotEmpty()) { "Texto vazio" }
                    val now = System.currentTimeMillis()
                    val trigger = now + minutes * 60_000L
                    val detail = ApprovalFormatter.formatReminder(minutes, trigger, text, now)
                    gated("criar_lembrete", detail) {
                        val id = store.addReminder(text, trigger)
                        Reminders.schedule(appContext, id, text, trigger)
                        JSONObject().put("lembrete", text).put("minutos", minutes)
                    }
                }
                "listar_lembretes" -> {
JSONObject().put("lembretes", JSONArray(store.listReminders().map { it.text }))
                }
                "info_aparelho" -> deviceInfo()
                else -> JSONObject().put("erro", "Ferramenta desconhecida: $name")
            }
        } catch (e: Exception) {
            JSONObject().put("erro", e.message ?: "Falha na ferramenta $name")
        }
    }

    /** Runs [block] only after explicit on-screen approval; logs the decision. */
    private fun gated(action: String, detail: String, block: () -> JSONObject): JSONObject {
        val approved = approvalHandler("Aprovar acção?", "$action: $detail")
        store.logAction(action, detail, if (approved) "aprovado" else "recusado")
        if (!approved) {
            return JSONObject().put(
                "resultado",
                "O Felismino recusou esta acção. Não insistas; pergunta o que prefere."
            )
        }
        return block()
    }

    private fun openUrl(url: String): JSONObject {
        val clean = url.trim()
        require(clean.startsWith("https://") || clean.startsWith("http://")) {
            "Ligação inválida: $url"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(intent)
        return JSONObject().put("aberto", clean)
    }

    private fun openApp(name: String): JSONObject {
        val key = name.trim().lowercase()
        val packages = mapOf(
            "whatsapp" to "com.whatsapp",
            "whatsapp business" to "com.whatsapp.w4b",
            "whatsappbusiness" to "com.whatsapp.w4b",
            "business" to "com.whatsapp.w4b",
            "youtube" to "com.google.android.youtube",
            "chrome" to "com.android.chrome",
            "gmail" to "com.google.android.gm",
            "mapas" to "com.google.android.apps.maps",
            "tiktok" to "com.zhiliaoapp.musically",
            "facebook" to "com.facebook.katana",
            "instagram" to "com.instagram.android"
        )
        val pkg = packages[key] ?: findInstalledApp(key)
            ?: return JSONObject().put("erro", "App não encontrada no telemóvel: $name")
        val intent = appContext.packageManager.getLaunchIntentForPackage(pkg)
            ?: return JSONObject().put("erro", "App não instalada: $name")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(intent)
        return JSONObject().put("aberto", name)
    }

    private fun findInstalledApp(key: String): String? {
        val pm = appContext.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(intent, 0)
        val exact = apps.firstOrNull {
            it.loadLabel(pm).toString().trim().lowercase() == key
        }
        val partial = exact ?: apps.firstOrNull {
            it.loadLabel(pm).toString().lowercase().contains(key)
        }
        return partial?.activityInfo?.packageName
    }

    private fun shareText(text: String): JSONObject {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, "Partilhar com…")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(chooser)
        return JSONObject().put("resultado", "Folha de partilha aberta; o Felismino escolhe o destino.")
    }

    private fun accessibilityOff(): JSONObject = JSONObject().put(
        "erro",
        "Acessibilidade do Remy desligada. Pede ao Felismino para a activar em " +
            "Definições da app > Acessibilidade, que abre as definições do Android."
    )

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
            "abrir_ligacao",
            "abrir_app",
            "partilhar_texto",
            "pesquisar_youtube",
            "ler_ecra",
            "tocar_texto",
            "escrever_texto",
            "ver_ecra",
            "tocar_elemento",
            "rolar_ecra",
            "toque_longo",
            "criar_rotina",
            "listar_rotinas",
            "cancelar_rotina",
            "criar_evento",
            "ligar",
            "preparar_sms",
            "preparar_whatsapp",
            "apps_recentes",
            "voltar",
            "inicio",
            "criar_lembrete",
            "listar_lembretes",
            "info_aparelho"
        )
    }
}

/** Pure helpers for approval dialog details and vision provider gating (JUnit-testable). */
object ApprovalFormatter {
    fun formatMessageAction(numero: String, texto: String): String {
        val cleanNumber = numero.trim().ifEmpty { "(sem número)" }
        val message = texto.ifEmpty { "(sem mensagem)" }
        return "Para: $cleanNumber\nMensagem: $message"
    }

    fun formatRoutine(hour: Int, minute: Int, text: String): String =
        "%02d:%02d — %s (diária)".format(Locale.ROOT, hour, minute, text.trim())

    fun formatReminder(
        minutes: Int,
        triggerMillis: Long,
        text: String,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val triggerCal = Calendar.getInstance(timeZone).apply { timeInMillis = triggerMillis }
        val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val sameDay = triggerCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
            triggerCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)
        val pattern = if (sameDay) "HH:mm" else "dd/MM 'às' HH:mm"
        val timeText = SimpleDateFormat(pattern, Locale.forLanguageTag("pt-AO"))
            .apply { this.timeZone = timeZone }
            .format(Date(triggerMillis))
        return "$timeText (daqui a $minutes min) — ${text.trim()}"
    }

    fun visionProviderError(provider: String, hasKey: Boolean): String? {
        if (provider != ModelSettings.PROVIDER_GEMINI) {
            val label = when (provider) {
                ModelSettings.PROVIDER_GROQ -> "Groq"
                ModelSettings.PROVIDER_OPENROUTER -> "OpenRouter"
                else -> provider
            }
            return "A análise visual do ecrã (ver_ecra) só está disponível com o provedor Gemini. " +
                "Atualmente estás a usar $label — nenhuma credencial nem captura foi enviada. " +
                "Muda para Gemini nas Definições ou usa ler_ecra."
        }
        return if (hasKey) null else "Sem chave Gemini configurada nas Definições."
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
