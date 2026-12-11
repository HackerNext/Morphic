package com.morphic.studio.data.catalog

import com.morphic.studio.data.model.AppCategoryItem
import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.data.model.DesignStyleSpec
import com.morphic.studio.data.model.MotionWebPortal
import java.net.URLEncoder

object DesignEncyclopedia {

    fun buildDesignSearchUrl(source: DesignSource, rawQuery: String): String {
        val q = rawQuery.trim()
        if (q.isEmpty()) return source.baseHomeUrl
        val enc = URLEncoder.encode(q, "UTF-8")
        val dash = q.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        return when (source) {
            DesignSource.DRIBBBLE -> "https://dribbble.com/search/$dash"
            DesignSource.BEHANCE -> "https://www.behance.net/search/projects/$enc?tracking_source=typeahead_search_direct"
            DesignSource.FIGMA -> "https://www.figma.com/community/search?resource_type=mixed&sort_by=relevancy&query=$enc"
            DesignSource.LAZYWEB -> "https://design.lazyweb.com/?q=$enc"
            DesignSource.SCREENLANE -> "https://screenlane.com/?q=$enc"
            DesignSource.PINTEREST -> "https://www.pinterest.com/search/pins/?q=$enc+ui+ux+app+design"
            DesignSource.AWWWARDS -> "https://www.awwwards.com/websites/?text=$enc"
        }
    }

    fun buildMotionPortalUrl(portal: MotionWebPortal, rawQuery: String): String {
        val q = rawQuery.trim()
        if (q.isEmpty()) return portal.homeUrl
        val enc = URLEncoder.encode(q, "UTF-8")
        val dash = q.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        return when (portal) {
            MotionWebPortal.LOTTIEFILES -> "https://lottiefiles.com/free-animations/$dash"
            MotionWebPortal.UIVERSE_LIVE -> "https://uiverse.io/elements?search=$enc"
            MotionWebPortal.CODEPEN -> "https://codepen.io/search/pens?q=$enc+ui+animation"
            MotionWebPortal.FPS60 -> "https://60fps.design/"
            MotionWebPortal.ANIMISTA -> "https://animista.net/play/basic"
        }
    }

    val appCategories: List<AppCategoryItem> = listOf(
        AppCategoryItem("01", "Food & Calorie Tracker", "food tracking calorie counter mobile app ui", "iOS / Android", "Macro rings, quick meal log sheet, barcode scan HUD"),
        AppCategoryItem("02", "Habit & Streak Tracker", "habit tracker streak calendar mobile app ui", "iOS / Android", "Heatmaps, tactile check-off cards, weekly momentum bars"),
        AppCategoryItem("03", "Crypto & DeFi Wallet", "crypto wallet portfolio swap mobile app ui", "Mobile / Web", "Live balance odometer, quick swap sheet, token sparklines"),
        AppCategoryItem("04", "Fitness & Recovery", "fitness workout recovery wearable app ui", "iOS / Watch", "Readiness rings, strain gauges, live biometric charts"),
        AppCategoryItem("05", "AI Assistant & Chat", "ai assistant chat interface mobile app ui", "Mobile / PC", "Streaming markdown, slash prompts, voice orb overlays"),
        AppCategoryItem("06", "Personal Finance", "expense tracker budget banking mobile app ui", "iOS / Android", "Running balance card, category pills, receipt parser"),
        AppCategoryItem("07", "E-Commerce & Drops", "ecommerce sneaker shopping mobile app ui", "Mobile / Web", "Hero product cards, sticky buy bar, express checkout sheet"),
        AppCategoryItem("08", "Music & Spatial Audio", "music player audio streaming mobile app ui", "Mobile / PC", "Blurred artwork backdrop, waveform scrubbers, queue drawers"),
        AppCategoryItem("09", "Notes & Knowledge", "notes markdown productivity app ui", "Mobile / PC", "Editorial typography, collapsible trees, command palette"),
        AppCategoryItem("10", "Travel & Boarding", "travel flight hotel booking mobile app ui", "iOS / Android", "Boarding pass cards, map sheets, itinerary timelines"),
        AppCategoryItem("11", "SaaS & BI Dashboard", "saas analytics dashboard dark web ui", "PC / Web", "Bento KPI tiles, dense data tables, sidebar rails"),
        AppCategoryItem("12", "Smart Home & IoT", "smart home thermostat control mobile app ui", "Mobile / Tablet", "Rotary hardware dials, room cards, ambient power sliders"),
        AppCategoryItem("13", "Social & Messaging", "social messenger chat feed mobile app ui", "iOS / Android", "Presence rings, swipe-to-reply bubbles, media trays"),
        AppCategoryItem("14", "Calendar & Tasks", "calendar task planner schedule app ui", "Mobile / PC", "Time-block grids, drag-reorder rows, quick-add FAB"),
        AppCategoryItem("15", "Sleep & Meditation", "sleep meditation wellness app ui", "iOS / Android", "Ambient aurora mesh, breathing timers, audio sleep charts"),
        AppCategoryItem("16", "EdTech & Courses", "learning language study course mobile app ui", "Mobile / Web", "Progress tracks, flashcard flip mechanics, quiz feedback"),
        AppCategoryItem("17", "Delivery & Mobility", "food delivery ride hailing map mobile app ui", "iOS / Android", "Live map HUD, draggable bottom ETA sheet, driver pill"),
        AppCategoryItem("18", "Desktop OS & Tools", "desktop macos windows developer tool ui", "PC / Laptop", "Translucent sidebars, multi-pane inspectors, shortcut bars")
    )

    val designStyles: List<DesignStyleSpec> = listOf(
        DesignStyleSpec(
            id = "mechanical_industrial",
            code = "01",
            name = "Mechanical / Industrial",
            classification = "HARDWARE-INSPIRED MINIMALISM",
            searchQuery = "teenage engineering industrial minimal ui",
            bgHex = "#0A0B0D",
            surfaceHex = "#14171D",
            accentHex = "#FF5500",
            accent2Hex = "#00E5A0",
            textHex = "#EEF1F6",
            typographyDisplay = "Space Grotesk / DIN Pro (Bold, -0.5px)",
            typographyBody = "Inter / Plus Jakarta Sans (500–600)",
            typographyMono = "JetBrains Mono / IBM Plex Mono",
            borderSpec = "1px solid #252A34 hairline grids",
            radiusSpec = "6px–10px precision chamfered corners",
            shadowSpec = "Minimal recessed wells, crisp LED glow",
            layoutSystem = "Strict 8px modular chassis grid with coordinate labels (01, 02)",
            screenFlowNotes = listOf(
                "01 Launch / Dashboard: High-signal status bar with live LED indicators & telemetry tiles",
                "02 Control Deck: Tactile recessed search/input wells and segmented toggle rails",
                "03 Detail / Inspector: Monospace specification table with copyable parameter tokens"
            ),
            referenceApps = listOf("Teenage Engineering", "Nothing OS", "Linear", "Cron / Notion Calendar"),
            engineeringSummary = "Matte carbon surfaces separated by 1px precision hairlines, single signal-orange accent for active hardware detents, tabular monospace telemetry, and zero decorative bloat."
        ),
        DesignStyleSpec(
            id = "apple_liquid_glass",
            code = "02",
            name = "Apple HIG / Liquid Glass",
            classification = "SPATIAL TRANSLUCENCY",
            searchQuery = "ios liquid glass frosted mobile app ui",
            bgHex = "#0A0E18",
            surfaceHex = "#1B2335",
            accentHex = "#38BDF8",
            accent2Hex = "#818CF8",
            textHex = "#F8FAFC",
            typographyDisplay = "SF Pro Display / Inter (Bold, tight tracking)",
            typographyBody = "SF Pro Text / Plus Jakarta Sans (Medium)",
            typographyMono = "SF Mono (tabular numerals)",
            borderSpec = "1px specular rim rgba(255,255,255,0.22)",
            radiusSpec = "24px–32px continuous squircles",
            shadowSpec = "Soft ambient depth + inner top rim highlight",
            layoutSystem = "Floating glass pill tab bars, scale-back modal sheets, generous breathing room",
            screenFlowNotes = listOf(
                "01 Home Canvas: Layered frosted cards floating over subtle vibrant light wells",
                "02 Navigation: Detached translucent bottom pill + collapsing large-title headers",
                "03 Overlays: Scale-back parent screen (0.93x) beneath spring-weighted modal sheets"
            ),
            referenceApps = listOf("iOS 26 / macOS", "Apple Music", "Apple Weather", "Arc Search"),
            engineeringSummary = "Multi-layer 20–28px backdrop blur paired with top-edge specular white hairlines, continuous squircle curves, and damped spring physics."
        ),
        DesignStyleSpec(
            id = "bento_grid",
            code = "03",
            name = "Bento Grid UI",
            classification = "MODULAR ASYMMETRIC TILES",
            searchQuery = "bento grid mobile dashboard ui design",
            bgHex = "#090B10",
            surfaceHex = "#151923",
            accentHex = "#6366F1",
            accent2Hex = "#10B981",
            textHex = "#F8FAFC",
            typographyDisplay = "Space Grotesk / Geist (Bold)",
            typographyBody = "Inter / Plus Jakarta Sans (500)",
            typographyMono = "Geist Mono / JetBrains Mono",
            borderSpec = "1px solid #242C3D uniform tile frame",
            radiusSpec = "20px matched concentric corners",
            shadowSpec = "Subtle dark elevation 0 8px 24px rgba(0,0,0,0.3)",
            layoutSystem = "2-to-4 column asymmetric CSS Grid with 10–12px gutters and spanning hero cells",
            screenFlowNotes = listOf(
                "01 Overview: Asymmetric 2x1 hero KPI card beside stacked 1x1 live micro-widgets",
                "02 Drilldown: Shared-element card expansion into detailed chart + history panel",
                "03 Settings: Modular toggle tiles grouped by function rather than long lists"
            ),
            referenceApps = listOf("Apple Keynotes", "Bento.me", "Vercel Dashboard", "WHOOP / Bevel"),
            engineeringSummary = "Information-dense yet scannable modular compartments where every tile carries one clear metric, sparkline, or quick action."
        ),
        DesignStyleSpec(
            id = "m3_expressive",
            code = "04",
            name = "Material 3 Expressive",
            classification = "ADAPTIVE TONAL SYSTEM",
            searchQuery = "material 3 expressive android app ui",
            bgHex = "#11131A",
            surfaceHex = "#1D212E",
            accentHex = "#A78BFA",
            accent2Hex = "#34D399",
            textHex = "#F3F5FB",
            typographyDisplay = "Google Sans / Plus Jakarta Sans (Bold)",
            typographyBody = "Roboto Flex / Plus Jakarta Sans (Medium)",
            typographyMono = "Roboto Mono",
            borderSpec = "Tonal surface contrast (minimal strokes)",
            radiusSpec = "24dp–28dp containers, 999dp full pill CTAs",
            shadowSpec = "Tonal elevation levels 1–5 + soft ambient shadow",
            layoutSystem = "4dp baseline grid, bottom navigation bar with active pill indicator, prominent FAB",
            screenFlowNotes = listOf(
                "01 Primary View: Dynamic tonal containers separating hero stats from action lists",
                "02 Controls: Morphing split buttons, expressive segmented pills, and elevated FABs",
                "03 Sheets: Drag-handle modal bottom sheets with smooth predictive back gestures"
            ),
            referenceApps = listOf("Google Pixel Apps", "Google Calendar", "YouTube Music", "Android 16"),
            engineeringSummary = "Adaptive color roles derived from seed hues, large tactile hit targets, organic shape morphing, and container-transform transitions."
        ),
        DesignStyleSpec(
            id = "neo_brutalism",
            code = "05",
            name = "Neo-Brutalism",
            classification = "HIGH-CONTRAST RAW GRAPHIC",
            searchQuery = "neo brutalism mobile app web ui design",
            bgHex = "#FFFBEB",
            surfaceHex = "#FFFFFF",
            accentHex = "#FF4D8D",
            accent2Hex = "#FDE047",
            textHex = "#09090B",
            typographyDisplay = "Space Grotesk / Syne (800 ExtraBold)",
            typographyBody = "DM Sans / Archivo (600–700)",
            typographyMono = "Space Mono (700)",
            borderSpec = "2.5px solid #09090B on every container",
            radiusSpec = "4px–8px crisp boxy geometry",
            shadowSpec = "Hard unblurred 5px 5px 0px #09090B offset",
            layoutSystem = "Bold color-blocked cards that physically depress (translate 3px) on tap",
            screenFlowNotes = listOf(
                "01 Hero: Loud acidic yellow or coral block with oversized uppercase display numbers",
                "02 Feed: Stacked stark-white bordered cards with punchy category stickers",
                "03 Interactions: Zero blur, snappy mechanical shadow-collapse press animations"
            ),
            referenceApps = listOf("Gumroad", "Figma Config", "Poolsuite", "Kinetic Concepts"),
            engineeringSummary = "Unapologetic 2.5px black outlines, hard offset drop shadows, hyper-saturated primary/pastel fills, and bold grotesque typography."
        ),
        DesignStyleSpec(
            id = "minimal_flat",
            code = "06",
            name = "Minimalism & Flat Swiss",
            classification = "PURE 2D NEGATIVE SPACE",
            searchQuery = "minimalist clean flat mobile app ui",
            bgHex = "#FAFAFA",
            surfaceHex = "#FFFFFF",
            accentHex = "#111827",
            accent2Hex = "#2563EB",
            textHex = "#0F172A",
            typographyDisplay = "Inter / Helvetica Neue (SemiBold, -0.4px)",
            typographyBody = "Inter (Regular / Medium)",
            typographyMono = "JetBrains Mono",
            borderSpec = "1px solid #E5E7EB hairline dividers",
            radiusSpec = "10px–14px understated corners",
            shadowSpec = "None (pure elevation via whitespace & borders)",
            layoutSystem = "Generous 20–24px padding, strict left-aligned typographic rhythm",
            screenFlowNotes = listOf(
                "01 Feed: High-whitespace canvas where content & typography carry 100% of hierarchy",
                "02 Actions: Single stark black primary button; ghost text buttons for secondary flows",
                "03 Settings: Clean divider-separated rows with zero visual clutter"
            ),
            referenceApps = listOf("Uber", "Airbnb", "Stripe", "Notion"),
            engineeringSummary = "Zero decorative shadows or gradients; relentless clarity driven by spacing ratios, crisp 1px dividers, and high-contrast typography."
        ),
        DesignStyleSpec(
            id = "oled_dark",
            code = "07",
            name = "True OLED Minimalism",
            classification = "INFINITE CONTRAST DARK",
            searchQuery = "oled pure black dark mode mobile app ui",
            bgHex = "#000000",
            surfaceHex = "#0C0E12",
            accentHex = "#00F5D4",
            accent2Hex = "#7C6BFF",
            textHex = "#FFFFFF",
            typographyDisplay = "Space Grotesk / SF Pro (Bold)",
            typographyBody = "Inter / Plus Jakarta Sans (Medium)",
            typographyMono = "JetBrains Mono (tabular-nums)",
            borderSpec = "1px solid #1C2029 whisper outlines",
            radiusSpec = "16px clean geometric curves",
            shadowSpec = "Micro luminous glow on active telemetry only",
            layoutSystem = "Pure #000000 canvas with subtle charcoal card islands and luminous data highlights",
            screenFlowNotes = listOf(
                "01 Telemetry: Pitch-black backdrop framing high-contrast numeric charts & sparklines",
                "02 Navigation: Low-glare bottom dock with crisp single-color active icon glow",
                "03 Focus Mode: Zero bright white surfaces to eliminate night-time eye strain"
            ),
            referenceApps = listOf("WHOOP", "Robinhood Dark", "Raycast", "X / Twitter Lights Out"),
            engineeringSummary = "Pure #000000 OLED background engineered for maximum contrast, razor-thin graphite borders, and luminous neon-mint signal accents."
        ),
        DesignStyleSpec(
            id = "editorial_swiss",
            code = "08",
            name = "Editorial & Print Swiss",
            classification = "TYPOGRAPHY-LED MAGAZINE",
            searchQuery = "editorial typography serif mobile app web ui",
            bgHex = "#F6F3EC",
            surfaceHex = "#FFFFFF",
            accentHex = "#D9381E",
            accent2Hex = "#18181B",
            textHex = "#111111",
            typographyDisplay = "Playfair Display / Instrument Serif / Newsreader",
            typographyBody = "Inter / Plus Jakarta Sans (clean sans contrast)",
            typographyMono = "IBM Plex Mono (issue numbers & dates)",
            borderSpec = "1px solid #1C1917 editorial rule lines",
            radiusSpec = "0px–4px razor architectural corners",
            shadowSpec = "None (pure print discipline)",
            layoutSystem = "Asymmetric column grids, large serif headlines, numbered chapter dividers",
            screenFlowNotes = listOf(
                "01 Cover / Home: Magazine-style hero headline paired with warm paper background (#F6F3EC)",
                "02 Reader / Detail: Generous 1.65 line-height, pull quotes, hairline horizontal rules",
                "03 Index: Chronological numbered rows (01, 02, 03) with stark vermilion accents"
            ),
            referenceApps = listOf("Claude AI", "Substack", "NYT", "Monocle"),
            engineeringSummary = "Warm paper canvas, authoritative high-contrast serifs paired with crisp grotesque metadata, hairline ink rules, and timeless calm readability."
        ),
        DesignStyleSpec(
            id = "glassmorphism",
            code = "09",
            name = "Glassmorphism",
            classification = "MULTI-LAYERED FROSTED DEPTH",
            searchQuery = "glassmorphism frosted blur mobile app ui",
            bgHex = "#0D0A24",
            surfaceHex = "#1E1B4B",
            accentHex = "#C084FC",
            accent2Hex = "#38BDF8",
            textHex = "#FFFFFF",
            typographyDisplay = "Space Grotesk / Outfit (Bold)",
            typographyBody = "Plus Jakarta Sans (Medium)",
            typographyMono = "JetBrains Mono",
            borderSpec = "1px solid rgba(255,255,255,0.24)",
            radiusSpec = "22px smooth frosted panes",
            shadowSpec = "0 12px 32px rgba(10,8,34,0.45)",
            layoutSystem = "Translucent blurred cards suspended over radiant multi-color mesh orbs",
            screenFlowNotes = listOf(
                "01 Hero: Translucent balance/media card refracting soft violet & cyan background light",
                "02 Modals: High-blur floating glass sheets with crisp white rim illumination",
                "03 Controls: Semi-transparent pill chips that brighten on press"
            ),
            referenceApps = listOf("visionOS", "Windows 11 Fluent", "Spline UI", "Crypto Fintech Concepts"),
            engineeringSummary = "18–24px backdrop blur over vibrant ambient radial gradients, specular border lighting, and ultra-legible white text."
        ),
        DesignStyleSpec(
            id = "claymorphism",
            code = "10",
            name = "Claymorphism & 3D Soft",
            classification = "PUFFY TACTILE SCULPTURAL",
            searchQuery = "claymorphism 3d soft pastel mobile app ui",
            bgHex = "#EEF2FF",
            surfaceHex = "#FFFFFF",
            accentHex = "#6366F1",
            accent2Hex = "#F472B6",
            textHex = "#1E1B4B",
            typographyDisplay = "Fredoka / Plus Jakarta Sans (Bold)",
            typographyBody = "Plus Jakarta Sans (SemiBold)",
            typographyMono = "JetBrains Mono",
            borderSpec = "1px soft white top bevel",
            radiusSpec = "28px–34px inflated rounded shells",
            shadowSpec = "Outer soft drop + dual inner highlight & shade",
            layoutSystem = "Playful buoyant cards with 3D plush icons and springy silicone press physics",
            screenFlowNotes = listOf(
                "01 Onboarding / Home: Friendly puffy pastel cards with sculpted 3D badge illustrations",
                "02 Interactions: Elastic squish-and-bounce press feedback on every pill button",
                "03 Progress: Inflated rounded progress bars and gamified milestone trophies"
            ),
            referenceApps = listOf("Duolingo 3D", "Headspace", "Finch", "Habit & Wellness Concepts"),
            engineeringSummary = "Dual inner/outer soft shadows creating inflated clay volume, buoyant pastel palettes, and cheerful rounded geometry."
        ),
        DesignStyleSpec(
            id = "neumorphism",
            code = "11",
            name = "Neumorphism (Soft UI)",
            classification = "EXTRUDED MONOCHROME",
            searchQuery = "neumorphism soft ui mobile app design",
            bgHex = "#E4E9F2",
            surfaceHex = "#E4E9F2",
            accentHex = "#4F46E5",
            accent2Hex = "#0EA5E9",
            textHex = "#1E293B",
            typographyDisplay = "Plus Jakarta Sans (Bold)",
            typographyBody = "Plus Jakarta Sans (Medium)",
            typographyMono = "JetBrains Mono",
            borderSpec = "None (pure dual opposing light/dark shadows)",
            radiusSpec = "20px–24px molded contours",
            shadowSpec = "7px 7px 15px #C5CCD9, -7px -7px 15px #FFFFFF",
            layoutSystem = "Same-hue canvas and cards sculpted via extruded convex & recessed concave lighting",
            screenFlowNotes = listOf(
                "01 Controls: Extruded tactile buttons that invert into inset pressed shadows on tap",
                "02 Dials: Recessed circular rotary sliders for audio, climate, or timers",
                "03 Contrast Guard: Saturated accent icons/pills ensure clean accessibility"
            ),
            referenceApps = listOf("Smart Home Controls", "Audio Synth Apps", "EV Cockpit Concepts"),
            engineeringSummary = "Single-surface monochrome extrusion using northwest white highlights and southeast cool shadows, paired with inset input wells."
        ),
        DesignStyleSpec(
            id = "aurora_mesh",
            code = "12",
            name = "Aurora / Mesh Gradient",
            classification = "AMBIENT LUMINOUS FLOW",
            searchQuery = "aurora mesh gradient dark mobile app ui",
            bgHex = "#070913",
            surfaceHex = "#131729",
            accentHex = "#EC4899",
            accent2Hex = "#2DD4BF",
            textHex = "#F8FAFC",
            typographyDisplay = "Space Grotesk / Satoshi (Bold)",
            typographyBody = "Plus Jakarta Sans (Medium)",
            typographyMono = "JetBrains Mono",
            borderSpec = "1px solid rgba(255,255,255,0.12)",
            radiusSpec = "22px fluid modern cards",
            shadowSpec = "Soft luminous chromatic bloom",
            layoutSystem = "Organic multi-stop radial aurora glows subtly breathing behind crisp dark translucent surfaces",
            screenFlowNotes = listOf(
                "01 Hero: Ambient glowing backdrop reacting smoothly to active state or AI voice input",
                "02 Cards: Semi-opaque obsidian cards allowing soft color bleed without hurting text contrast",
                "03 CTAs: Iridescent gradient pill buttons for high-intent primary actions"
            ),
            referenceApps = listOf("Stripe Mesh", "AI Voice Assistants", "Spotify Wrapped", "Calm"),
            engineeringSummary = "Atmospheric multi-stop radial gradients layered beneath dark frosted surfaces for futuristic emotional warmth."
        ),
        DesignStyleSpec(
            id = "text_cli",
            code = "13",
            name = "Command-Line / Text-First",
            classification = "DEVELOPER DENSITY",
            searchQuery = "cli terminal developer command palette ui design",
            bgHex = "#0D1117",
            surfaceHex = "#161B22",
            accentHex = "#58A6FF",
            accent2Hex = "#3FB950",
            textHex = "#E6EDF3",
            typographyDisplay = "JetBrains Mono (Bold)",
            typographyBody = "JetBrains Mono / Inter (Medium)",
            typographyMono = "JetBrains Mono",
            borderSpec = "1px solid #30363D crisp borders",
            radiusSpec = "6px–8px sharp developer radii",
            shadowSpec = "None (pure structural framing)",
            layoutSystem = "Slash-command top bar, keyboard shortcut badges (⌘K), dense scannable telemetry rows",
            screenFlowNotes = listOf(
                "01 Command Bar: Instant fuzzy search & action palette anchored cleanly at top",
                "02 Feed: High-density monospace rows with semantic status brackets ([LIVE], [OK])",
                "03 Detail: Diff-style indented key-value blocks with one-tap copy triggers"
            ),
            referenceApps = listOf("Raycast", "Warp Terminal", "GitHub Mobile", "Linear CLI"),
            engineeringSummary = "Information speed above all: keyboard-first command palettes, monospace alignment, semantic status tokens, and zero fluff."
        ),
        DesignStyleSpec(
            id = "spatial_hud",
            code = "14",
            name = "Spatial / Full-Bleed HUD",
            classification = "IMMERSIVE OVERLAY CANVAS",
            searchQuery = "spatial hud camera map full bleed mobile app ui",
            bgHex = "#05070B",
            surfaceHex = "#101520",
            accentHex = "#22D3EE",
            accent2Hex = "#F59E0B",
            textHex = "#F8FAFC",
            typographyDisplay = "Space Grotesk (Bold)",
            typographyBody = "Plus Jakarta Sans (SemiBold)",
            typographyMono = "JetBrains Mono (telemetry HUD)",
            borderSpec = "1px solid rgba(34,211,238,0.28)",
            radiusSpec = "24px detached floating pods",
            shadowSpec = "Deep drop shadow over live canvas/media",
            layoutSystem = "100% edge-to-edge media/map viewport with floating translucent control pods",
            screenFlowNotes = listOf(
                "01 Canvas: Full-bleed camera, map, or 3D viewport with minimal reticle & live readout",
                "02 Controls: Floating pill docks pinned cleanly to top & bottom safe areas",
                "03 Inspector: Expandable translucent bottom drawer revealing deep parameter sliders"
            ),
            referenceApps = listOf("Halide Camera", "Blackmagic Camera", "Google Maps", "DJI Fly"),
            engineeringSummary = "Content fills 100% of the screen while precision HUD capsules float above with backdrop blur and tactile telemetry readouts."
        ),
        DesignStyleSpec(
            id = "monochrome_eink",
            code = "15",
            name = "Monochrome & E-Ink",
            classification = "ZERO-NOISE PAPER FOCUS",
            searchQuery = "monochrome black white minimalist e-ink mobile app ui",
            bgHex = "#F4F4F0",
            surfaceHex = "#FFFFFF",
            accentHex = "#111111",
            accent2Hex = "#525252",
            textHex = "#0A0A0A",
            typographyDisplay = "Instrument Serif / Space Grotesk (Bold)",
            typographyBody = "Inter (Medium)",
            typographyMono = "JetBrains Mono",
            borderSpec = "1px solid #111111 crisp ink outlines",
            radiusSpec = "4px–6px clean paper cuts",
            shadowSpec = "None",
            layoutSystem = "Strict grayscale palette, inverted solid-black active states, zero chromatic distraction",
            screenFlowNotes = listOf(
                "01 Home: Calm distraction-free list of essential tasks or reading entries",
                "02 Active States: Instant B&W polarity inversion for selected pills and tabs",
                "03 Micro-Interactions: Crisp instant transitions without flashy dopamine effects"
            ),
            referenceApps = listOf("Light Phone OS", "reMarkable", "Olauncher", "Daylight Computer"),
            engineeringSummary = "Total elimination of color noise; hierarchy built strictly from black-on-paper contrast, weight, and 1px structural rules."
        ),
        DesignStyleSpec(
            id = "retro_y2k",
            code = "16",
            name = "Retro / Y2K / Pixel",
            classification = "NOSTALGIC BEVEL & CRT",
            searchQuery = "retro y2k pixel art os mobile web ui design",
            bgHex = "#0B1026",
            surfaceHex = "#1A2248",
            accentHex = "#00FF9D",
            accent2Hex = "#FF3EA5",
            textHex = "#E8F1FF",
            typographyDisplay = "Silkscreen / JetBrains Mono (Bold)",
            typographyBody = "JetBrains Mono / Space Mono",
            typographyMono = "JetBrains Mono",
            borderSpec = "2px outset beveled chrome frames",
            radiusSpec = "0px–2px stepped pixel corners",
            shadowSpec = "4px 4px 0px #040714 crisp retro shadow",
            layoutSystem = "Classic OS window titlebars, phosphor neon highlights, subtle scanline textures",
            screenFlowNotes = listOf(
                "01 Window Chrome: Framed panels with classic titlebars, status tickers, and pixel badges",
                "02 Controls: Beveled tactile buttons with instant inverted active highlight",
                "03 Feedback: Terminal typewriter reveals and chunky stepped progress bars"
            ),
            referenceApps = listOf("Poolsuite FM", "Playdate", "Nothing Glyph Concepts", "Y2K Web Portals"),
            engineeringSummary = "Cyber-cobalt and phosphor-mint palette, 2px beveled window frames, stepped pixel corners, and playful terminal micro-interactions."
        )
    )
}
