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

    private val json = Json { ignoreUnknownKeys = true }

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "morphic_v3_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {
        context.getSharedPreferences("morphic_v3_fallback", Context.MODE_PRIVATE)
    }

    fun getApiKey(): String = prefs.getString("api_key", "").orEmpty().trim()
    fun saveApiKey(key: String) { prefs.edit().putString("api_key", key.trim()).apply() }

    fun getSelectedModel(): GeminiModelOption {
        val id = prefs.getString("model_id", GeminiModelOption.GEMINI_4_HYDROGEN.modelId)
        return GeminiModelOption.entries.firstOrNull { it.modelId == id }
            ?: GeminiModelOption.GEMINI_4_HYDROGEN
    }

    fun saveSelectedModel(opt: GeminiModelOption) {
        prefs.edit().putString("model_id", opt.modelId).apply()
    }

    fun loadDossiers(): List<DesignDossier> = runCatching {
        val f = File(context.filesDir, "v3_dossiers.json")
        if (!f.exists()) return emptyList()
        json.decodeFromString(ListSerializer(DesignDossier.serializer()), f.readText())
    }.getOrDefault(emptyList())

    fun saveDossiers(list: List<DesignDossier>) {
        runCatching {
            File(context.filesDir, "v3_dossiers.json")
                .writeText(json.encodeToString(ListSerializer(DesignDossier.serializer()), list))
        }
    }

    fun loadBookmarks(): List<SavedBookmark> = runCatching {
        val f = File(context.filesDir, "v3_bookmarks.json")
        if (!f.exists()) return emptyList()
        json.decodeFromString(ListSerializer(SavedBookmark.serializer()), f.readText())
    }.getOrDefault(emptyList())

    fun saveBookmarks(list: List<SavedBookmark>) {
        runCatching {
            File(context.filesDir, "v3_bookmarks.json")
                .writeText(json.encodeToString(ListSerializer(SavedBookmark.serializer()), list))
        }
    }
}
