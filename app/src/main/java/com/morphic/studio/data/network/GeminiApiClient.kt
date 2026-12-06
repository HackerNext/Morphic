package com.morphic.studio.data.network

import com.morphic.studio.data.model.AnimationPreset
import com.morphic.studio.data.model.DesignPreset
import com.morphic.studio.data.model.ElementPatchResponse
import com.morphic.studio.data.model.FullGenerationResponse
import com.morphic.studio.data.model.IdeaEnhanceResponse
import com.morphic.studio.data.model.InspectedElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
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
import java.util.concurrent.TimeUnit

class GeminiApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(65, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun generateFullMockup(
        apiKey: String,
        modelId: String,
        userPrompt: String,
        primaryStyle: DesignPreset,
        secondaryStyle: DesignPreset?,
        selectedAnimations: List<AnimationPreset>,
        variantNumber: Int
    ): Result<FullGenerationResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val animList = selectedAnimations.joinToString("\n") {
                "- [${it.category.title}] ${it.name}: ${it.durationMs}ms, ${it.easingSpec}, ${it.cssDirective}"
            }
            val blendNote = secondaryStyle?.let {
                "Secondary Accent Blend: ${it.name} (${it.tagline}; accent ${it.accentHex}, secondary ${it.secondaryAccentHex})."
            } ?: "No secondary blend."

            val instruction = """
You are Morphic, a Principal UI/UX Design Systems Engineer and 120fps Web Motion Architect.
Generate Variant #$variantNumber for this mobile app concept:
"$userPrompt"

Design System:
- Primary Style: ${primaryStyle.name} (${primaryStyle.tagline})
- Tokens: bg=${primaryStyle.bgHex}, surface=${primaryStyle.surfaceHex}, surfaceAlt=${primaryStyle.surfaceAltHex}, accent=${primaryStyle.accentHex}, accent2=${primaryStyle.secondaryAccentHex}, text=${primaryStyle.textPrimaryHex}, border=${primaryStyle.borderSpec}, shadow=${primaryStyle.shadowSpec}, radius=${primaryStyle.radiusPx}px
- $blendNote

Selected Motion & Micro-Interaction Presets:
$animList

STRICT REQUIREMENTS FOR mockupHtml:
1. Complete self-contained mobile portrait HTML5 + CSS3 + vanilla JS document (zero external CDN scripts required).
2. Multi-screen interactive UI with working bottom navigation (3 tabs), interactive buttons, input controls, a modal dialog box, and a floating toast popup.
3. EVERY interactive/visual element MUST include unique attributes: data-morphic-id, data-morphic-type (button|dialog|popup|navbar|card|header|text|input), and data-morphic-label.
4. Implement window.__morphicHandleDemo = function(action) handling 'dialog', 'toast', 'loading', and 'replay'.
5. Zero Lorem Ipsum, zero filler fluff; use realistic domain-specific data and labels.

STRICT REQUIREMENTS FOR masterPrompt:
Return a comprehensive, structured Markdown engineering specification containing exact hex color tokens, typography hierarchy, layout architecture, and exact millisecond/spring curves for every component so it can be pasted directly into an AI app builder.
""".trimIndent()

            val schema = buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("mockupHtml", buildJsonObject { put("type", "STRING") })
                    put("masterPrompt", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray {
                    add(JsonPrimitive("mockupHtml"))
                    add(JsonPrimitive("masterPrompt"))
                })
            }

            val rawText = callGeminiJson(apiKey, modelId, instruction, schema)
            json.decodeFromString(FullGenerationResponse.serializer(), rawText)
        }
    }

    suspend fun patchElement(
        apiKey: String,
        modelId: String,
        element: InspectedElement,
        userInstruction: String,
        activeStyle: DesignPreset
    ): Result<ElementPatchResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val prompt = """
You are performing a surgical live-DOM element edit inside a mobile UI mockup styled in ${activeStyle.name}.
Target element metadata:
- data-morphic-id: ${element.morphicId}
- data-morphic-type: ${element.morphicType}
- data-morphic-label: ${element.morphicLabel}
- Current computed style: ${element.computedSummary}
- Current HTML:
${element.outerHtml}

User's edit instruction:
"$userInstruction"

Return JSON:
- patchedElementHtml: updated outerHTML for ONLY this element (MUST preserve data-morphic-id="${element.morphicId}", data-morphic-type, and data-morphic-label).
- updatedCss: scoped CSS targeting [data-morphic-id="${element.morphicId}"] and any @keyframes needed.
- updatedJs: optional vanilla JS snippet receiving (el, morphicId) to bind interactive behavior or trigger animation immediately.
- promptDelta: concise technical specification (1-2 sentences with exact hex codes, ms duration, and easing curve) describing this element change for the Master Prompt.
""".trimIndent()

            val schema = buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("patchedElementHtml", buildJsonObject { put("type", "STRING") })
                    put("updatedCss", buildJsonObject { put("type", "STRING") })
                    put("updatedJs", buildJsonObject { put("type", "STRING") })
                    put("promptDelta", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray {
                    add(JsonPrimitive("patchedElementHtml"))
                    add(JsonPrimitive("updatedCss"))
                    add(JsonPrimitive("updatedJs"))
                    add(JsonPrimitive("promptDelta"))
                })
            }

            val rawText = callGeminiJson(apiKey, modelId, prompt, schema)
            json.decodeFromString(ElementPatchResponse.serializer(), rawText)
        }
    }

    suspend fun enhanceIdea(
        apiKey: String,
        modelId: String,
        rawIdea: String
    ): Result<IdeaEnhanceResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val prompt = """
Expand this mobile app idea into a crisp, concrete 2-3 sentence UI/UX architecture brief specifying exact screens, primary interactive widgets, overlay dialogs, and real-time data elements. Zero marketing fluff.
Raw idea: "$rawIdea"
""".trimIndent()

            val schema = buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("enhancedPrompt", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray {
                    add(JsonPrimitive("enhancedPrompt"))
                })
            }

            val rawText = callGeminiJson(apiKey, modelId, prompt, schema)
            json.decodeFromString(IdeaEnhanceResponse.serializer(), rawText)
        }
    }

    private fun callGeminiJson(
        apiKey: String,
        modelId: String,
        promptText: String,
        responseSchema: JsonObject
    ): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey"
        val payload = buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("role", "user")
                    put("parts", buildJsonArray {
                        add(buildJsonObject { put("text", promptText) })
                    })
                })
            })
            put("generationConfig", buildJsonObject {
                put("temperature", 0.75)
                put("responseMimeType", "application/json")
                put("responseSchema", responseSchema)
            })
        }

        val req = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(req).execute().use { response ->
            val bodyString = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("Gemini API ${response.code}: ${bodyString.take(220)}")
            }
            val root = json.parseToJsonElement(bodyString).jsonObject
            val candidates = root["candidates"]?.jsonArray
                ?: throw IllegalStateException("No candidates in Gemini response")
            val parts = candidates[0].jsonObject["content"]?.jsonObject?.get("parts")?.jsonArray
                ?: throw IllegalStateException("No content parts in Gemini response")
            return parts[0].jsonObject["text"]?.jsonPrimitive?.content
                ?: throw IllegalStateException("Empty text payload from Gemini")
        }
    }
}
