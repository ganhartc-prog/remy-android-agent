package ao.felismino.remy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.felismino.remy.chat.ChatMessage
import ao.felismino.remy.chat.ChatStore
import ao.felismino.remy.chat.Conversation
import ao.felismino.remy.model.GeminiClient
import ao.felismino.remy.model.ModelResult
import ao.felismino.remy.model.ModelSettings
import ao.felismino.remy.model.OpenAiClient
import ao.felismino.remy.tools.RemyTools
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Looper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val store = remember { ChatStore(context) }
    val modelSettings = remember { ModelSettings(context) }
    val ttsController = remember { RemyTtsController(context.applicationContext) }
    DisposableEffect(ttsController) {
        onDispose { ttsController.shutdown() }
    }

    var conversations by remember { mutableStateOf(store.listConversations()) }
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var draft by rememberSaveable { mutableStateOf("") }
    var showList by rememberSaveable { mutableStateOf(true) }
    var pendingDelete by remember { mutableStateOf<Conversation?>(null) }
    var sending by remember { mutableStateOf(false) }
    val stopRequested = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    var pendingApproval by remember {
        mutableStateOf<Pair<String, (Boolean) -> Unit>?>(null)
    }

    fun refresh(selectId: Long? = selectedId) {
        conversations = store.listConversations()
        selectedId = selectId
        messages = selectId?.let { store.listMessages(it) } ?: emptyList()
    }

    LaunchedEffect(Unit) {
        if (selectedId == null && conversations.isNotEmpty()) {
            refresh(conversations.first().id)
        } else {
            refresh(selectedId)
        }
    }

    val selected = conversations.firstOrNull { it.id == selectedId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .imePadding()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val activeProviderLabel = when (modelSettings.provider) {
                    ModelSettings.PROVIDER_GROQ -> "Groq"
                    ModelSettings.PROVIDER_OPENROUTER -> "OpenRouter"
                    else -> "Gemini"
                }
                Text("Conversas", style = MaterialTheme.typography.headlineMedium)
                Text(
                    if (modelSettings.hasApiKey()) {
                        "Guardadas neste telemóvel · $activeProviderLabel ligado."
                    } else {
                        "Guardadas neste telemóvel. Liga a chave gratuita nas Definições."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(onClick = {
                val created = store.createConversation()
                refresh(created.id)
                showList = false
            }) {
                Text("Nova")
            }
        }

        Spacer(Modifier.height(12.dp))

        if (conversations.isEmpty()) {
            EmptyChatCard(onNew = {
                val created = store.createConversation()
                refresh(created.id)
                showList = false
            })
            return@Column
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (showList) {
                Button(onClick = { showList = false }) { Text("Abrir conversa") }
            } else {
                OutlinedButton(onClick = { showList = true }) { Text("Ver conversas") }
            }
            selected?.let { conversation ->
                OutlinedButton(onClick = { pendingDelete = conversation }) {
                    Text("Apagar")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (showList) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(conversations, key = { it.id }) { conversation ->
                    ConversationRow(
                        conversation = conversation,
                        selected = conversation.id == selectedId,
                        onClick = {
                            refresh(conversation.id)
                            showList = false
                        }
                    )
                }
            }
        } else {
            Text(
                text = selected?.title ?: "Conversa",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2
            )
            Spacer(Modifier.height(8.dp))

            val listState = rememberLazyListState()
            LaunchedEffect(messages.size) {
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.lastIndex)
                }
            }

            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Escreve a primeira mensagem.\nEla fica guardada mesmo se fechares a app.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        MessageBubble(
                            message = message,
                            onSpeak = { ttsController.speak(it) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val voiceLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        val spoken = result.data
                            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                            ?.firstOrNull()
                        if (!spoken.isNullOrBlank()) draft = spoken
                    }
                }
                OutlinedButton(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-PT")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Fala para o Remy…")
                    }
                    runCatching { voiceLauncher.launch(intent) }
                }) { Text("🎙") }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Mensagem para o Remy…") },
                    maxLines = 4
                )
                Button(
                    enabled = draft.isNotBlank() && selectedId != null && !sending,
                    onClick = {
                        val id = selectedId ?: return@Button
                        val text = draft
                        draft = ""
                        val apiKey = modelSettings.apiKey()
                        if (apiKey == null) {
                            messages = store.sendMessage(id, text)
                            conversations = store.listConversations()
                        } else {
                            sending = true
                            stopRequested.set(false)
                            messages = store.appendMessage(
                                id,
                                ChatMessage.ROLE_USER,
                                text
                            )
                            conversations = store.listConversations()
                            val history = messages
                            val tools = RemyTools(context, store) { _, detail ->
                                val latch = java.util.concurrent.CountDownLatch(1)
                                var decision = false
                                Handler(Looper.getMainLooper()).post {
                                    pendingApproval = detail to { approved ->
                                        decision = approved
                                        latch.countDown()
                                    }
                                }
                                latch.await(120, java.util.concurrent.TimeUnit.SECONDS)
                                decision
                            }
                            Thread {
                                val memories = store.listMemories().map { it.body }
                                modelSettings.countUsage()
                                val result = when (modelSettings.provider) {
                                    ModelSettings.PROVIDER_GROQ -> OpenAiClient(
                                        apiKey, modelSettings.modelName,
                                        "https://api.groq.com/openai/v1"
                                    ).generateWithTools(history, tools, memories) { stopRequested.get() }
                                    ModelSettings.PROVIDER_OPENROUTER -> OpenAiClient(
                                        apiKey, modelSettings.modelName,
                                        "https://openrouter.ai/api/v1"
                                    ).generateWithTools(history, tools, memories) { stopRequested.get() }
                                    else -> GeminiClient(apiKey, modelSettings.modelName)
                                        .generateWithTools(history, tools, memories, shouldStop = { stopRequested.get() }) {}
                                }
                                val reply = when (result) {
                                    is ModelResult.Success -> result.text
                                    is ModelResult.Failure -> "⚠️ " + result.message
                                }
                                Handler(Looper.getMainLooper()).post {
                                    messages = store.appendMessage(
                                        id,
                                        ChatMessage.ROLE_REMY,
                                        reply
                                    )
                                    conversations = store.listConversations()
                                    sending = false
                                }
                            }.start()
                        }
                    }
                ) {
                    Text(if (sending) "A pensar…" else "Enviar")
                }
                if (sending) {
                    OutlinedButton(onClick = { stopRequested.set(true) }) {
                        Text("⏹ Parar")
                    }
                }
            }
        }
    }

    pendingApproval?.let { (detail, decide) ->
        AlertDialog(
            onDismissRequest = {
                pendingApproval = null
                decide(false)
            },
            title = { Text("Aprovar acção?") },
            text = {
                Text(
                    text = "O Remy quer executar:\n\n$detail",
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingApproval = null
                    decide(true)
                }) {
                    Text("Aprovar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingApproval = null
                    decide(false)
                }) {
                    Text("Recusar")
                }
            }
        )
    }

    pendingDelete?.let { conversation ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Apagar conversa?") },
            text = { Text("“${conversation.title}” e as suas mensagens serão apagadas deste telemóvel.") },
            confirmButton = {
                TextButton(onClick = {
                    store.deleteConversation(conversation.id)
                    pendingDelete = null
                    val remaining = store.listConversations()
                    refresh(remaining.firstOrNull()?.id)
                    showList = true
                }) {
                    Text("Apagar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EmptyChatCard(onNew: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text("Ainda não há conversas.", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "Cria a primeira. Tudo fica guardado localmente, sem conta, sem rede e sem custos.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onNew) { Text("Criar conversa") }
        }
    }
}

@Composable
private fun ConversationRow(
    conversation: Conversation,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(
            conversation.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 2
        )
        Spacer(Modifier.height(4.dp))
        Text(
            formatDate(conversation.updatedAt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    onSpeak: (String) -> Unit
) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 6.dp,
                        bottomEnd = if (isUser) 6.dp else 20.dp
                    )
                )
                .background(
                    if (isUser) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = if (isUser) "Tu" else "Remy",
                style = MaterialTheme.typography.labelLarge,
                color = if (isUser) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = message.body,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isUser) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            if (!isUser) {
                TextButton(onClick = { onSpeak(message.body) }) { Text("🔊 Ouvir") }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatTime(message.createdAt),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isUser) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

private class RemyTtsController(private val appContext: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var initializing = false
    @Volatile
    private var disposed = false
    private var pendingText: String? = null

    fun speak(text: String) {
        if (disposed || text.isBlank()) return
        val current = tts
        if (current != null && ready) {
            current.speak(text, TextToSpeech.QUEUE_FLUSH, null, "remy")
            return
        }
        pendingText = text
        if (initializing) return
        initializing = true
        tts = TextToSpeech(appContext) { status ->
            initializing = false
            val engine = tts
            if (disposed || engine == null) {
                engine?.stop()
                engine?.shutdown()
                return@TextToSpeech
            }
            if (status == TextToSpeech.SUCCESS) {
                ready = true
                engine.language = Locale.forLanguageTag("pt-PT")
                val toSpeak = pendingText
                pendingText = null
                if (!toSpeak.isNullOrBlank()) {
                    engine.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null, "remy")
                }
            } else {
                ready = false
                pendingText = null
                engine.shutdown()
                tts = null
            }
        }
    }

    fun shutdown() {
        disposed = true
        pendingText = null
        ready = false
        initializing = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

private fun formatDate(epochMillis: Long): String =
    SimpleDateFormat("d MMM yyyy · HH:mm", Locale.forLanguageTag("pt-AO")).format(Date(epochMillis))

private fun formatTime(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.forLanguageTag("pt-AO")).format(Date(epochMillis))
