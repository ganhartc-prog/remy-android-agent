package ao.felismino.remy.model

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Stores the user's own Gemini API key encrypted with an Android Keystore
 * AES-GCM key. The plaintext key never touches disk, logs or the APK.
 */
class ModelSettings(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var provider: String
        get() = prefs.getString(KEY_PROVIDER, PROVIDER_GEMINI) ?: PROVIDER_GEMINI
        set(value) { prefs.edit().putString(KEY_PROVIDER, value).apply() }

    val usageCount: Int get() = prefs.getInt(KEY_USAGE, 0)
    fun countUsage() { prefs.edit().putInt(KEY_USAGE, usageCount + 1).apply() }

    private fun suffix(): String = if (provider == PROVIDER_GEMINI) "" else "_$provider"
    private fun defaultModel(): String = when (provider) {
        PROVIDER_GROQ -> "llama-3.3-70b-versatile"
        PROVIDER_OPENROUTER -> "meta-llama/llama-3.3-70b-instruct:free"
        else -> DEFAULT_MODEL
    }

    var modelName: String
        get() = prefs.getString(KEY_MODEL + suffix(), defaultModel()) ?: defaultModel()
        set(value) {
            prefs.edit().putString(KEY_MODEL + suffix(), value.trim().ifEmpty { defaultModel() }).apply()
        }

    fun hasApiKey(): Boolean = prefs.contains(KEY_CIPHERTEXT + suffix())

    fun saveApiKey(apiKey: String) {
        val clean = apiKey.trim()
        require(clean.isNotEmpty()) { "Chave vazia" }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val ciphertext = cipher.doFinal(clean.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString(KEY_IV + suffix(), Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString(KEY_CIPHERTEXT + suffix(), Base64.encodeToString(ciphertext, Base64.NO_WRAP))
            .apply()
    }

    fun apiKey(): String? {
        val iv = prefs.getString(KEY_IV + suffix(), null) ?: return null
        val ciphertext = prefs.getString(KEY_CIPHERTEXT + suffix(), null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey(),
                GCMParameterSpec(GCM_TAG_BITS, Base64.decode(iv, Base64.NO_WRAP))
            )
            String(
                cipher.doFinal(Base64.decode(ciphertext, Base64.NO_WRAP)),
                Charsets.UTF_8
            )
        } catch (e: Exception) {
            null
        }
    }

    fun deleteApiKey() {
        prefs.edit().remove(KEY_IV + suffix()).remove(KEY_CIPHERTEXT + suffix()).apply()
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let {
            return it.secretKey
        }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        const val PROVIDER_GEMINI = "gemini"
        const val PROVIDER_GROQ = "groq"
        const val PROVIDER_OPENROUTER = "openrouter"
        private const val KEY_PROVIDER = "provider"
        private const val KEY_USAGE = "usage_count"
        private const val PREFS_NAME = "remy-model"
        private const val KEY_MODEL = "model_name"
        private const val KEY_IV = "api_key_iv"
        private const val KEY_CIPHERTEXT = "api_key_ciphertext"
        private const val KEY_ALIAS = "remy_gemini_key"
        private const val KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
    }
}
