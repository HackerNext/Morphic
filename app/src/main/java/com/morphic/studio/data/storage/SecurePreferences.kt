package com.morphic.studio.data.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.morphic.studio.data.model.EngineMode
import com.morphic.studio.data.model.GeminiModelOption

class SecurePreferences(context: Context) {

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {
        context.getSharedPreferences("${PREFS_NAME}_fallback", Context.MODE_PRIVATE)
    }

    fun getApiKey(): String = prefs.getString(KEY_API, "").orEmpty()

    fun saveApiKey(key: String) {
        prefs.edit().putString(KEY_API, key.trim()).apply()
    }

    fun getSelectedModel(): GeminiModelOption {
        val stored = prefs.getString(KEY_MODEL, GeminiModelOption.GEMINI_4_NEON.modelId)
        return GeminiModelOption.entries.firstOrNull { it.modelId == stored }
            ?: GeminiModelOption.GEMINI_4_NEON
    }

    fun saveSelectedModel(option: GeminiModelOption) {
        prefs.edit().putString(KEY_MODEL, option.modelId).apply()
    }

    fun getEngineMode(): EngineMode {
        val defaultMode = if (getApiKey().isNotBlank()) EngineMode.GEMINI_API else EngineMode.OFFLINE_ENGINE
        val stored = prefs.getString(KEY_ENGINE_MODE, defaultMode.name)
        return EngineMode.entries.firstOrNull { it.name == stored } ?: defaultMode
    }

    fun saveEngineMode(mode: EngineMode) {
        prefs.edit().putString(KEY_ENGINE_MODE, mode.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "morphic_secure_prefs"
        private const val KEY_API = "gemini_api_key"
        private const val KEY_MODEL = "gemini_model_id"
        private const val KEY_ENGINE_MODE = "engine_mode"
    }
}
