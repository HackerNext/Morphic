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
import kotlin.math.abs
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

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun extractHexPalette(bitmap: Bitmap, count: Int = 6): List<String> {
        val scaled = Bitmap.createScaledBitmap(bitmap, 72, 72, true)
        val buckets = HashMap<Int, Int>()
        val w = scaled.width
        val h = scaled.height

        for (y in 0 until h) {
            for (x in 0 until w) {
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

        // Pick dominant base colors first, then ensure distinct chromatic accents
        for ((rgb, _) in sorted) {
            if (chosen.size >= count) break
            if (chosen.all { colorDistance(it, rgb) > 48.0 }) {
                chosen.add(rgb)
            }
        }
        // Pull high-saturation accent colors if missed by frequency
        if (chosen.size < count) {
            val saturated = sorted
                .filter { saturation(it.key) > 0.35f && it.value >= 3 }
                .sortedByDescending { saturation(it.key) * it.value }
            for ((rgb, _) in saturated) {
                if (chosen.size >= count) break
                if (chosen.all { colorDistance(it, rgb) > 42.0 }) {
                    chosen.add(rgb)
                }
            }
        }

        return chosen.map { rgb ->
            String.format("#%02X%02X%02X", (rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
        }.ifEmpty { listOf("#0A0B0D", "#14171D", "#FF5500", "#EEF1F6") }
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
            val visionResult = runCatching {
                callGeminiVision(bitmap, hexPalette, apiKey, modelId)
            }
            if (visionResult.isSuccess) {
                val p = visionResult.getOrThrow()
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

        // Deterministic on-device pixel & chromatic fallback analyzer
        buildLocalDossier(bitmap, hexPalette, sourceLabel, sourceUrl)
    }

    private fun callGeminiVision(
        bitmap: Bitmap,
        extractedHex: List<String>,
        apiKey: String,
        modelId: String
    ): VisionSpecPayload {
        val maxDim = 960
        val ratio = min(1f, maxDim.toFloat() / max(bitmap.width, bitmap.height).toFloat())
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
You are a Principal UI/UX Design Systems Architect. Deconstruct this UI/UX design screenshot accurately.
Pixel-extracted hex swatches from this image: ${extractedHex.joinToString(", ")}.

Identify:
1. title: Concise name of the design / app category shown (e.g., "Dark Bento Crypto Wallet").
2. uiStyle: Primary UI/UX design style (e.g., "Bento Grid + OLED Dark", "Apple Liquid Glass", "Neo-Brutalism", "Editorial Swiss Minimal", "Material 3 Expressive", "Mechanical Industrial").
3. subStyles: 2-4 specific aesthetic descriptors.
4. displayFont: Closest real Display font pairing (e.g., "Space Grotesk Bold / SF Pro Display").
5. bodyFont: Closest real Body font pairing (e.g., "Inter / Plus Jakarta Sans Medium").
6. typographyNotes: Weight hierarchy, tracking, tabular numerals, uppercase micro-labels.
7. layoutAnatomy: Exact grid structure, estimated corner radius (px/dp), border weight, elevation/shadow style, spacing rhythm.
8. componentsDetected: List of 4-8 exact UI components visible (e.g., "Floating Pill Tab Bar", "Macro Progress Ring", "Bento KPI Tile", "Search Bar").
9. screenUxNotes: Screen-by-screen flow & interaction notes observed in the design.
10. builderPrompt: Clean, copy-ready AI engineering prompt containing exact hex codes, typography, layout anatomy, and motion cues to recreate this exact UI.
""".trimIndent()

        val schema = buildJsonObject {
            put("type", "OBJECT")
            put("properties", buildJsonObject {
                put("title", buildJsonObject { put("type", "STRING") })
                put("uiStyle", buildJsonObject { put("type", "STRING") })
                put("subStyles", buildJsonObject {
                    put("type", "ARRAY")
                    put("items", buildJsonObject { put("type", "STRING") })
                })
                put("displayFont", buildJsonObject { put("type", "STRING") })
                put("bodyFont", buildJsonObject { put("type", "STRING") })
                put("typographyNotes", buildJsonObject { put("type", "STRING") })
                put("layoutAnatomy", buildJsonObject { put("type", "STRING") })
                put("componentsDetected", buildJsonObject {
                    put("type", "ARRAY")
                    put("items", buildJsonObject { put("type", "STRING") })
                })
                put("screenUxNotes", buildJsonObject { put("type", "STRING") })
                put("builderPrompt", buildJsonObject { put("type", "STRING") })
            })
            put("required", buildJsonArray {
                listOf(
                    "title", "uiStyle", "subStyles", "displayFont", "bodyFont",
                    "typographyNotes", "layoutAnatomy", "componentsDetected",
                    "screenUxNotes", "builderPrompt"
                ).forEach { add(JsonPrimitive(it)) }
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
                put("temperature", 0.35)
                put("responseMimeType", "application/json")
                put("responseSchema", schema)
            })
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey"
        val req = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("Vision API ${resp.code}: ${body.take(180)}")
            }
            val root = json.parseToJsonElement(body).jsonObject
            val text = root["candidates"]?.jsonArray?.get(0)?.jsonObject
                ?.get("content")?.jsonObject
                ?.get("parts")?.jsonArray?.get(0)?.jsonObject
                ?.get("text")?.jsonPrimitive?.content
                ?: throw IllegalStateException("Empty Vision response")
            return json.decodeFromString(VisionSpecPayload.serializer(), text)
        }
    }

    private fun buildLocalDossier(
        bitmap: Bitmap,
        hexPalette: List<String>,
        sourceLabel: String,
        sourceUrl: String
    ): DesignDossier {
        val bgHex = hexPalette.firstOrNull() ?: "#0A0B0D"
        val accentHex = hexPalette.firstOrNull { hex ->
            val c = Color.parseColor(hex)
            saturation((Color.red(c) shl 16) or (Color.green(c) shl 8) or Color.blue(c)) > 0.32f
        } ?: hexPalette.getOrElse(2) { "#FF5500" }

        val bgColor = Color.parseColor(bgHex)
        val lum = (0.299 * Color.red(bgColor) + 0.587 * Color.green(bgColor) + 0.114 * Color.blue(bgColor)) / 255.0
        val isDark = lum < 0.45
        val isOled = lum < 0.08
        val aspect = bitmap.width.toFloat() / bitmap.height.coerceAtLeast(1).toFloat()
        val formFactor = if (aspect > 1.15f) "Desktop / Web Viewport" else "Mobile Portrait Flow"

        val inferredStyle = when {
            isOled -> "OLED Dark Minimalism / Bento Telemetry"
            isDark -> "Dark Mode Modern Industrial / Card System"
            lum > 0.88 -> "Minimalist Flat / Editorial Light System"
            else -> "Soft Surface / Tonal Light UI"
        }

        val prompt = buildString {
            appendLine("# DESIGN RECREATION SPEC ($sourceLabel)")
            appendLine("- **Form Factor:** $formFactor")
            appendLine("- **Visual Style:** $inferredStyle")
            appendLine("- **Extracted Exact Palette:** ${hexPalette.joinToString(" | ")}")
            appendLine("- **Primary Background:** `$bgHex` | **Detected Accent:** `$accentHex`")
            appendLine("- **Typography Pairing:** Space Grotesk (Display Bold, -0.5px tracking) + Plus Jakarta Sans (Body 500) + JetBrains Mono (data badges).")
            appendLine("- **Layout Rules:** 8dp modular grid, crisp 1px structural borders, consistent card radii, hardware-accelerated spring transitions (260ms–340ms).")
            appendLine("- *Tip: Add your Gemini API key in Engine Settings to unlock full Vision AI font & component detection on every scanned screenshot.*")
        }

        return DesignDossier(
            id = UUID.randomUUID().toString(),
            title = "$sourceLabel Capture (${if (isDark) "Dark" else "Light"})",
            sourceLabel = sourceLabel,
            sourceUrl = sourceUrl,
            uiStyle = inferredStyle,
            subStyles = listOf(
                if (isDark) "Dark Surface Polarity" else "Light Surface Polarity",
                formFactor,
                "Pixel-Quantized Palette"
            ),
            hexPalette = hexPalette,
            displayFont = if (isDark) "Space Grotesk / SF Pro Display" else "Inter / Instrument Serif",
            bodyFont = "Plus Jakarta Sans / Inter",
            typographyNotes = "Local chromatic scan completed. Add a Gemini API key in Settings for deep Vision AI font classification & exact layout parsing.",
            layoutAnatomy = "$formFactor (${bitmap.width}×${bitmap.height}px) • Base canvas $bgHex • Primary signal accent $accentHex.",
            componentsDetected = listOf("Captured Viewport Canvas", "Primary Surface Hierarchy", "Accent Interactive Controls"),
            screenUxNotes = "Source URL: ${sourceUrl.ifBlank { "Imported Screenshot" }}. Extracted ${hexPalette.size} exact pixel hex tokens.",
            builderPrompt = prompt.trim()
        )
    }

    private fun colorDistance(rgb1: Int, rgb2: Int): Double {
        val dr = ((rgb1 shr 16) and 0xFF) - ((rgb2 shr 16) and 0xFF)
        val dg = ((rgb1 shr 8) and 0xFF) - ((rgb2 shr 8) and 0xFF)
        val db = (rgb1 and 0xFF) - (rgb2 and 0xFF)
        return sqrt((dr * dr + dg * dg + db * db).toDouble())
    }

    private fun saturation(rgb: Int): Float {
        val r = ((rgb shr 16) and 0xFF) / 255f
        val g = ((rgb shr 8) and 0xFF) / 255f
        val b = (rgb and 0xFF) / 255f
        val mx = max(r, max(g, b))
        val mn = min(r, min(g, b))
        return if (mx == 0f) 0f else (mx - mn) / mx
    }
}
