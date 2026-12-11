package com.morphic.studio.data.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.morphic.studio.data.model.DesignDossier
import com.morphic.studio.data.model.GeminiModelOption
import com.morphic.studio.data.model.SavedBookmark
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

class MorphicStorage(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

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
        val stored = prefs.getString(KEY_MODEL, GeminiModelOption.GEMINI_2_5_FLASH.modelId)
        return GeminiModelOption.entries.firstOrNull { it.modelId == stored }
            ?: GeminiModelOption.GEMINI_2_5_FLASH
    }

    fun saveSelectedModel(opt: GeminiModelOption) {
        prefs.edit().putString(KEY_MODEL, opt.modelId).apply()
    }

    fun loadDossiers(): List<DesignDossier> = runCatching {
        val f = File(context.filesDir, DOSSIERS_FILE)
        if (!f.exists()) return emptyList()
        json.decodeFromString(ListSerializer(DesignDossier.serializer()), f.readText())
    }.getOrDefault(emptyList())

    fun saveDossiers(list: List<DesignDossier>) {
        runCatching {
            val f = File(context.filesDir, DOSSIERS_FILE)
            f.writeText(json.encodeToString(ListSerializer(DesignDossier.serializer()), list))
        }
    }

    fun loadBookmarks(): List<SavedBookmark> = runCatching {
        val f = File(context.filesDir, BOOKMARKS_FILE)
        if (!f.exists()) return emptyList()
        json.decodeFromString(ListSerializer(SavedBookmark.serializer()), f.readText())
    }.getOrDefault(emptyList())

    fun saveBookmarks(list: List<SavedBookmark>) {
        runCatching {
            val f = File(context.filesDir, BOOKMARKS_FILE)
            f.writeText(json.encodeToString(ListSerializer(SavedBookmark.serializer()), list))
        }
    }

    companion object {
        private const val PREFS_NAME = "morphic_v2_secure"
        private const val KEY_API = "gemini_api_key"
        private const val KEY_MODEL = "gemini_model_id"
        private const val DOSSIERS_FILE = "vault_dossiers.json"
        private const val BOOKMARKS_FILE = "vault_bookmarks.json"
    }
}
