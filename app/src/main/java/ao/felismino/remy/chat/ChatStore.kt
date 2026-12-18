package ao.felismino.remy.chat

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class RoutineItem(val id: Long, val text: String, val hour: Int, val minute: Int)

data class ReminderItem(val id: Long, val text: String, val triggerAt: Long, val done: Boolean)

data class ActionLogEntry(
    val action: String,
    val detail: String,
    val decision: String,
    val createdAt: Long
)

data class MemoryItem(
    val id: Long,
    val body: String,
    val updatedAt: Long
)

data class Conversation(
    val id: Long,
    val title: String,
    val updatedAt: Long
)

data class ChatMessage(
    val id: Long,
    val conversationId: Long,
    val role: String,
    val body: String,
    val createdAt: Long
) {
    val isUser: Boolean get() = role == ROLE_USER

    companion object {
        const val ROLE_USER = "user"
        const val ROLE_REMY = "remy"
    }
}

object ChatLogic {
    const val DEFAULT_TITLE = "Nova conversa"
    const val MAX_TITLE_LENGTH = 42

    fun titleFor(firstMessage: String): String {
        val clean = firstMessage.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return DEFAULT_TITLE
        return if (clean.length <= MAX_TITLE_LENGTH) {
            clean
        } else {
            clean.take(MAX_TITLE_LENGTH - 1).trimEnd() + "…"
        }
    }

    fun localReply(userMessage: String): String {
        val clean = userMessage.trim()
        return if (clean.isEmpty()) {
            "Estou aqui. Escreve o que precisas."
        } else {
            "Recebido e guardado neste telemóvel. Ainda não ligaste a tua chave gratuita do Gemini " +
                "nas Definições, por isso não vou fingir uma resposta inteligente. " +
                "A conversa fica guardada para continuarmos daqui."
        }
    }
}

/**
 * Local-only persistence for LOOP 2. Uses the Android framework SQLite so the
 * loop adds no dependency, no network and no permission. Data stays in the
 * app's private storage; backup remains disabled in the manifest.
 */
class ChatStore(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE conversations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                conversation_id INTEGER NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
                role TEXT NOT NULL,
                body TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE INDEX messages_conversation_idx ON messages(conversation_id, created_at)"
        )
        createNotesTable(db)
        createMemoriesTable(db)
        createActionLogTable(db)
        createRemindersTable(db)
        createRoutinesTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) createNotesTable(db)
        if (oldVersion < 3) createMemoriesTable(db)
        if (oldVersion < 4) createActionLogTable(db)
        if (oldVersion < 5) createRemindersTable(db)
        if (oldVersion < 6) createRoutinesTable(db)
    }

    private fun createRemindersTable(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS reminders (id INTEGER PRIMARY KEY AUTOINCREMENT, body TEXT NOT NULL, trigger_at INTEGER NOT NULL, done INTEGER NOT NULL DEFAULT 0)")
    }

    fun addReminder(text: String, triggerAt: Long): Long {
        val values = ContentValues().apply {
            put("body", text.trim()); put("trigger_at", triggerAt); put("done", 0)
        }
        return writableDatabase.insertOrThrow("reminders", null, values)
    }

    fun listReminders(): List<ReminderItem> {
        val items = mutableListOf<ReminderItem>()
        readableDatabase.query("reminders", arrayOf("id", "body", "trigger_at", "done"),
            "done = 0", null, null, null, "trigger_at ASC", "100").use { c ->
            while (c.moveToNext()) items += ReminderItem(c.getLong(0), c.getString(1), c.getLong(2), c.getInt(3) != 0)
        }
        return items
    }

    fun markReminderDone(id: Long) {
        writableDatabase.update("reminders", ContentValues().apply { put("done", 1) }, "id = ?", arrayOf(id.toString()))
    }

    fun deleteReminder(id: Long) {
        writableDatabase.delete("reminders", "id = ?", arrayOf(id.toString()))
    }

    private fun createRoutinesTable(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS routines (id INTEGER PRIMARY KEY AUTOINCREMENT, body TEXT NOT NULL, hour INTEGER NOT NULL, minute INTEGER NOT NULL)")
    }

    fun addRoutine(text: String, hour: Int, minute: Int): Long {
        val values = ContentValues().apply {
            put("body", text.trim()); put("hour", hour); put("minute", minute)
        }
        return writableDatabase.insertOrThrow("routines", null, values)
    }

    fun listRoutines(): List<RoutineItem> {
        val items = mutableListOf<RoutineItem>()
        readableDatabase.query("routines", arrayOf("id", "body", "hour", "minute"),
            null, null, null, null, "hour ASC, minute ASC", "100").use { c ->
            while (c.moveToNext()) items += RoutineItem(c.getLong(0), c.getString(1), c.getInt(2), c.getInt(3))
        }
        return items
    }

    fun deleteRoutine(id: Long) {
        writableDatabase.delete("routines", "id = ?", arrayOf(id.toString()))
    }

    private fun createNotesTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                body TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    private fun createMemoriesTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS memories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                body TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    fun addMemory(text: String): Long {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("body", text.trim())
            put("created_at", now)
            put("updated_at", now)
        }
        return writableDatabase.insertOrThrow("memories", null, values)
    }

    fun listMemories(): List<MemoryItem> {
        val items = mutableListOf<MemoryItem>()
        readableDatabase.query(
            "memories", arrayOf("id", "body", "updated_at"),
            null, null, null, null, "updated_at DESC", "200"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                items += MemoryItem(cursor.getLong(0), cursor.getString(1), cursor.getLong(2))
            }
        }
        return items
    }

    fun updateMemory(id: Long, text: String) {
        val values = ContentValues().apply {
            put("body", text.trim())
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("memories", values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteMemory(id: Long) {
        writableDatabase.delete("memories", "id = ?", arrayOf(id.toString()))
    }

    private fun createActionLogTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS action_log (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                action TEXT NOT NULL,
                detail TEXT NOT NULL,
                decision TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    fun logAction(action: String, detail: String, decision: String) {
        val values = ContentValues().apply {
            put("action", action)
            put("detail", detail)
            put("decision", decision)
            put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insertOrThrow("action_log", null, values)
    }

    fun listActionLog(): List<ActionLogEntry> {
        val items = mutableListOf<ActionLogEntry>()
        readableDatabase.query(
            "action_log", arrayOf("action", "detail", "decision", "created_at"),
            null, null, null, null, "created_at DESC", "50"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                items += ActionLogEntry(
                    cursor.getString(0), cursor.getString(1),
                    cursor.getString(2), cursor.getLong(3)
                )
            }
        }
        return items
    }

    fun addNote(text: String) {
        val values = ContentValues().apply {
            put("body", text.trim())
            put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insertOrThrow("notes", null, values)
    }

    fun listNotes(): List<String> {
        val notes = mutableListOf<String>()
        readableDatabase.query(
            "notes", arrayOf("body"), null, null, null, null, "created_at DESC", "50"
        ).use { cursor ->
            while (cursor.moveToNext()) notes += cursor.getString(0)
        }
        return notes
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    fun listConversations(): List<Conversation> {
        val result = mutableListOf<Conversation>()
        readableDatabase.query(
            "conversations",
            arrayOf("id", "title", "updated_at"),
            null,
            null,
            null,
            null,
            "updated_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += Conversation(
                    id = cursor.getLong(0),
                    title = cursor.getString(1),
                    updatedAt = cursor.getLong(2)
                )
            }
        }
        return result
    }

    fun createConversation(now: Long = System.currentTimeMillis()): Conversation {
        val values = ContentValues().apply {
            put("title", ChatLogic.DEFAULT_TITLE)
            put("created_at", now)
            put("updated_at", now)
        }
        val id = writableDatabase.insertOrThrow("conversations", null, values)
        return Conversation(id = id, title = ChatLogic.DEFAULT_TITLE, updatedAt = now)
    }

    fun deleteConversation(conversationId: Long) {
        writableDatabase.delete("messages", "conversation_id = ?", arrayOf(conversationId.toString()))
        writableDatabase.delete("conversations", "id = ?", arrayOf(conversationId.toString()))
    }

    fun listMessages(conversationId: Long): List<ChatMessage> {
        val result = mutableListOf<ChatMessage>()
        readableDatabase.query(
            "messages",
            arrayOf("id", "conversation_id", "role", "body", "created_at"),
            "conversation_id = ?",
            arrayOf(conversationId.toString()),
            null,
            null,
            "created_at ASC, id ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += ChatMessage(
                    id = cursor.getLong(0),
                    conversationId = cursor.getLong(1),
                    role = cursor.getString(2),
                    body = cursor.getString(3),
                    createdAt = cursor.getLong(4)
                )
            }
        }
        return result
    }

    /** Appends one message; titles a fresh conversation from its first user message. */
    fun appendMessage(conversationId: Long, role: String, text: String): List<ChatMessage> {
        val clean = text.trim()
        require(clean.isNotEmpty()) { "Mensagem vazia" }
        val now = System.currentTimeMillis()
        val db = writableDatabase
        db.beginTransaction()
        try {
            val isFirst = listMessages(conversationId).isEmpty()
            insertMessage(db, conversationId, role, clean, now)
            val values = ContentValues().apply {
                put("updated_at", now)
                if (isFirst && role == ChatMessage.ROLE_USER) {
                    put("title", ChatLogic.titleFor(clean))
                }
            }
            db.update("conversations", values, "id = ?", arrayOf(conversationId.toString()))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return listMessages(conversationId)
    }

    /** Local fallback used when no model key is configured yet. */
    fun sendMessage(conversationId: Long, text: String): List<ChatMessage> {
        appendMessage(conversationId, ChatMessage.ROLE_USER, text)
        return appendMessage(
            conversationId,
            ChatMessage.ROLE_REMY,
            ChatLogic.localReply(text)
        )
    }

    private fun insertMessage(
        db: SQLiteDatabase,
        conversationId: Long,
        role: String,
        body: String,
        createdAt: Long
    ) {
        val values = ContentValues().apply {
            put("conversation_id", conversationId)
            put("role", role)
            put("body", body)
            put("created_at", createdAt)
        }
        db.insertOrThrow("messages", null, values)
    }

    companion object {
        private const val DATABASE_NAME = "remy-chat.db"
        private const val DATABASE_VERSION = 6
    }
}
