package com.morphic.studio.data.model

import kotlinx.serialization.Serializable

enum class MainTab(val code: String, val label: String) {
    INDEX("01", "INDEX"),
    EXPLORE("02", "EXPLORE"),
    MOTION("03", "MOTION"),
    VAULT("04", "INSPECT")
}

enum class MotionSubTab(val label: String) {
    GALAXY("GALAXY 3.8K+"),
    MOTION_LAB("MOTION LAB"),
    WEB_PORTALS("ENDLESS WEB")
}

enum class GeminiModelOption(val modelId: String, val label: String) {
    GEMINI_2_5_FLASH("gemini-2.5-flash", "gemini-2.5-flash (Fast Vision)"),
    GEMINI_4_NEON("gemini-4-neon", "gemini-4-neon"),
    GEMINI_4_HYDROGEN("gemini-4-hydrogen", "gemini-4-hydrogen")
}

enum class DesignSource(
    val id: String,
    val title: String,
    val scaleBadge: String,
    val baseHomeUrl: String
) {
    DRIBBBLE("dribbble", "DRIBBBLE", "MILLIONS", "https://dribbble.com/shots/popular/mobile"),
    BEHANCE("behance", "BEHANCE", "CASE STUDIES", "https://www.behance.net/search/projects?field=ui%2Fux"),
    FIGMA("figma", "FIGMA", "UI KITS", "https://www.figma.com/community/design-systems"),
    LAZYWEB("lazyweb", "LAZYWEB", "281K SCREENS", "https://design.lazyweb.com/"),
    SCREENLANE("screenlane", "SCREENLANE", "REAL FLOWS", "https://screenlane.com/"),
    PINTEREST("pinterest", "PINTEREST", "INFINITE", "https://www.pinterest.com/search/pins/?q=mobile%20app%20ui%20ux%20design"),
    AWWWARDS("awwwards", "AWWWARDS", "WEB & PC", "https://www.awwwards.com/websites/ui-design/")
}

enum class MotionWebPortal(
    val id: String,
    val title: String,
    val scaleBadge: String,
    val homeUrl: String
) {
    LOTTIEFILES("lottie", "LOTTIEFILES", "600K+ CLIPS", "https://lottiefiles.com/free-animations"),
    UIVERSE_LIVE("uiverse", "UIVERSE.IO", "LIVE FEED", "https://uiverse.io/elements"),
    CODEPEN("codepen", "CODEPEN", "CSS/JS LABS", "https://codepen.io/search/pens?q=ui+animation"),
    FPS60("60fps", "60FPS.DESIGN", "APP MOTION", "https://60fps.design/"),
    ANIMISTA("animista", "ANIMISTA", "KEYFRAMES", "https://animista.net/play/basic")
}

data class AppCategoryItem(
    val code: String,
    val name: String,
    val searchQuery: String,
    val platformScope: String,
    val signaturePatterns: String
)

data class DesignStyleSpec(
    val id: String,
    val code: String,
    val name: String,
    val classification: String,
    val searchQuery: String,
    val bgHex: String,
    val surfaceHex: String,
    val accentHex: String,
    val accent2Hex: String,
    val textHex: String,
    val typographyDisplay: String,
    val typographyBody: String,
    val typographyMono: String,
    val borderSpec: String,
    val radiusSpec: String,
    val shadowSpec: String,
    val layoutSystem: String,
    val screenFlowNotes: List<String>,
    val referenceApps: List<String>,
    val engineeringSummary: String
)

enum class MotionPlatform(val badge: String) {
    MOBILE("MOBILE"),
    DESKTOP_PC("PC / DESKTOP"),
    CROSS_PLATFORM("ALL PLATFORMS")
}

enum class MotionDomain(val code: String, val label: String) {
    TEXT_INPUTS("01", "Text Boxes & Inputs"),
    DIALOGS_MODALS("02", "Dialogs & Popups"),
    SCREENS_NAV("03", "Screen Transitions"),
    BUTTONS_SWITCHES("04", "Buttons & Switches"),
    DESKTOP_HOVER("05", "PC Hover & Windows"),
    LISTS_SCROLL("06", "Lists, Cards & Scroll"),
    LOADERS_PROGRESS("07", "Loaders & Feedback")
}

data class MotionLabEntry(
    val id: String,
    val code: String,
    val name: String,
    val domain: MotionDomain,
    val platform: MotionPlatform,
    val durationMs: Int,
    val curveSpec: String,
    val triggerType: String,
    val technicalDetails: String,
    val cssCode: String,
    val demoHtml: String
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
    val tags: List<String>,
    val detectedAnimations: List<String>,
    val detectedDurations: List<String>,
    val detectedCurves: List<String>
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
