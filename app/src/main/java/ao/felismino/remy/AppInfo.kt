package ao.felismino.remy

enum class AppDestination(val label: String) {
    Home("Início"),
    Chat("Conversas"),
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
    const val VERSION_NAME = "0.2.0-loop2"
    const val CURRENT_LOOP = "LOOP 2"
    const val TARGET_DEVICE = "ZTE Blade V50 Design / ZTE 8050"
    const val MODEL_STATUS = "Nenhum modelo ligado"
    const val PERMISSION_STATUS = "Nenhuma permissão especial pedida"

    val capabilities = listOf(
        CapabilityStatus(
            title = "Conversas",
            description = "Chat local persistente, separado por assunto.",
            status = "Activo neste APK",
            loop = "LOOP 2"
        ),
        CapabilityStatus(
            title = "Memória",
            description = "Factos e preferências consultáveis, editáveis e apagáveis.",
            status = "Planeado",
            loop = "LOOP 5"
        ),
        CapabilityStatus(
            title = "Ferramentas",
            description = "Acções tipadas, validadas e registadas no histórico.",
            status = "Planeado",
            loop = "LOOP 4"
        ),
        CapabilityStatus(
            title = "Aprovações",
            description = "Enviar, publicar ou apagar só depois da tua confirmação.",
            status = "Planeado",
            loop = "LOOP 6"
        )
    )
}
