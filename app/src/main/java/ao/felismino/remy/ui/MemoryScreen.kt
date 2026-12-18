package ao.felismino.remy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ao.felismino.remy.chat.ChatStore
import ao.felismino.remy.chat.MemoryItem

@Composable
fun MemoryScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val store = remember { ChatStore(context) }
    var memories by remember { mutableStateOf(store.listMemories()) }
    var draft by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<MemoryItem?>(null) }
    var editText by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<MemoryItem?>(null) }

    fun refresh() {
        memories = store.listMemories()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Text("Memória", style = MaterialTheme.typography.headlineLarge)
        Text(
            "O que o Remy lembra entre conversas. Edita ou apaga quando quiseres — fica só neste telemóvel.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nova memória") },
            placeholder = { Text("Ex.: Prefiro respostas curtas e diretas") }
        )
        Spacer(Modifier.height(8.dp))
        Button(
            enabled = draft.isNotBlank(),
            onClick = {
                store.addMemory(draft)
                draft = ""
                refresh()
            }
        ) {
            Text("Guardar memória")
        }
        Spacer(Modifier.height(16.dp))

        if (memories.isEmpty()) {
            Text(
                "Ainda sem memórias. Pede ao Remy «lembra-te de que…» ou guarda a primeira aqui.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(memories, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(item.body, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    editing = item
                                    editText = item.body
                                }) {
                                    Text("Editar")
                                }
                                OutlinedButton(onClick = { pendingDelete = item }) {
                                    Text("Apagar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { item ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Editar memória") },
            text = {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editText.isNotBlank(),
                    onClick = {
                        store.updateMemory(item.id, editText)
                        editing = null
                        refresh()
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text("Cancelar") }
            }
        )
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Apagar esta memória?") },
            text = { Text(item.body) },
            confirmButton = {
                TextButton(onClick = {
                    store.deleteMemory(item.id)
                    pendingDelete = null
                    refresh()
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
