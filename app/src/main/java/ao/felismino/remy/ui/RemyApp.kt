package ao.felismino.remy.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ao.felismino.remy.AppDestination
import ao.felismino.remy.AppInfo
import ao.felismino.remy.CapabilityStatus
import ao.felismino.remy.model.ModelSettings
import ao.felismino.remy.ui.theme.RemyAgenteTheme

@Composable
fun RemyApp() {
    var destination by rememberSaveable { mutableStateOf(AppDestination.Home) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { RemyTopBar(destination) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                AppDestination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destination = item },
                        icon = { DestinationIcon(item, destination == item) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        when (destination) {
            AppDestination.Home -> HomeScreen(padding)
            AppDestination.Chat -> ChatScreen(padding)
            AppDestination.Memory -> MemoryScreen(padding)
            AppDestination.Settings -> SettingsScreen(padding)
        }
    }
}

@Composable
private fun RemyTopBar(destination: AppDestination) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RemyMark()
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = AppInfo.APP_NAME,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = destination.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        StatusPill(AppInfo.CURRENT_LOOP)
    }
}

@Composable
private fun RemyMark() {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(MaterialTheme.colorScheme.primary)
            .semantics { contentDescription = "Marca Remy Agente" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(30.dp)) {
            drawCircle(
                color = Color(0xFFD99A2B),
                radius = size.minDimension * 0.42f,
                style = Stroke(width = 3.dp.toPx())
            )
            drawLine(
                color = Color(0xFFF7F3EA),
                start = Offset(size.width * 0.40f, size.height * 0.72f),
                end = Offset(size.width * 0.40f, size.height * 0.30f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFF7F3EA),
                start = Offset(size.width * 0.40f, size.height * 0.34f),
                end = Offset(size.width * 0.63f, size.height * 0.34f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFF7F3EA),
                start = Offset(size.width * 0.55f, size.height * 0.52f),
                end = Offset(size.width * 0.70f, size.height * 0.72f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFFC8553D),
                radius = 3.dp.toPx(),
                center = Offset(size.width * 0.82f, size.height * 0.18f)
            )
        }
    }
}

@Composable
private fun DestinationIcon(destination: AppDestination, selected: Boolean) {
    val color = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Canvas(
        modifier = Modifier
            .size(24.dp)
            .semantics { contentDescription = destination.label }
    ) {
        when (destination) {
            AppDestination.Home -> {
                drawLine(color, Offset(size.width * .18f, size.height * .52f), Offset(size.width * .50f, size.height * .20f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .50f, size.height * .20f), Offset(size.width * .82f, size.height * .52f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .28f, size.height * .46f), Offset(size.width * .28f, size.height * .82f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .72f, size.height * .46f), Offset(size.width * .72f, size.height * .82f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .28f, size.height * .82f), Offset(size.width * .72f, size.height * .82f), 2.5.dp.toPx(), StrokeCap.Round)
            }
            AppDestination.Chat -> {
                drawLine(color, Offset(size.width * .18f, size.height * .24f), Offset(size.width * .82f, size.height * .24f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .18f, size.height * .24f), Offset(size.width * .18f, size.height * .66f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .82f, size.height * .24f), Offset(size.width * .82f, size.height * .66f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .18f, size.height * .66f), Offset(size.width * .42f, size.height * .66f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .42f, size.height * .66f), Offset(size.width * .34f, size.height * .86f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .58f, size.height * .66f), Offset(size.width * .82f, size.height * .66f), 2.5.dp.toPx(), StrokeCap.Round)
                drawCircle(Color(0xFFD99A2B), radius = 3.dp.toPx(), center = Offset(size.width * .50f, size.height * .45f))
            }
            AppDestination.Memory -> {
                drawCircle(color, radius = size.minDimension * .34f, style = Stroke(2.5.dp.toPx()))
                drawLine(color, Offset(size.width * .50f, size.height * .30f), Offset(size.width * .50f, size.height * .70f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(color, Offset(size.width * .34f, size.height * .44f), Offset(size.width * .66f, size.height * .44f), 2.5.dp.toPx(), StrokeCap.Round)
                drawCircle(Color(0xFFD99A2B), radius = 3.dp.toPx(), center = Offset(size.width * .50f, size.height * .58f))
            }
            AppDestination.Settings -> {
                drawCircle(color, radius = size.minDimension * .17f, style = Stroke(2.5.dp.toPx()))
                drawCircle(color, radius = size.minDimension * .36f, style = Stroke(2.dp.toPx()))
                drawCircle(Color(0xFFD99A2B), radius = 3.dp.toPx(), center = Offset(size.width * .82f, size.height * .18f))
            }
        }
    }
}

@Composable
private fun HomeScreen(padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HeroCard() }
        item {
            Column {
                Text(
                    text = "Construção por loops",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Cada capacidade entra separada, testada e aprovada. Nada finge estar pronto antes de estar.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(AppInfo.capabilities) { capability ->
            CapabilityCard(capability)
        }
        item {
            Text(
                text = "No ${AppInfo.CURRENT_LOOP}, o Remy usa provedores gratuitos à tua escolha (Gemini, Groq ou OpenRouter), lembretes/rotinas, bolha flutuante e acessibilidade com captura — sempre sob a tua aprovação.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun HeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            StatusPill("Acessibilidade consentida", dark = true)
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Olá, Felismino.",
                style = MaterialTheme.typography.displaySmall
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Sou o Remy a nascer dentro do teu ZTE: rápido, privado e sob o teu controlo.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroFact("0 Kz", "custo inicial")
                HeroFact("Sem chaves", "no APK")
                HeroFact("Permissões", "só a teu pedido")
            }
        }
    }
}

@Composable
private fun HeroFact(value: String, label: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(value, style = MaterialTheme.typography.labelLarge)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CapabilityCard(capability: CapabilityStatus) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(
                        if (capability.status.startsWith("Activo")) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    )
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(capability.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        capability.loop,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    capability.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                StatusPill(capability.status)
            }
        }
    }
}

@Composable
private fun SettingsScreen(padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Definições", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Nesta fase, as definições mostram o estado real da base. Controlos editáveis entram com cada funcionalidade.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            SettingsCard(
                title = "Aplicação",
                rows = listOf(
                    "Versão" to AppInfo.VERSION_NAME,
                    "Loop actual" to AppInfo.CURRENT_LOOP,
                    "Dispositivo-alvo" to AppInfo.TARGET_DEVICE
                )
            )
        }
        item { ModelSettingsCard() }
        item { ActionLogCard() }
        item { AccessibilityCard() }
        item { OverlayCard() }
        item {
            SettingsCard(
                title = "Privacidade e custo",
                rows = listOf(
                    "Motor" to AppInfo.MODEL_STATUS,
                    "Permissões" to AppInfo.PERMISSION_STATUS,
                    "Cópia de segurança" to "Desactivada nesta base",
                    "Billing" to "Nada activado"
                )
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Regra da casa", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "O Remy só age dentro do que aprovares. Pagamentos, palavras-passe e códigos de verificação nunca são automatizados.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, rows: List<Pair<String, String>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            rows.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        row.first,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        row.second,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (index < rows.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}


@Composable
private fun AccessibilityCard() {
    val context = LocalContext.current
    val enabled = ao.felismino.remy.accessibility.RemyAccessibilityService.isEnabled()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("Acessibilidade", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                if (enabled) {
                    "Activa. O Remy pode ler o ecrã, fazer gestos, tocar, escrever e capturar o ecrã (análise visual só com Gemini) — sempre com a tua aprovação em cada acção. Nunca senhas."
                } else {
                    "Desligada. Só tu a podes activar nas definições do Android. Sem ela, o Remy não lê, não captura nem toca no ecrã."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                context.startActivity(
                    android.content.Intent(
                        android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
                    )
                )
            }) {
                Text("Abrir definições de acessibilidade")
            }
        }
    }
}

@Composable
private fun ActionLogCard() {
    val context = LocalContext.current
    val entries = remember {
        ao.felismino.remy.chat.ChatStore(context).listActionLog()
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("Registo de acções", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            if (entries.isEmpty()) {
                Text(
                    "Ainda nenhuma acção com aprovação. Abrir apps, ligações ou partilhar aparece aqui.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                entries.take(10).forEach { entry ->
                    Text(
                        "${if (entry.decision == "aprovado") "✅" else "⛔"} ${entry.action}: ${entry.detail}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}


@Composable
private fun OverlayCard() {
    val context = LocalContext.current
    var feedback by remember { mutableStateOf<String?>(null) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("Bolha flutuante", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "Um botão R sobre as outras apps para abrires o Remy depressa. " +
                    "Toque longo na bolha fecha-a. Precisa da permissão «sobrepor a outras apps».",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    if (android.provider.Settings.canDrawOverlays(context)) {
                        context.startService(
                            android.content.Intent(context, ao.felismino.remy.overlay.OverlayService::class.java)
                        )
                        feedback = "Bolha activa. Procura o R no canto do ecrã."
                    } else {
                        context.startActivity(
                            android.content.Intent(
                                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:" + context.packageName)
                            )
                        )
                        feedback = "Activa «sobrepor» para o Remy Agente e volta aqui."
                    }
                }) { Text("Mostrar bolha") }
                OutlinedButton(onClick = {
                    context.stopService(
                        android.content.Intent(context, ao.felismino.remy.overlay.OverlayService::class.java)
                    )
                    feedback = "Bolha desligada."
                }) { Text("Esconder") }
            }
            feedback?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun ModelSettingsCard() {
    val context = LocalContext.current
    val settings = remember { ModelSettings(context) }
    var hasKey by remember { mutableStateOf(settings.hasApiKey()) }
    var keyDraft by remember { mutableStateOf("") }
    var modelDraft by remember { mutableStateOf(settings.modelName) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("Motor de modelo — provedores gratuitos", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            var provider by remember { mutableStateOf(settings.provider) }
            val providerLabel = when (provider) {
                ModelSettings.PROVIDER_GROQ -> "Groq"
                ModelSettings.PROVIDER_OPENROUTER -> "OpenRouter"
                else -> "Gemini"
            }
            val keyPortal = when (provider) {
                ModelSettings.PROVIDER_GROQ -> "console.groq.com"
                ModelSettings.PROVIDER_OPENROUTER -> "openrouter.ai"
                else -> "aistudio.google.com/apikey"
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ModelSettings.PROVIDER_GEMINI to "Gemini",
                    ModelSettings.PROVIDER_GROQ to "Groq",
                    ModelSettings.PROVIDER_OPENROUTER to "OpenRouter"
                ).forEach { (id, label) ->
                    if (provider == id) {
                        Button(onClick = {}) { Text(label) }
                    } else {
                        OutlinedButton(onClick = {
                            settings.provider = id
                            provider = id
                            hasKey = settings.hasApiKey()
                            modelDraft = settings.modelName
                            feedback = "Provedor: $label. Cola a chave gratuita dele e guarda."
                        }) { Text(label) }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Pedidos ao modelo neste telemóvel: ${settings.usageCount}. " +
                    "Chaves gratuitas: Gemini em aistudio.google.com/apikey, " +
                    "Groq em console.groq.com, OpenRouter em openrouter.ai (modelos :free).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (hasKey) {
                    "Chave do $providerLabel guardada e cifrada neste telemóvel. O Remy já responde com o modelo."
                } else {
                    "Cria uma chave gratuita em $keyPortal (sem cartão) e cola-a aqui. " +
                        "Ela fica cifrada neste telemóvel e nunca entra no código nem no GitHub."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = keyDraft,
                onValueChange = { keyDraft = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        if (hasKey) {
                            "Nova chave da API ($providerLabel)"
                        } else {
                            "Chave da API do $providerLabel"
                        }
                    )
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = modelDraft,
                onValueChange = { modelDraft = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Modelo") },
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = keyDraft.isNotBlank() || modelDraft != settings.modelName,
                    onClick = {
                        if (keyDraft.isNotBlank()) {
                            settings.saveApiKey(keyDraft)
                            keyDraft = ""
                            hasKey = true
                        }
                        settings.modelName = modelDraft
                        modelDraft = settings.modelName
                        feedback = "Guardado. Volta às Conversas e fala com o Remy."
                    }
                ) {
                    Text("Guardar")
                }
                if (hasKey) {
                    OutlinedButton(onClick = {
                        settings.deleteApiKey()
                        hasKey = false
                        feedback = "Chave apagada deste telemóvel."
                    }) {
                        Text("Apagar chave")
                    }
                }
            }
            feedback?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                if (provider == ModelSettings.PROVIDER_GEMINI) {
                    "Nota de privacidade: no nível gratuito do Gemini, a Google pode usar o conteúdo enviado para melhorar os produtos dela. Não coles segredos nas conversas."
                } else {
                    "Nota de privacidade: verifica os termos do nível gratuito de $providerLabel antes de enviares dados sensíveis. A ferramenta ver_ecra só funciona com o Gemini."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatusPill(text: String, dark: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (dark) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
        contentColor = if (dark) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun RemyAppPreview() {
    RemyAgenteTheme {
        RemyApp()
    }
}
