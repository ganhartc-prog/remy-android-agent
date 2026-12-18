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
    const val VERSION_NAME = "1.3.1-loop13"
    const val CURRENT_LOOP = "LOOP 13"
    const val TARGET_DEVICE = "ZTE Blade V50 Design / ZTE 8050"
    const val MODEL_STATUS = "Gemini gratuito com a tua chave"
    const val PERMISSION_STATUS = "Internet para falar com o modelo; nenhuma especial"

    val capabilities = listOf(
        CapabilityStatus(
            title = "Acessibilidade e visão",
            description = "Ler ecrã, elementos numerados, gestos, captura com análise visual, com aprovação por acção.",
            status = "Activo neste APK",
            loop = "LOOP 13"
        ),
        CapabilityStatus(
            title = "Aprovações",
            description = "Abrir apps/ligações e partilhar só depois da tua confirmação, com registo.",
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
            title = "Ferramentas",
            description = "Data/hora, calculadora, notas locais e info do aparelho.",
            status = "Activo neste APK",
            loop = "LOOP 4"
        ),
        CapabilityStatus(
            title = "Motor de modelo",
            description = "Gemini gratuito com a tua chave cifrada no telemóvel.",
            status = "Activo neste APK",
            loop = "LOOP 3"
        ),
        CapabilityStatus(
            title = "Conversas",
            description = "Chat local persistente, separado por assunto.",
            status = "Activo neste APK",
            loop = "LOOP 2"
        ),
        CapabilityStatus(
            title = "Lembretes e voz",
            description = "Lembretes com notificação, falar em vez de escrever e ouvir respostas.",
            status = "Activo neste APK",
            loop = "LOOP 9"
        )
    )
}
