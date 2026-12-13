package com.morphic.studio.data.catalog

import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.data.model.DesignStyleSpec
import com.morphic.studio.data.model.MotionWebPortal
import com.morphic.studio.data.model.QuickTopic
import java.net.URLEncoder

object DesignCatalog {

    private fun encodePath(q: String): String =
        URLEncoder.encode(q.trim(), "UTF-8").replace("+", "%20")

    fun buildDesignUrl(source: DesignSource, rawQuery: String): String {
        val q = rawQuery.trim()
        if (q.isEmpty()) return source.homeUrl
        val enc = encodePath(q)
        val slug = q.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        return when (source) {
            DesignSource.BEHANCE -> "https://www.behance.net/search/projects/$enc?field=ui%2Fux"
            DesignSource.DRIBBBLE -> "https://dribbble.com/search/$slug"
            DesignSource.SCREENLANE -> "https://screenlane.com/?q=$enc"
            DesignSource.UI_GARAGE -> "https://uigarage.net/?s=$enc"
            DesignSource.GODLY -> "https://godly.website/?search=$enc"
            DesignSource.AWWWARDS -> "https://www.awwwards.com/websites/?text=$enc"
            DesignSource.COLLECT_UI -> "https://collectui.com/designs"
        }
    }

    fun buildMotionWebUrl(portal: MotionWebPortal, rawQuery: String): String {
        val q = rawQuery.trim()
        if (q.isEmpty()) return portal.homeUrl
        val enc = encodePath(q)
        val slug = q.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        return when (portal) {
            MotionWebPortal.LOTTIEFILES -> "https://lottiefiles.com/free-animations/$slug"
            MotionWebPortal.UIVERSE -> "https://uiverse.io/elements?search=$enc"
            MotionWebPortal.CODEPEN -> "https://codepen.io/search/pens?q=$enc%20animation"
            MotionWebPortal.FPS60 -> "https://60fps.design/"
        }
    }

    val quickTopics: List<QuickTopic> = listOf(
        QuickTopic("Trending", "", "All"),
        QuickTopic("Food Tracker", "food tracking calorie app ui", "Health"),
        QuickTopic("Habit App", "habit tracker mobile app ui", "Daily"),
        QuickTopic("Fintech", "fintech banking wallet app ui", "Money"),
        QuickTopic("Fitness", "fitness workout wearable app ui", "Sport"),
        QuickTopic("AI Chat", "ai assistant mobile app ui", "AI"),
        QuickTopic("E-Commerce", "ecommerce shopping mobile app ui", "Shop"),
        QuickTopic("Music", "music player app ui", "Audio"),
        QuickTopic("Dashboard", "saas analytics dashboard ui", "Web"),
        QuickTopic("Desktop OS", "macos desktop app ui", "PC"),
        QuickTopic("Travel", "travel booking app ui", "Maps"),
        QuickTopic("Notes", "minimal notes productivity app ui", "Tools")
    )

    val styleSpecs: List<DesignStyleSpec> = listOf(
        DesignStyleSpec(
            id = "titanium_minimal",
            name = "Machined Minimal",
            tag = "INDUSTRIAL",
            searchQuery = "minimal dark industrial mobile app ui",
            bgHex = "#090A0D", surfaceHex = "#13161D", accentHex = "#F4F6FA", accent2Hex = "#7AA2F7", textHex = "#EFF1F5",
            displayFont = "Space Grotesk Bold", bodyFont = "Plus Jakarta Sans",
            radiusSpec = "10px", borderSpec = "1px #212530", layoutSpec = "8dp modular grid",
            referenceApps = listOf("Linear", "Raycast", "Nothing OS")
        ),
        DesignStyleSpec(
            id = "liquid_glass",
            name = "Liquid Glass",
            tag = "APPLE HIG",
            searchQuery = "ios liquid glass frosted app ui",
            bgHex = "#0A0F1D", surfaceHex = "#1A233A", accentHex = "#38BDF8", accent2Hex = "#818CF8", textHex = "#F8FAFC",
            displayFont = "SF Pro Display", bodyFont = "SF Pro Text",
            radiusSpec = "26px squircle", borderSpec = "1px specular rim", layoutSpec = "Floating pill dock",
            referenceApps = listOf("iOS 26", "Apple Music", "Arc")
        ),
        DesignStyleSpec(
            id = "bento_grid",
            name = "Bento Grid",
            tag = "MODULAR",
            searchQuery = "bento grid dashboard mobile app ui",
            bgHex = "#090B10", surfaceHex = "#151923", accentHex = "#6366F1", accent2Hex = "#34D399", textHex = "#F8FAFC",
            displayFont = "Geist / Space Grotesk", bodyFont = "Inter Medium",
            radiusSpec = "20px", borderSpec = "1px #242C3D", layoutSpec = "Asymmetric 2–4 col tiles",
            referenceApps = listOf("Vercel", "Bento.me", "WHOOP")
        ),
        DesignStyleSpec(
            id = "material_expressive",
            name = "Material 3",
            tag = "ANDROID",
            searchQuery = "material 3 expressive android app ui",
            bgHex = "#11131A", surfaceHex = "#1D2230", accentHex = "#A78BFA", accent2Hex = "#34D399", textHex = "#F3F5FB",
            displayFont = "Google Sans", bodyFont = "Roboto Flex",
            radiusSpec = "24dp / pill", borderSpec = "Tonal elevation", layoutSpec = "4dp grid + FAB",
            referenceApps = listOf("Pixel Apps", "Calendar", "YT Music")
        ),
        DesignStyleSpec(
            id = "minimal_flat",
            name = "Swiss Flat",
            tag = "CLEAN 2D",
            searchQuery = "minimalist clean flat mobile app ui",
            bgHex = "#FAFAFA", surfaceHex = "#FFFFFF", accentHex = "#111827", accent2Hex = "#2563EB", textHex = "#0F172A",
            displayFont = "Inter SemiBold", bodyFont = "Inter Regular",
            radiusSpec = "12px", borderSpec = "1px #E5E7EB", layoutSpec = "High negative space",
            referenceApps = listOf("Uber", "Stripe", "Notion")
        ),
        DesignStyleSpec(
            id = "editorial_serif",
            name = "Editorial Serif",
            tag = "MAGAZINE",
            searchQuery = "editorial serif typography app ui",
            bgHex = "#F6F3EC", surfaceHex = "#FFFFFF", accentHex = "#18181B", accent2Hex = "#B91C1C", textHex = "#111111",
            displayFont = "Instrument Serif", bodyFont = "Inter Medium",
            radiusSpec = "4px", borderSpec = "1px hairline ink", layoutSpec = "Asymmetric print rules",
            referenceApps = listOf("Claude", "Substack", "NYT")
        ),
        DesignStyleSpec(
            id = "oled_black",
            name = "OLED Pure Dark",
            tag = "TRUE BLACK",
            searchQuery = "oled pure black dark mode app ui",
            bgHex = "#000000", surfaceHex = "#0D0F14", accentHex = "#2DD4BF", accent2Hex = "#818CF8", textHex = "#FFFFFF",
            displayFont = "Space Grotesk", bodyFont = "Inter",
            radiusSpec = "16px", borderSpec = "1px #1D212B", layoutSpec = "High-contrast telemetry",
            referenceApps = listOf("Robinhood", "WHOOP", "X Dark")
        ),
        DesignStyleSpec(
            id = "neo_brutal",
            name = "Neo-Brutalism",
            tag = "RAW GRAPHIC",
            searchQuery = "neo brutalism mobile app ui design",
            bgHex = "#FFFBEB", surfaceHex = "#FFFFFF", accentHex = "#F43F5E", accent2Hex = "#FDE047", textHex = "#09090B",
            displayFont = "Space Grotesk 800", bodyFont = "DM Sans Bold",
            radiusSpec = "6px", borderSpec = "2.5px #09090B", layoutSpec = "Hard 5px offset shadows",
            referenceApps = listOf("Gumroad", "Figma Config")
        ),
        DesignStyleSpec(
            id = "glassmorphism",
            name = "Glassmorphism",
            tag = "FROSTED",
            searchQuery = "glassmorphism frosted blur app ui",
            bgHex = "#0D0A24", surfaceHex = "#1F1B4B", accentHex = "#C084FC", accent2Hex = "#38BDF8", textHex = "#FFFFFF",
            displayFont = "Outfit / Space Grotesk", bodyFont = "Plus Jakarta Sans",
            radiusSpec = "22px", borderSpec = "1px white 22%", layoutSpec = "Blur 20px over orbs",
            referenceApps = listOf("visionOS", "Fluent UI")
        ),
        DesignStyleSpec(
            id = "clay_3d",
            name = "Clay 3D Soft",
            tag = "TACTILE",
            searchQuery = "claymorphism 3d pastel mobile app ui",
            bgHex = "#EEF2FF", surfaceHex = "#FFFFFF", accentHex = "#6366F1", accent2Hex = "#EC4899", textHex = "#1E1B4B",
            displayFont = "Plus Jakarta Bold", bodyFont = "Plus Jakarta Med",
            radiusSpec = "30px", borderSpec = "Dual inner bevel", layoutSpec = "Sculpted soft depth",
            referenceApps = listOf("Duolingo", "Finch", "Headspace")
        ),
        DesignStyleSpec(
            id = "neumorphism",
            name = "Neumorphism",
            tag = "SOFT UI",
            searchQuery = "neumorphism soft ui mobile app",
            bgHex = "#E4E9F2", surfaceHex = "#E4E9F2", accentHex = "#4F46E5", accent2Hex = "#0EA5E9", textHex = "#1E293B",
            displayFont = "Plus Jakarta Sans", bodyFont = "Plus Jakarta Sans",
            radiusSpec = "22px", borderSpec = "Opposing light/shade", layoutSpec = "Extruded & inset wells",
            referenceApps = listOf("Smart Home", "Audio Controls")
        ),
        DesignStyleSpec(
            id = "aurora_mesh",
            name = "Aurora Mesh",
            tag = "AMBIENT",
            searchQuery = "aurora mesh gradient dark app ui",
            bgHex = "#070913", surfaceHex = "#13182B", accentHex = "#A855F7", accent2Hex = "#2DD4BF", textHex = "#F8FAFC",
            displayFont = "Satoshi / Space Grotesk", bodyFont = "Plus Jakarta Sans",
            radiusSpec = "22px", borderSpec = "1px white 12%", layoutSpec = "Radial glow behind dark glass",
            referenceApps = listOf("Stripe", "Calm", "AI Voice")
        ),
        DesignStyleSpec(
            id = "cli_text",
            name = "Command UI",
            tag = "TEXT-FIRST",
            searchQuery = "command palette cli developer app ui",
            bgHex = "#0D1117", surfaceHex = "#161B22", accentHex = "#58A6FF", accent2Hex = "#3FB950", textHex = "#E6EDF3",
            displayFont = "JetBrains Mono", bodyFont = "Inter / Mono",
            radiusSpec = "6px", borderSpec = "1px #30363D", layoutSpec = "⌘K palette + dense rows",
            referenceApps = listOf("Warp", "GitHub", "Linear")
        ),
        DesignStyleSpec(
            id = "spatial_hud",
            name = "Spatial HUD",
            tag = "FULL-BLEED",
            searchQuery = "camera map hud full bleed app ui",
            bgHex = "#05070B", surfaceHex = "#111722", accentHex = "#22D3EE", accent2Hex = "#A78BFA", textHex = "#F8FAFC",
            displayFont = "Space Grotesk", bodyFont = "Plus Jakarta Sans",
            radiusSpec = "24px pods", borderSpec = "1px cyan 24%", layoutSpec = "100% live viewport + pods",
            referenceApps = listOf("Halide", "Blackmagic", "DJI")
        ),
        DesignStyleSpec(
            id = "eink_mono",
            name = "E-Ink Paper",
            tag = "MONOCHROME",
            searchQuery = "monochrome black white minimalist app ui",
            bgHex = "#F4F4F0", surfaceHex = "#FFFFFF", accentHex = "#111111", accent2Hex = "#525252", textHex = "#0A0A0A",
            displayFont = "Instrument Serif", bodyFont = "Inter Medium",
            radiusSpec = "4px", borderSpec = "1px #111111", layoutSpec = "Strict B&W polarity",
            referenceApps = listOf("Light Phone", "reMarkable")
        ),
        DesignStyleSpec(
            id = "retro_pixel",
            name = "Retro Y2K",
            tag = "PIXEL / CRT",
            searchQuery = "retro y2k pixel os web app ui",
            bgHex = "#0B1026", surfaceHex = "#1A2248", accentHex = "#00FF9D", accent2Hex = "#F472B6", textHex = "#E8F1FF",
            displayFont = "JetBrains Mono", bodyFont = "Space Mono",
            radiusSpec = "2px", borderSpec = "2px bevel chrome", layoutSpec = "Window bars + scanlines",
            referenceApps = listOf("Poolsuite", "Playdate")
        )
    )
}
