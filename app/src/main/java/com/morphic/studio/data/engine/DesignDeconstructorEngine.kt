package com.morphic.studio.data.engine

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Base64
import com.morphic.studio.data.model.DesignDossier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class DesignDeconstructorEngine {

    @Serializable
    private data class VisionSpecPayload(
        val title: String,
        val uiStyle: String,
        val subStyles: List<String>,
        val displayFont: String,
        val bodyFont: String,
        val typographyNotes: String,
        val layoutAnatomy: String,
        val componentsDetected: List<String>,
        val screenUxNotes: String,
        val builderPrompt: String
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(65, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun extractHexPalette(bitmap: Bitmap, count: Int = 6): List<String> {
        val scaled = Bitmap.createScaledBitmap(bitmap, 72, 72, true)
        val buckets = HashMap<Int, Int>()
        for (y in 0 until scaled.height) {
            for (x in 0 until scaled.width) {
                val px = scaled.getPixel(x, y)
                if (Color.alpha(px) < 180) continue
                val r = (Color.red(px) / 20) * 20
                val g = (Color.green(px) / 20) * 20
                val b = (Color.blue(px) / 20) * 20
                val key = (r shl 16) or (g shl 8) or b
                buckets[key] = (buckets[key] ?: 0) + 1
            }
        }
        if (scaled !== bitmap) scaled.recycle()

        val sorted = buckets.entries.sortedByDescending { it.value }
        val chosen = mutableListOf<Int>()
        for ((rgb, _) in sorted) {
            if (chosen.size >= count) break
            if (chosen.all { dist(it, rgb) > 46.0 }) chosen.add(rgb)
        }
        if (chosen.size < count) {
            val sat = sorted.filter { sat(it.key) > 0.35f && it.value >= 3 }
                .sortedByDescending { sat(it.key) * it.value }
            for ((rgb, _) in sat) {
                if (chosen.size >= count) break
                if (chosen.all { dist(it, rgb) > 40.0 }) chosen.add(rgb)
            }
        }
        return chosen.map { rgb ->
            String.format("#%02X%02X%02X", (rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
        }.ifEmpty { listOf("#090A0D", "#111318", "#F4F6FA", "#7AA2F7") }
    }

    suspend fun analyzeDesignBitmap(
        bitmap: Bitmap,
        sourceLabel: String,
        sourceUrl: String,
        apiKey: String,
        modelId: String
    ): DesignDossier = withContext(Dispatchers.IO) {
        val hexPalette = extractHexPalette(bitmap, 6)
        if (apiKey.isNotBlank()) {
            val res = runCatching { callGeminiVision(bitmap, hexPalette, apiKey, modelId) }
            if (res.isSuccess) {
                val p = res.getOrThrow()
                return@withContext DesignDossier(
                    id = UUID.randomUUID().toString(),
                    title = p.title,
                    sourceLabel = sourceLabel,
                    sourceUrl = sourceUrl,
                    uiStyle = p.uiStyle,
                    subStyles = p.subStyles,
                    hexPalette = hexPalette,
                    displayFont = p.displayFont,
                    bodyFont = p.bodyFont,
                    typographyNotes = p.typographyNotes,
                    layoutAnatomy = p.layoutAnatomy,
                    componentsDetected = p.componentsDetected,
                    screenUxNotes = p.screenUxNotes,
                    builderPrompt = p.builderPrompt
                )
            }
        }
        buildLocalDossier(bitmap, hexPalette, sourceLabel, sourceUrl)
    }

    private fun callGeminiVision(
        bitmap: Bitmap,
        extractedHex: List<String>,
        apiKey: String,
        modelId: String
    ): VisionSpecPayload {
        val ratio = min(1f, 920f / max(bitmap.width, bitmap.height).toFloat())
        val resized = if (ratio < 1f) {
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * ratio).toInt().coerceAtLeast(1), (bitmap.height * ratio).toInt().coerceAtLeast(1), true)
        } else bitmap
        val baos = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 82, baos)
        if (resized !== bitmap) resized.recycle()
        val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

        val prompt = """
Analyze this UI/UX design screenshot concisely (no fluff).
Pixel hex swatches: ${extractedHex.joinToString(", ")}.
Return exact JSON: title, uiStyle, subStyles (2-3 short tags), displayFont, bodyFont, typographyNotes (1 short sentence), layoutAnatomy (grid, radius, borders), componentsDetected (4-6 short names), screenUxNotes (1-2 short sentences), builderPrompt (concise copy-ready engineering prompt with hex codes, fonts, layout & motion).
""".trimIndent()

        val schema = buildJsonObject {
            put("type", "OBJECT")
            put("properties", buildJsonObject {
                put("title", buildJsonObject { put("type", "STRING") })
                put("uiStyle", buildJsonObject { put("type", "STRING") })
                put("subStyles", buildJsonObject { put("type", "ARRAY"); put("items", buildJsonObject { put("type", "STRING") }) })
                put("displayFont", buildJsonObject { put("type", "STRING") })
                put("bodyFont", buildJsonObject { put("type", "STRING") })
                put("typographyNotes", buildJsonObject { put("type", "STRING") })
                put("layoutAnatomy", buildJsonObject { put("type", "STRING") })
                put("componentsDetected", buildJsonObject { put("type", "ARRAY"); put("items", buildJsonObject { put("type", "STRING") }) })
                put("screenUxNotes", buildJsonObject { put("type", "STRING") })
                put("builderPrompt", buildJsonObject { put("type", "STRING") })
            })
            put("required", buildJsonArray {
                listOf("title","uiStyle","subStyles","displayFont","bodyFont","typographyNotes","layoutAnatomy","componentsDetected","screenUxNotes","builderPrompt")
                    .forEach { add(JsonPrimitive(it)) }
            })
        }

        val payload = buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("role", "user")
                    put("parts", buildJsonArray {
                        add(buildJsonObject { put("text", prompt) })
                        add(buildJsonObject {
                            put("inlineData", buildJsonObject {
                                put("mimeType", "image/jpeg")
                                put("data", b64)
                            })
                        })
                    })
                })
            })
            put("generationConfig", buildJsonObject {
                put("temperature", 0.3)
                put("responseMimeType", "application/json")
                put("responseSchema", schema)
            })
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey"
        val req = Request.Builder().url(url).post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())).build()
        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw IllegalStateException("Vision ${resp.code}")
            val text = json.parseToJsonElement(body).jsonObject["candidates"]?.jsonArray?.get(0)?.jsonObject
                ?.get("content")?.jsonObject?.get("parts")?.jsonArray?.get(0)?.jsonObject
                ?.get("text")?.jsonPrimitive?.content ?: throw IllegalStateException("Empty vision text")
            return json.decodeFromString(VisionSpecPayload.serializer(), text)
        }
    }

    private fun buildLocalDossier(bitmap: Bitmap, hexPalette: List<String>, sourceLabel: String, sourceUrl: String): DesignDossier {
        val bgHex = hexPalette.firstOrNull() ?: "#090A0D"
        val bgColor = Color.parseColor(bgHex)
        val lum = (0.299 * Color.red(bgColor) + 0.587 * Color.green(bgColor) + 0.114 * Color.blue(bgColor)) / 255.0
        val isDark = lum < 0.45
        val style = if (isDark) "Dark Minimal / Card UI" else "Clean Light Flat UI"
        val prompt = """
Style: $style ($sourceLabel)
Palette: ${hexPalette.joinToString(", ")}
Fonts: Space Grotesk (Display) + Plus Jakarta Sans (Body)
Layout: Clean 8dp grid, crisp hairline borders, 260ms spring transitions.
""".trimIndent()

        return DesignDossier(
            id = UUID.randomUUID().toString(),
            title = "$sourceLabel Scan",
            sourceLabel = sourceLabel,
            sourceUrl = sourceUrl,
            uiStyle = style,
            subStyles = listOf(if (isDark) "Dark Polarity" else "Light Polarity", "${bitmap.width}×${bitmap.height}px"),
            hexPalette = hexPalette,
            displayFont = if (isDark) "Space Grotesk" else "Inter / Instrument Serif",
            bodyFont = "Plus Jakarta Sans",
            typographyNotes = "Add Gemini API key in Settings for AI Vision font & component detection.",
            layoutAnatomy = "Base $bgHex • ${hexPalette.size} quantized colors.",
            componentsDetected = listOf("Canvas", "Cards", "Navigation"),
            screenUxNotes = sourceUrl.ifBlank { "Imported screenshot" },
            builderPrompt = prompt
        )
    }

    private fun dist(a: Int, b: Int): Double {
        val dr = ((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)
        val dg = ((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)
        val db = (a and 0xFF) - (b and 0xFF)
        return sqrt((dr * dr + dg * dg + db * db).toDouble())
    }

    private fun sat(rgb: Int): Float {
        val r = ((rgb shr 16) and 0xFF) / 255f
        val g = ((rgb shr 8) and 0xFF) / 255f
        val b = (rgb and 0xFF) / 255f
        val mx = max(r, max(g, b))
        val mn = min(r, min(g, b))
        return if (mx == 0f) 0f else (mx - mn) / mx
    }
}
