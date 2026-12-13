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
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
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
        val title: String = "UI Design Scan",
        val uiStyle: String = "Modern UI",
        val subStyles: List<String> = emptyList(),
        val displayFont: String = "Space Grotesk",
        val bodyFont: String = "Inter",
        val typographyNotes: String = "",
        val layoutAnatomy: String = "",
        val componentsDetected: List<String> = emptyList(),
        val screenUxNotes: String = "",
        val builderPrompt: String = ""
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(70, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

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
            val satList = sorted.filter { sat(it.key) > 0.35f && it.value >= 3 }
                .sortedByDescending { sat(it.key) * it.value }
            for ((rgb, _) in satList) {
                if (chosen.size >= count) break
                if (chosen.all { dist(it, rgb) > 40.0 }) chosen.add(rgb)
            }
        }
        return chosen.map { rgb ->
            String.format("#%02X%02X%02X", (rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
        }.ifEmpty { listOf("#090A0D", "#111318", "#F4F6FA", "#7AA2F7") }
    }

    suspend fun testApiKey(rawKey: String, preferredModel: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isEmpty()) return@withContext false to "Enter an API key first"

        val candidates = listOf(
            preferredModel,
            "gemini-4-hydrogen",
            "gemini-3.8-flash",
            "gemini-3.5-flash-lite"
        ).distinct()

        var lastErr = "Connection failed"
        for (model in candidates) {
            val attempt = runCatching {
                val payload = buildJsonObject {
                    put("contents", buildJsonArray {
                        add(buildJsonObject {
                            put("role", "user")
                            put("parts", buildJsonArray {
                                add(buildJsonObject { put("text", "Reply with OK") })
                            })
                        })
                    })
                }
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
                val req = Request.Builder()
                    .url(url)
                    .header("x-goog-api-key", key)
                    .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()

                client.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("HTTP ${resp.code}: ${extractGoogleError(body)}")
                    }
                    model
                }
            }
            if (attempt.isSuccess) {
                return@withContext true to "Connected (${attempt.getOrThrow()})"
            } else {
                lastErr = attempt.exceptionOrNull()?.message ?: lastErr
                // Stop immediately on invalid API key (400/403 API_KEY_INVALID)
                if (lastErr.contains("API key", ignoreCase = true) || lastErr.contains("API_KEY_INVALID", ignoreCase = true)) {
                    break
                }
            }
        }
        false to lastErr
    }

    suspend fun analyzeDesignBitmap(
        bitmap: Bitmap,
        sourceLabel: String,
        sourceUrl: String,
        apiKey: String,
        modelId: String
    ): DesignDossier = withContext(Dispatchers.IO) {
        val hexPalette = extractHexPalette(bitmap, 6)
        val cleanKey = apiKey.trim()

        if (cleanKey.isNotEmpty()) {
            val modelsToTry = listOf(
                modelId,
                "gemini-4-hydrogen",
                "gemini-3.8-flash",
                "gemini-3.5-flash-lite"
            ).distinct()

            var lastError: String? = null
            for (targetModel in modelsToTry) {
                val attempt = runCatching {
                    callGeminiVision(bitmap, hexPalette, cleanKey, targetModel)
                }
                if (attempt.isSuccess) {
                    val p = attempt.getOrThrow()
                    return@withContext DesignDossier(
                        id = UUID.randomUUID().toString(),
                        title = p.title.ifBlank { "$sourceLabel Design" },
                        sourceLabel = "$sourceLabel · $targetModel",
                        sourceUrl = sourceUrl,
                        uiStyle = p.uiStyle.ifBlank { "Modern UI" },
                        subStyles = p.subStyles.ifEmpty { listOf("AI Vision") },
                        hexPalette = hexPalette,
                        displayFont = p.displayFont.ifBlank { "Space Grotesk" },
                        bodyFont = p.bodyFont.ifBlank { "Plus Jakarta Sans" },
                        typographyNotes = p.typographyNotes.ifBlank { "Analyzed via $targetModel" },
                        layoutAnatomy = p.layoutAnatomy.ifBlank { "Base ${hexPalette.firstOrNull() ?: "#090A0D"}" },
                        componentsDetected = p.componentsDetected.ifEmpty { listOf("Cards", "Navigation") },
                        screenUxNotes = p.screenUxNotes.ifBlank { sourceUrl },
                        builderPrompt = p.builderPrompt.ifBlank {
                            "Style: ${p.uiStyle}\nPalette: ${hexPalette.joinToString(", ")}\nFonts: ${p.displayFont} + ${p.bodyFont}\nLayout: ${p.layoutAnatomy}"
                        }
                    )
                } else {
                    lastError = attempt.exceptionOrNull()?.message ?: "Unknown Vision error"
                    if (lastError.contains("API key", ignoreCase = true) || lastError.contains("API_KEY_INVALID", ignoreCase = true)) {
                        break
                    }
                }
            }
            return@withContext buildLocalDossier(bitmap, hexPalette, sourceLabel, sourceUrl, hasApiKey = true, errorReason = lastError)
        }

        buildLocalDossier(bitmap, hexPalette, sourceLabel, sourceUrl, hasApiKey = false, errorReason = null)
    }

    private fun callGeminiVision(
        bitmap: Bitmap,
        extractedHex: List<String>,
        apiKey: String,
        targetModel: String
    ): VisionSpecPayload {
        val ratio = min(1f, 960f / max(bitmap.width, bitmap.height).toFloat())
        val resized = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * ratio).toInt().coerceAtLeast(1),
                (bitmap.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else bitmap

        val baos = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 82, baos)
        if (resized !== bitmap) resized.recycle()
        val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

        val prompt = """
You are a Senior UI/UX Architect. Analyze the UI design visible in this screenshot.
Pixel-extracted hex colors from image: ${extractedHex.joinToString(", ")}.

Return ONLY a valid JSON object (no markdown fences) with these exact keys:
{
  "title": "Short 2-4 word design name",
  "uiStyle": "Primary UI style (e.g. Bento Dark, Liquid Glass, Neo-Brutalism, Editorial Minimal)",
  "subStyles": ["tag1", "tag2", "tag3"],
  "displayFont": "Closest real Display font + weight",
  "bodyFont": "Closest real Body font + weight",
  "typographyNotes": "1 concise sentence on font hierarchy, sizing & tracking",
  "layoutAnatomy": "Grid structure, corner radii, border/shadow treatment",
  "componentsDetected": ["component1", "component2", "component3", "component4"],
  "screenUxNotes": "1-2 concise sentences on screen structure & interactions",
  "builderPrompt": "Structured copy-ready AI prompt with exact hex palette, typography, spacing, layout, and motion specs to build this UI"
}
""".trimIndent()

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
            })
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$targetModel:generateContent"
        val req = Request.Builder()
            .url(url)
            .header("x-goog-api-key", apiKey)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code} ($targetModel): ${extractGoogleError(body)}")
            }

            val root = json.parseToJsonElement(body).jsonObject
            val parts = root["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
                ?.get("content")?.jsonObject
                ?.get("parts")?.jsonArray
                ?: throw IllegalStateException("Empty candidates from $targetModel")

            // Filter out thinking parts (thought: true) and pick the final non-blank text output
            val outputText = parts
                .mapNotNull { el ->
                    val obj = el.jsonObject
                    val isThought = obj["thought"]?.jsonPrimitive?.booleanOrNull == true
                    if (isThought) null else obj["text"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                }
                .lastOrNull()
                ?: throw IllegalStateException("No text part returned by $targetModel")

            val cleanedJson = extractJsonObject(outputText)
            return json.decodeFromString(VisionSpecPayload.serializer(), cleanedJson)
        }
    }

    private fun extractJsonObject(raw: String): String {
        val stripped = raw.trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = stripped.indexOf('{')
        val end = stripped.lastIndexOf('}')
        return if (start >= 0 && end > start) stripped.substring(start, end + 1) else stripped
    }

    private fun extractGoogleError(body: String): String {
        return runCatching {
            val errObj = json.parseToJsonElement(body).jsonObject["error"]?.jsonObject
            errObj?.get("message")?.jsonPrimitive?.contentOrNull?.take(140)
        }.getOrNull() ?: body.take(120).ifBlank { "Request failed" }
    }

    private fun buildLocalDossier(
        bitmap: Bitmap,
        hexPalette: List<String>,
        sourceLabel: String,
        sourceUrl: String,
        hasApiKey: Boolean,
        errorReason: String?
    ): DesignDossier {
        val bgHex = hexPalette.firstOrNull() ?: "#090A0D"
        val bgColor = Color.parseColor(bgHex)
        val lum = (0.299 * Color.red(bgColor) + 0.587 * Color.green(bgColor) + 0.114 * Color.blue(bgColor)) / 255.0
        val isDark = lum < 0.45
        val style = if (isDark) "Dark Minimal / Card UI" else "Clean Light Flat UI"

        val noteText = when {
            !hasApiKey -> "No Gemini API key saved yet. Tap top-right Tune icon to add your key."
            !errorReason.isNullOrBlank() -> "Vision API error: $errorReason"
            else -> "Local pixel scan completed."
        }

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
            typographyNotes = noteText,
            layoutAnatomy = "Base $bgHex · ${hexPalette.size} quantized colors.",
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
