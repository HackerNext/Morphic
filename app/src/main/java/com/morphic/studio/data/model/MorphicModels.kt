package com.morphic.studio.data.model

import kotlinx.serialization.Serializable

enum class MorphicTab(val label: String) {
    STUDIO("STUDIO"),
    MOCKUP("MOCKUP"),
    PROMPT("PROMPT")
}

enum class SandboxMode {
    INTERACT,
    INSPECT_EDIT
}

enum class EngineMode(val label: String) {
    GEMINI_API("Gemini API"),
    OFFLINE_ENGINE("Offline Engine")
}

enum class GeminiModelOption(val modelId: String, val displayName: String) {
    GEMINI_4_NEON("gemini-4-neon", "gemini-4-neon (Default)"),
    GEMINI_4_HYDROGEN("gemini-4-hydrogen", "gemini-4-hydrogen"),
    GEMINI_2_5_FLASH("gemini-2.5-flash", "gemini-2.5-flash (Fallback)")
}

enum class AnimationCategory(val title: String, val shortTag: String) {
    LAUNCH("App Opening & Launch", "LAUNCH"),
    LOADING("Loading & Progress", "LOADING"),
    NAVIGATION("Screen & Navigation Transitions", "NAV"),
    BUTTONS("Button & Control Micro-Interactions", "CONTROLS"),
    OVERLAYS("Dialog Boxes, Popups & Overlays", "OVERLAYS"),
    LISTS("Settings, Lists & Scroll", "LISTS"),
    TEXT("Text & Number Interactions", "TYPE")
}

data class DesignPreset(
    val id: String,
    val name: String,
    val tagline: String,
    val bgHex: String,
    val surfaceHex: String,
    val surfaceAltHex: String,
    val accentHex: String,
    val secondaryAccentHex: String,
    val textPrimaryHex: String,
    val textSecondaryHex: String,
    val borderSpec: String,
    val shadowSpec: String,
    val radiusPx: Int,
    val buttonRadiusPx: Int,
    val fontStack: String,
    val headingFontStack: String,
    val keyCharacteristics: List<String>,
    val recommendedAnimationIds: List<String>
)

data class AnimationPreset(
    val id: String,
    val name: String,
    val category: AnimationCategory,
    val durationMs: Int,
    val easingSpec: String,
    val summary: String,
    val cssDirective: String
)

data class InspectedElement(
    val morphicId: String,
    val morphicType: String,
    val morphicLabel: String,
    val outerHtml: String,
    val computedSummary: String
)

data class ElementOverride(
    val morphicId: String,
    val elementType: String,
    val elementLabel: String,
    val instruction: String,
    val promptDelta: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class MockupVersion(
    val versionNumber: Int,
    val htmlContent: String,
    val masterPrompt: String,
    val generatedBy: String,
    val overrides: List<ElementOverride> = emptyList()
)

@Serializable
data class FullGenerationResponse(
    val mockupHtml: String,
    val masterPrompt: String
)

@Serializable
data class ElementPatchResponse(
    val patchedElementHtml: String,
    val updatedCss: String = "",
    val updatedJs: String = "",
    val promptDelta: String
)

@Serializable
data class IdeaEnhanceResponse(
    val enhancedPrompt: String
)
