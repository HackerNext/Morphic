package com.morphic.studio.data.model

import kotlinx.serialization.Serializable

enum class AppTab(val label: String) {
    DESIGNS("Designs"),
    MOTION("Motion"),
    STYLES("Styles")
}

enum class MotionTab(val label: String) {
    INTERACTIVE("Interactive"),
    GALAXY("3.8K+ UI"),
    WEB("600K+ Web")
}

enum class StylesSubTab(val label: String) {
    SYSTEMS("UI Systems"),
    SAVED("Vault")
}

enum class GeminiModelOption(val modelId: String, val label: String) {
    GEMINI_2_5_FLASH("gemini-2.5-flash", "gemini-2.5-flash"),
    GEMINI_4_NEON("gemini-4-neon", "gemini-4-neon"),
    GEMINI_4_HYDROGEN("gemini-4-hydrogen", "gemini-4-hydrogen")
}

enum class DesignSource(
    val title: String,
    val homeUrl: String
) {
    BEHANCE("Behance", "https://www.behance.net/search/projects?field=ui%2Fux"),
    SCREENLANE("Screenlane", "https://screenlane.com/"),
    DRIBBBLE("Dribbble", "https://dribbble.com/shots/popular/mobile"),
    PINTEREST("Pinterest", "https://www.pinterest.com/search/pins/?q=mobile%20app%20ui%20design"),
    AWWWARDS("Awwwards", "https://www.awwwards.com/websites/ui-design/"),
    FIGMA("Figma", "https://www.figma.com/community/design-systems"),
    LAZYWEB("Lazyweb", "https://design.lazyweb.com/")
}

enum class MotionWebPortal(
    val title: String,
    val homeUrl: String
) {
    LOTTIEFILES("LottieFiles", "https://lottiefiles.com/free-animations"),
    UIVERSE("Uiverse", "https://uiverse.io/elements"),
    CODEPEN("CodePen", "https://codepen.io/search/pens?q=ui%20animation"),
    FPS60("60fps", "https://60fps.design/")
}

data class QuickTopic(
    val label: String,
    val query: String
)

data class DesignStyleSpec(
    val id: String,
    val name: String,
    val tag: String,
    val searchQuery: String,
    val bgHex: String,
    val surfaceHex: String,
    val accentHex: String,
    val accent2Hex: String,
    val textHex: String,
    val displayFont: String,
    val bodyFont: String,
    val radiusSpec: String,
    val borderSpec: String,
    val layoutSpec: String,
    val referenceApps: List<String>
)

enum class MotionCategory(val label: String) {
    ALL("All"),
    INPUTS("Text Boxes"),
    DIALOGS("Dialogs"),
    SCREENS("Screens"),
    CONTROLS("Buttons"),
    DESKTOP("PC / Desktop"),
    LISTS("Lists & Loaders")
}

data class NativeMotionSpec(
    val id: String,
    val name: String,
    val category: MotionCategory,
    val platform: String,
    val durationMs: Int,
    val easing: String,
    val trigger: String,
    val cssCode: String
)

@Serializable
data class GalaxyItem(
    val path: String,
    val category: String,
    val author: String,
    val slug: String,
    val displayTitle: String
)

data class GalaxyLoadedSnippet(
    val item: GalaxyItem,
    val rawHtml: String,
    val keyframes: List<String>,
    val durations: List<String>,
    val curves: List<String>
)

@Serializable
data class DesignDossier(
    val id: String,
    val title: String,
    val sourceLabel: String,
    val sourceUrl: String,
    val uiStyle: String,
    val subStyles: List<String>,
    val hexPalette: List<String>,
    val displayFont: String,
    val bodyFont: String,
    val typographyNotes: String,
    val layoutAnatomy: String,
    val componentsDetected: List<String>,
    val screenUxNotes: String,
    val builderPrompt: String,
    val analyzedAtMs: Long = System.currentTimeMillis()
)

@Serializable
data class SavedBookmark(
    val id: String,
    val title: String,
    val url: String,
    val sourceName: String,
    val savedAtMs: Long = System.currentTimeMillis()
)
