package ao.felismino.remy

enum class AppDestination(val label: String) {
    Home("Início"),
    Chat("Conversas"),
    Memory("Memória"),
    Settings("Definições")
}

data class CapabilityStatus(
    val title: String,
    val description: String,
    val status: String,
    val loop: String
)

object AppInfo {
    const val APP_NAME = "Remy Agente"
    const val VERSION_NAME = "1.8.0-loop18"
    const val CURRENT_LOOP = "LOOP 18"
    const val TARGET_DEVICE = "ZTE Blade V50 Design / ZTE 8050"
    const val MODEL_STATUS = "Provedores gratuitos com a tua chave (Gemini, Groq ou OpenRouter)"
    const val PERMISSION_STATUS =
        "Internet; notificações e reinício para lembretes/rotinas; opcionais por consentimento: " +
            "sobreposição (bolha flutuante) e acessibilidade com captura de ecrã."

    val capabilities = listOf(
        CapabilityStatus(
            title = "Aprovações mais seguras e TTS estável",
            description = "SMS/WhatsApp mostram texto completo; lembretes/rotinas mostram hora; ver_ecra só com Gemini; TTS partilhado com shutdown.",
            status = "Activo neste APK",
            loop = "LOOP 18"
        ),
        CapabilityStatus(
            title = "Bolha flutuante",
            description = "Botão rápido R sobre outras apps (requer permissão opcional de sobreposição).",
            status = "Activo neste APK",
            loop = "LOOP 17"
        ),
        CapabilityStatus(
            title = "Rotinas diárias",
            description = "Notificações diárias à hora definida, reagendadas após reinício.",
            status = "Activo neste APK",
            loop = "LOOP 16"
        ),
        CapabilityStatus(
            title = "Calendário, chamadas, SMS e WhatsApp",
            description = "Preparação assistida com aprovação explícita antes de abrir cada app.",
            status = "Activo neste APK",
            loop = "LOOP 15"
        ),
        CapabilityStatus(
            title = "Provedores gratuitos",
            description = "Gemini, Groq ou OpenRouter com a tua chave cifrada no telemóvel.",
            status = "Activo neste APK",
            loop = "LOOP 14"
        ),
        CapabilityStatus(
            title = "Acessibilidade e visão",
            description = "Ler ecrã, elementos numerados, gestos e captura com análise visual (só Gemini), com aprovação por acção.",
            status = "Activo neste APK",
            loop = "LOOP 13"
        ),
        CapabilityStatus(
            title = "Lembretes e voz",
            description = "Lembretes com notificação, falar em vez de escrever e ouvir respostas.",
            status = "Activo neste APK",
            loop = "LOOP 9"
        ),
        CapabilityStatus(
            title = "Aprovações e registo",
            description = "Abrir apps/ligações e partilhar só depois da tua confirmação, com registo completo.",
            status = "Activo neste APK",
            loop = "LOOP 6"
        ),
        CapabilityStatus(
            title = "Memória",
            description = "Factos e preferências editáveis e apagáveis, usados em cada conversa.",
            status = "Activo neste APK",
            loop = "LOOP 5"
        ),
        CapabilityStatus(
            title = "Ferramentas locais",
            description = "Data/hora, calculadora, notas locais e info do aparelho.",
            status = "Activo neste APK",
            loop = "LOOP 4"
        ),
        CapabilityStatus(
            title = "Conversas locais",
            description = "Chat persistente em SQLite, separado por assunto.",
            status = "Activo neste APK",
            loop = "LOOP 2"
        )
    )
}
