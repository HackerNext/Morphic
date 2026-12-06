package com.morphic.studio.data.catalog

import com.morphic.studio.data.model.AnimationCategory
import com.morphic.studio.data.model.AnimationPreset
import com.morphic.studio.data.model.DesignPreset

object DesignCatalog {

    val designPresets: List<DesignPreset> = listOf(
        DesignPreset(
            id = "m3_expressive",
            name = "Material 3 Expressive",
            tagline = "Tactile tonal surfaces, pill controls, elevated FABs",
            bgHex = "#10131A",
            surfaceHex = "#1A1F2C",
            surfaceAltHex = "#242B3D",
            accentHex = "#A78BFA",
            secondaryAccentHex = "#34D399",
            textPrimaryHex = "#F4F6FB",
            textSecondaryHex = "#9AA5BE",
            borderSpec = "1px solid rgba(167,139,250,0.18)",
            shadowSpec = "0 10px 26px rgba(0,0,0,0.34)",
            radiusPx = 24,
            buttonRadiusPx = 999,
            fontStack = "'Plus Jakarta Sans', system-ui, sans-serif",
            headingFontStack = "'Space Grotesk', system-ui, sans-serif",
            keyCharacteristics = listOf(
                "Dynamic tonal elevation containers with 24dp corner radii",
                "Full-pill action buttons and expressive variable-width chips",
                "Elevated tonal FAB with spring morph states",
                "Adaptive surface tinting instead of harsh borders"
            ),
            recommendedAnimationIds = listOf(
                "launch_container", "load_morph_shape", "nav_shared_hero",
                "btn_ink_ripple", "btn_pill_morph", "ovl_bottom_sheet", "txt_floating_label"
            )
        ),
        DesignPreset(
            id = "apple_liquid_glass",
            name = "Apple HIG / Liquid Glass",
            tagline = "Frosted translucency, specular hairlines, spring depth",
            bgHex = "#0A0E17",
            surfaceHex = "rgba(255,255,255,0.09)",
            surfaceAltHex = "rgba(255,255,255,0.15)",
            accentHex = "#38BDF8",
            secondaryAccentHex = "#818CF8",
            textPrimaryHex = "#F8FAFC",
            textSecondaryHex = "#CBD5E1",
            borderSpec = "1px solid rgba(255,255,255,0.22)",
            shadowSpec = "0 16px 40px rgba(0,0,0,0.42), inset 0 1px 0 rgba(255,255,255,0.32)",
            radiusPx = 26,
            buttonRadiusPx = 18,
            fontStack = "-apple-system, BlinkMacSystemFont, 'SF Pro Text', sans-serif",
            headingFontStack = "-apple-system, BlinkMacSystemFont, 'SF Pro Display', sans-serif",
            keyCharacteristics = listOf(
                "22px backdrop-filter blur with top specular rim highlight",
                "Floating translucent bottom pill tab bar",
                "Continuous squircle radii and spring-weighted sheet scale-back",
                "Crisp hierarchy with high-legibility system typography"
            ),
            recommendedAnimationIds = listOf(
                "launch_container", "load_shimmer", "nav_modal_scale",
                "btn_elastic_squish", "btn_liquid_toggle", "ovl_center_pop", "list_rubber_band"
            )
        ),
        DesignPreset(
            id = "minimal_flat",
            name = "Minimalism & Flat Design",
            tagline = "High whitespace, crisp 2D iconography, zero shadows",
            bgHex = "#FAFAFA",
            surfaceHex = "#FFFFFF",
            surfaceAltHex = "#F1F5F9",
            accentHex = "#111827",
            secondaryAccentHex = "#2563EB",
            textPrimaryHex = "#0F172A",
            textSecondaryHex = "#64748B",
            borderSpec = "1px solid #E2E8F0",
            shadowSpec = "none",
            radiusPx = 12,
            buttonRadiusPx = 10,
            fontStack = "'Inter', system-ui, sans-serif",
            headingFontStack = "'Inter', system-ui, sans-serif",
            keyCharacteristics = listOf(
                "Generous negative space and crisp 1px neutral structural dividers",
                "Zero drop shadows, zero gradients, pure 2D flat surfaces",
                "Single high-contrast accent used sparingly for primary CTAs",
                "Tight typographic grid with uncluttered row spacing"
            ),
            recommendedAnimationIds = listOf(
                "launch_stagger", "load_shimmer", "nav_push_pop",
                "btn_pill_morph", "ovl_toast_slide", "list_accordion", "txt_svg_check"
            )
        ),
        DesignPreset(
            id = "neo_brutalism",
            name = "Neo-Brutalism",
            tagline = "High-contrast fills, 2.5px black borders, hard offset shadows",
            bgHex = "#FFFBEB",
            surfaceHex = "#FFFFFF",
            surfaceAltHex = "#FDE047",
            accentHex = "#FF4D8D",
            secondaryAccentHex = "#22D3EE",
            textPrimaryHex = "#09090B",
            textSecondaryHex = "#27272A",
            borderSpec = "2.5px solid #09090B",
            shadowSpec = "5px 5px 0px #09090B",
            radiusPx = 6,
            buttonRadiusPx = 6,
            fontStack = "'Space Grotesk', 'Arial Black', sans-serif",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "Thick 2.5px solid black borders around every card, pill, and input",
                "Unblurred hard 5px offset drop shadows that collapse on press",
                "Saturated acidic yellow, hot pink, and electric cyan color blocking",
                "Heavy grotesque uppercase micro-labels and bold punchy type"
            ),
            recommendedAnimationIds = listOf(
                "launch_stagger", "load_liquid_gauge", "nav_tab_slide",
                "btn_elastic_squish", "ovl_error_shake", "ovl_center_pop", "txt_odometer"
            )
        ),
        DesignPreset(
            id = "glassmorphism",
            name = "Glassmorphism",
            tagline = "Multi-layered frosted blur cards over luminous mesh orbs",
            bgHex = "#0F0C29",
            surfaceHex = "rgba(255,255,255,0.11)",
            surfaceAltHex = "rgba(255,255,255,0.18)",
            accentHex = "#C084FC",
            secondaryAccentHex = "#38BDF8",
            textPrimaryHex = "#FFFFFF",
            textSecondaryHex = "#D8B4FE",
            borderSpec = "1px solid rgba(255,255,255,0.24)",
            shadowSpec = "0 12px 32px rgba(15,12,41,0.45)",
            radiusPx = 22,
            buttonRadiusPx = 16,
            fontStack = "'Plus Jakarta Sans', sans-serif",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "Multi-stop glowing orb backdrop behind frosted translucent planes",
                "Layered 18px backdrop-filter blur and luminous inner rim edges",
                "Semi-transparent interactive pills with frosted hover lift",
                "High-contrast crisp white typography over diffused glass"
            ),
            recommendedAnimationIds = listOf(
                "launch_logo_morph", "load_morph_shape", "nav_shared_hero",
                "btn_elastic_squish", "ovl_center_pop", "ovl_corner_popover", "txt_odometer"
            )
        ),
        DesignPreset(
            id = "bento_grid",
            name = "Bento Grid UI",
            tagline = "Modular asymmetric rounded data tiles and KPI cells",
            bgHex = "#090B10",
            surfaceHex = "#141822",
            surfaceAltHex = "#1D2433",
            accentHex = "#6366F1",
            secondaryAccentHex = "#10B981",
            textPrimaryHex = "#F8FAFC",
            textSecondaryHex = "#94A3B8",
            borderSpec = "1px solid #242C3D",
            shadowSpec = "0 6px 20px rgba(0,0,0,0.3)",
            radiusPx = 20,
            buttonRadiusPx = 14,
            fontStack = "'Plus Jakarta Sans', sans-serif",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "2-column asymmetric modular grid with spanning hero metrics",
                "Uniform 10px gutters and tightly matched 20px tile corner radii",
                "Self-contained mini-widgets (sparklines, progress rings, status badges)",
                "Clean dark graphite tiles with high-signal color accents"
            ),
            recommendedAnimationIds = listOf(
                "launch_stagger", "load_shimmer", "nav_tab_slide",
                "btn_elastic_squish", "ovl_bottom_sheet", "list_drag_reorder", "txt_odometer"
            )
        ),
        DesignPreset(
            id = "dark_oled",
            name = "Dark Mode & OLED Minimalism",
            tagline = "True #000000 canvas, luminous micro-accents, crisp data",
            bgHex = "#000000",
            surfaceHex = "#0D0F14",
            surfaceAltHex = "#161922",
            accentHex = "#00F5D4",
            secondaryAccentHex = "#7B61FF",
            textPrimaryHex = "#FFFFFF",
            textSecondaryHex = "#8B95A5",
            borderSpec = "1px solid #1E222D",
            shadowSpec = "0 0 20px rgba(0,245,212,0.08)",
            radiusPx = 16,
            buttonRadiusPx = 14,
            fontStack = "'Plus Jakarta Sans', sans-serif",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "Pure #000000 OLED background for infinite contrast & power savings",
                "Whisper-thin 1px graphite borders defining card geometry",
                "Luminous cyan-mint highlights reserved for live telemetry and CTAs",
                "Tabular numerals for aligned real-time metrics"
            ),
            recommendedAnimationIds = listOf(
                "launch_logo_morph", "load_liquid_gauge", "nav_push_pop",
                "btn_ink_ripple", "ovl_toast_slide", "list_parallax_header", "txt_odometer"
            )
        ),
        DesignPreset(
            id = "claymorphism",
            name = "Claymorphism & 3D Soft UI",
            tagline = "Puffy tactile 3D pastel surfaces with dual inner shadows",
            bgHex = "#EEF2FF",
            surfaceHex = "#FFFFFF",
            surfaceAltHex = "#E0E7FF",
            accentHex = "#6366F1",
            secondaryAccentHex = "#F472B6",
            textPrimaryHex = "#1E1B4B",
            textSecondaryHex = "#6366F1",
            borderSpec = "1px solid rgba(255,255,255,0.8)",
            shadowSpec = "10px 14px 28px rgba(99,102,241,0.18), inset -6px -6px 14px rgba(99,102,241,0.14), inset 6px 6px 14px rgba(255,255,255,0.95)",
            radiusPx = 30,
            buttonRadiusPx = 22,
            fontStack = "'Plus Jakarta Sans', sans-serif",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "Inflated 30px rounded forms sculpted with dual inner + outer soft shadows",
                "Playful pastel lavender, coral, and sky palette with buoyant depth",
                "Squishy physical button feedback simulating soft silicone",
                "Friendly rounded typography and floating pill controls"
            ),
            recommendedAnimationIds = listOf(
                "launch_container", "load_morph_shape", "nav_modal_scale",
                "btn_elastic_squish", "btn_fab_arc", "ovl_center_pop", "list_rubber_band"
            )
        ),
        DesignPreset(
            id = "neumorphism",
            name = "Neumorphism (Soft UI)",
            tagline = "Extruded & recessed monochromatic surfaces with dual lighting",
            bgHex = "#E4E9F2",
            surfaceHex = "#E4E9F2",
            surfaceAltHex = "#DCE2EE",
            accentHex = "#4F46E5",
            secondaryAccentHex = "#0EA5E9",
            textPrimaryHex = "#1E293B",
            textSecondaryHex = "#64748B",
            borderSpec = "1px solid rgba(255,255,255,0.45)",
            shadowSpec = "7px 7px 16px #C5CCD9, -7px -7px 16px #FFFFFF",
            radiusPx = 22,
            buttonRadiusPx = 16,
            fontStack = "'Plus Jakarta Sans', sans-serif",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "Same base surface hue as background sculpted purely by light & shadow",
                "Dual opposing northwest white highlight and southeast cool shadow",
                "Recessed inset shadow wells for text inputs and active toggles",
                "Subtle high-contrast accent pills to preserve accessibility"
            ),
            recommendedAnimationIds = listOf(
                "launch_stagger", "load_liquid_gauge", "nav_tab_slide",
                "btn_liquid_toggle", "btn_elastic_squish", "ovl_bottom_sheet", "list_accordion"
            )
        ),
        DesignPreset(
            id = "editorial_swiss",
            name = "Editorial & Swiss Typography",
            tagline = "Magazine asymmetric grids, oversized serif/grotesque type",
            bgHex = "#F7F4EF",
            surfaceHex = "#FFFFFF",
            surfaceAltHex = "#EFEAE1",
            accentHex = "#D9381E",
            secondaryAccentHex = "#141414",
            textPrimaryHex = "#111111",
            textSecondaryHex = "#57534E",
            borderSpec = "1px solid #1C1917",
            shadowSpec = "none",
            radiusPx = 2,
            buttonRadiusPx = 2,
            fontStack = "'Inter', Helvetica, Arial, sans-serif",
            headingFontStack = "Georgia, 'Times New Roman', serif",
            keyCharacteristics = listOf(
                "Strict Swiss grid with hairline 1px black rule dividers",
                "Oversized editorial serif display headlines paired with grotesque body",
                "International vermilion red accent and sharp 2px architectural corners",
                "Numbered index labels (01, 02, 03) and magazine metadata bars"
            ),
            recommendedAnimationIds = listOf(
                "launch_stagger", "load_shimmer", "nav_push_pop",
                "btn_ink_ripple", "ovl_corner_popover", "list_parallax_header", "txt_typewriter"
            )
        ),
        DesignPreset(
            id = "skeuomorphism",
            name = "Skeuomorphism (Hardware Tactile)",
            tagline = "Brushed metal dials, physical switches, LED indicators",
            bgHex = "#1F2227",
            surfaceHex = "#2B3038",
            surfaceAltHex = "#181B20",
            accentHex = "#FF7A00",
            secondaryAccentHex = "#22C55E",
            textPrimaryHex = "#F1F5F9",
            textSecondaryHex = "#9CA3AF",
            borderSpec = "1px solid #454C57",
            shadowSpec = "0 6px 14px rgba(0,0,0,0.6), inset 0 1px 1px rgba(255,255,255,0.22)",
            radiusPx = 14,
            buttonRadiusPx = 10,
            fontStack = "'JetBrains Mono', monospace",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "Anodized brushed aluminum surface gradients and beveled metallic edges",
                "Recessed physical LCD display screens with glowing status LEDs",
                "Tactile hardware push-buttons with specular top rims and deep shadows",
                "Braun/Teenage Engineering inspired orange & emerald indicator accents"
            ),
            recommendedAnimationIds = listOf(
                "launch_logo_morph", "load_liquid_gauge", "nav_tab_slide",
                "btn_liquid_toggle", "btn_elastic_squish", "ovl_center_pop", "txt_odometer"
            )
        ),
        DesignPreset(
            id = "retro_y2k_pixel",
            name = "Retro / Y2K / Pixel Art",
            tagline = "Beveled chrome windows, pixel glyphs, CRT terminal glow",
            bgHex = "#0B1026",
            surfaceHex = "#1A2248",
            surfaceAltHex = "#C0C7D6",
            accentHex = "#00FF9D",
            secondaryAccentHex = "#FF3EA5",
            textPrimaryHex = "#E8F1FF",
            textSecondaryHex = "#91A3D1",
            borderSpec = "2px outset #94A3D6",
            shadowSpec = "4px 4px 0px #040714",
            radiusPx = 2,
            buttonRadiusPx = 2,
            fontStack = "'JetBrains Mono', 'Courier New', monospace",
            headingFontStack = "'JetBrains Mono', monospace",
            keyCharacteristics = listOf(
                "Classic 2px beveled window title bars with pixel close/min glyphs",
                "Subtle CRT scanline texture overlay and phosphor neon highlights",
                "Y2K cyber-cobalt, acid mint, and chrome silver surface contrast",
                "Sharp stepped pixel corners and terminal status tickers"
            ),
            recommendedAnimationIds = listOf(
                "launch_logo_morph", "load_liquid_gauge", "nav_tab_slide",
                "btn_elastic_squish", "ovl_error_shake", "ovl_toast_slide", "txt_typewriter"
            )
        ),
        DesignPreset(
            id = "monochrome_eink",
            name = "Monochrome & E-Ink",
            tagline = "Strict grayscale palette, 1px crisp borders, zero color noise",
            bgHex = "#F4F4F2",
            surfaceHex = "#FFFFFF",
            surfaceAltHex = "#EAEAE6",
            accentHex = "#111111",
            secondaryAccentHex = "#444444",
            textPrimaryHex = "#0A0A0A",
            textSecondaryHex = "#525252",
            borderSpec = "1px solid #111111",
            shadowSpec = "none",
            radiusPx = 4,
            buttonRadiusPx = 4,
            fontStack = "'Plus Jakarta Sans', sans-serif",
            headingFontStack = "Georgia, serif",
            keyCharacteristics = listOf(
                "Strict paper-white and charcoal ink monochrome color discipline",
                "Zero chromatic distraction; hierarchy driven by weight and 1px rules",
                "Inverted solid-black pill states for active navigation and actions",
                "Calm paper-like contrast optimized for deep reading focus"
            ),
            recommendedAnimationIds = listOf(
                "launch_stagger", "load_shimmer", "nav_push_pop",
                "btn_pill_morph", "ovl_bottom_sheet", "list_accordion", "txt_svg_check"
            )
        ),
        DesignPreset(
            id = "text_cli",
            name = "Text-First / Command-Line UI",
            tagline = "Typography-dense rows, slash-command bar, monospace speed",
            bgHex = "#0D1117",
            surfaceHex = "#161B22",
            surfaceAltHex = "#1F2631",
            accentHex = "#58A6FF",
            secondaryAccentHex = "#3FB950",
            textPrimaryHex = "#E6EDF3",
            textSecondaryHex = "#8B949E",
            borderSpec = "1px solid #30363D",
            shadowSpec = "none",
            radiusPx = 8,
            buttonRadiusPx = 6,
            fontStack = "'JetBrains Mono', monospace",
            headingFontStack = "'JetBrains Mono', monospace",
            keyCharacteristics = listOf(
                "Persistent top slash-command palette input (`> /search or run...`)",
                "High-density monospace data rows with inline keyboard shortcut badges",
                "GitHub/Linear-grade semantic status tags ([LIVE], [OK], [SYNC])",
                "Zero decorative bloat; every pixel transmits actionable state"
            ),
            recommendedAnimationIds = listOf(
                "launch_stagger", "load_shimmer", "nav_push_pop",
                "btn_pill_morph", "ovl_toast_slide", "list_swipe_action", "txt_typewriter"
            )
        ),
        DesignPreset(
            id = "aurora_mesh",
            name = "Aurora / Mesh Gradient UI",
            tagline = "Organic glowing radial mesh gradients behind sleek dark glass",
            bgHex = "#070913",
            surfaceHex = "rgba(18,22,38,0.74)",
            surfaceAltHex = "rgba(30,36,62,0.78)",
            accentHex = "#EC4899",
            secondaryAccentHex = "#2DD4BF",
            textPrimaryHex = "#F8FAFC",
            textSecondaryHex = "#B6C2E2",
            borderSpec = "1px solid rgba(255,255,255,0.14)",
            shadowSpec = "0 14px 36px rgba(0,0,0,0.45)",
            radiusPx = 22,
            buttonRadiusPx = 999,
            fontStack = "'Plus Jakarta Sans', sans-serif",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "Multi-layered violet, magenta, and teal radial aurora mesh backdrop",
                "Translucent dark obsidian cards letting luminous ambient hues bleed through",
                "Gradient-filled primary CTA buttons with soft luminous outer bloom",
                "Airy modern spacing paired with geometric display typography"
            ),
            recommendedAnimationIds = listOf(
                "launch_logo_morph", "load_morph_shape", "nav_shared_hero",
                "btn_elastic_squish", "btn_fab_arc", "ovl_center_pop", "txt_odometer"
            )
        ),
        DesignPreset(
            id = "spatial_hud",
            name = "Spatial / Full-Bleed HUD",
            tagline = "Edge-to-edge live viewport with floating translucent HUD pills",
            bgHex = "#05070B",
            surfaceHex = "rgba(16,20,30,0.62)",
            surfaceAltHex = "rgba(255,255,255,0.12)",
            accentHex = "#22D3EE",
            secondaryAccentHex = "#F59E0B",
            textPrimaryHex = "#F8FAFC",
            textSecondaryHex = "#94A3B8",
            borderSpec = "1px solid rgba(34,211,238,0.28)",
            shadowSpec = "0 12px 32px rgba(0,0,0,0.55)",
            radiusPx = 24,
            buttonRadiusPx = 999,
            fontStack = "'Plus Jakarta Sans', sans-serif",
            headingFontStack = "'Space Grotesk', sans-serif",
            keyCharacteristics = listOf(
                "Full-bleed interactive canvas/telemetry backdrop spanning 100% viewport",
                "Detached floating HUD control pills anchored along top & bottom edges",
                "Precision reticle markers, live telemetry readouts, and ambient blur",
                "Spatial depth layers with floating overlay drawers"
            ),
            recommendedAnimationIds = listOf(
                "launch_container", "load_liquid_gauge", "nav_modal_scale",
                "btn_fab_arc", "ovl_corner_popover", "list_parallax_header", "txt_odometer"
            )
        )
    )

    val animationPresets: List<AnimationPreset> = listOf(
        // 1. App Opening & Launch (3)
        AnimationPreset(
            id = "launch_container",
            name = "Icon-to-Screen Container Transform",
            category = AnimationCategory.LAUNCH,
            durationMs = 420,
            easingSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            summary = "Expands smoothly from rounded icon badge into full viewport canvas.",
            cssDirective = "scale(0.84) border-radius(44px) -> scale(1) border-radius(0px)"
        ),
        AnimationPreset(
            id = "launch_logo_morph",
            name = "Vector Logo Morph Reveal",
            category = AnimationCategory.LAUNCH,
            durationMs = 460,
            easingSpec = "cubic-bezier(0.16, 1, 0.3, 1)",
            summary = "Geometric brand glyph draws & morphs cleanly into the app header.",
            cssDirective = "stroke-dashoffset + clip-path radial reveal into main screen"
        ),
        AnimationPreset(
            id = "launch_stagger",
            name = "Staggered Cascade Entrance (35ms wave)",
            category = AnimationCategory.LAUNCH,
            durationMs = 380,
            easingSpec = "spring(damping=0.78, stiffness=380)",
            summary = "Cards and rows cascade upward sequentially at 35ms intervals.",
            cssDirective = "translateY(18px) opacity(0) -> translateY(0) opacity(1), delay = i * 35ms"
        ),

        // 2. Loading & Progress (4)
        AnimationPreset(
            id = "load_shimmer",
            name = "Skeleton Shimmer Sweep",
            category = AnimationCategory.LOADING,
            durationMs = 1200,
            easingSpec = "linear infinite",
            summary = "Diagonal specular highlight sweeps cleanly across placeholder blocks.",
            cssDirective = "linear-gradient(110deg) background-position sweep -200% -> 200%"
        ),
        AnimationPreset(
            id = "load_morph_shape",
            name = "Morphing Shape Loader",
            category = AnimationCategory.LOADING,
            durationMs = 900,
            easingSpec = "cubic-bezier(0.65, 0, 0.35, 1) infinite",
            summary = "Fluid geometric badge morphs between circle, squircle, and diamond.",
            cssDirective = "border-radius + rotate(0deg -> 180deg) organic shape cycle"
        ),
        AnimationPreset(
            id = "load_liquid_gauge",
            name = "Liquid Determinate Gauge",
            category = AnimationCategory.LOADING,
            durationMs = 750,
            easingSpec = "cubic-bezier(0.34, 1.4, 0.64, 1)",
            summary = "Progress fill rises with a subtle oscillating meniscus shimmer.",
            cssDirective = "width/height spring interpolation + wave sheen overlay"
        ),
        AnimationPreset(
            id = "load_pull_refresh",
            name = "Elastic Pull-to-Refresh",
            category = AnimationCategory.LOADING,
            durationMs = 440,
            easingSpec = "spring(damping=0.62, stiffness=420)",
            summary = "Overscroll tension stretches top indicator then snaps back with bounce.",
            cssDirective = "translateY elastic resistance + spin release"
        ),

        // 3. Screen & Navigation Transitions (4)
        AnimationPreset(
            id = "nav_push_pop",
            name = "Hierarchical Push / Pop Slide",
            category = AnimationCategory.NAVIGATION,
            durationMs = 320,
            easingSpec = "cubic-bezier(0.2, 0.8, 0.2, 1)",
            summary = "Child view glides in from right while parent shifts 25% left with dim.",
            cssDirective = "incoming translateX(100% -> 0%), outgoing translateX(0% -> -25%)"
        ),
        AnimationPreset(
            id = "nav_shared_hero",
            name = "Shared Element Hero Transition",
            category = AnimationCategory.NAVIGATION,
            durationMs = 380,
            easingSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            summary = "Selected card seamlessly expands its bounds into detail header.",
            cssDirective = "FLIP bounding-rect scale & translate interpolation"
        ),
        AnimationPreset(
            id = "nav_tab_slide",
            name = "Lateral Tab Cross-Slide",
            category = AnimationCategory.NAVIGATION,
            durationMs = 280,
            easingSpec = "cubic-bezier(0.25, 0.9, 0.3, 1)",
            summary = "Bottom tab screens cross-slide horizontally with spring indicator pill.",
            cssDirective = "translateX(±24px) + opacity crossfade + gliding active pill"
        ),
        AnimationPreset(
            id = "nav_modal_scale",
            name = "Modal Card Scale-Back Sheet",
            category = AnimationCategory.NAVIGATION,
            durationMs = 360,
            easingSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            summary = "Background screen scales to 0.93 and rounds corners as modal rises.",
            cssDirective = "root scale(0.93) brightness(0.76) while sheet translateY(100% -> 0)"
        ),

        // 4. Button & Control Micro-Interactions (5)
        AnimationPreset(
            id = "btn_elastic_squish",
            name = "Elastic Squish & Spring Rebound",
            category = AnimationCategory.BUTTONS,
            durationMs = 260,
            easingSpec = "cubic-bezier(0.34, 1.56, 0.64, 1)",
            summary = "Compresses to 0.93 on press and rebounds with crisp tactile overshoot.",
            cssDirective = "active scale(0.93) -> release overshoot scale(1.03) -> 1.0"
        ),
        AnimationPreset(
            id = "btn_ink_ripple",
            name = "Touch-Coordinate Ink Ripple",
            category = AnimationCategory.BUTTONS,
            durationMs = 420,
            easingSpec = "cubic-bezier(0.2, 0, 0, 1)",
            summary = "Radial translucent wave blooms directly from the exact tap point.",
            cssDirective = "dynamic span at pointer (x,y) scale(0 -> 4) opacity(0.35 -> 0)"
        ),
        AnimationPreset(
            id = "btn_pill_morph",
            name = "Stateful Pill-to-Spinner-to-Check Morph",
            category = AnimationCategory.BUTTONS,
            durationMs = 520,
            easingSpec = "cubic-bezier(0.34, 1.35, 0.64, 1)",
            summary = "CTA pill contracts into spinner then blooms into emerald checkmark state.",
            cssDirective = "width morph -> spinner ring -> SVG check stroke draw"
        ),
        AnimationPreset(
            id = "btn_fab_arc",
            name = "FAB Radial Speed-Dial Arc",
            category = AnimationCategory.BUTTONS,
            durationMs = 300,
            easingSpec = "cubic-bezier(0.34, 1.56, 0.64, 1)",
            summary = "Floating action button rotates 45deg and fans quick actions in an arc.",
            cssDirective = "rotate(45deg) + staggered radial polar offsets for child mini-FABs"
        ),
        AnimationPreset(
            id = "btn_liquid_toggle",
            name = "Liquid Pill Toggle Switch",
            category = AnimationCategory.BUTTONS,
            durationMs = 280,
            easingSpec = "cubic-bezier(0.34, 1.56, 0.64, 1)",
            summary = "Thumb stretches horizontally mid-flight like a mercury droplet.",
            cssDirective = "thumb width stretch mid-transition + spring track fill"
        ),

        // 5. Dialog Boxes, Popups & Overlays (5)
        AnimationPreset(
            id = "ovl_center_pop",
            name = "Center Scale-Pop + Scrim Fade",
            category = AnimationCategory.OVERLAYS,
            durationMs = 300,
            easingSpec = "cubic-bezier(0.34, 1.56, 0.64, 1)",
            summary = "Modal dialog pops from 0.88 scale with smooth blurred backdrop scrim.",
            cssDirective = "scale(0.88 -> 1.0) opacity(0 -> 1) over blurred scrim"
        ),
        AnimationPreset(
            id = "ovl_corner_popover",
            name = "Corner-Anchored Popover Unfurl",
            category = AnimationCategory.OVERLAYS,
            durationMs = 260,
            easingSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            summary = "Context menu unfurls cleanly from its trigger anchor origin.",
            cssDirective = "transform-origin top-right; scale(0.82 -> 1) translateY(-6px -> 0)"
        ),
        AnimationPreset(
            id = "ovl_bottom_sheet",
            name = "Velocity-Driven Bottom Sheet Snap",
            category = AnimationCategory.OVERLAYS,
            durationMs = 360,
            easingSpec = "cubic-bezier(0.22, 1.18, 0.36, 1)",
            summary = "Drawer slides upward from bottom edge with subtle spring overshoot.",
            cssDirective = "translateY(100% -> 0%) with damped spring settle"
        ),
        AnimationPreset(
            id = "ovl_toast_slide",
            name = "Dynamic Top/Bottom Toast Slide",
            category = AnimationCategory.OVERLAYS,
            durationMs = 320,
            easingSpec = "cubic-bezier(0.34, 1.45, 0.64, 1)",
            summary = "Floating status pill glides in with spring bounce and auto-dismisses.",
            cssDirective = "translateY(-120% -> 0%) scale(0.92 -> 1)"
        ),
        AnimationPreset(
            id = "ovl_error_shake",
            name = "Error Attention Horizontal Shake",
            category = AnimationCategory.OVERLAYS,
            durationMs = 380,
            easingSpec = "cubic-bezier(0.36, 0.07, 0.19, 0.97)",
            summary = "Rapid damped horizontal oscillation highlights invalid input or warning.",
            cssDirective = "keyframes translateX(0, -8px, 8px, -5px, 5px, -2px, 0)"
        ),

        // 6. Settings, Lists & Scroll (5)
        AnimationPreset(
            id = "list_accordion",
            name = "Smooth Accordion Height Expand",
            category = AnimationCategory.LISTS,
            durationMs = 300,
            easingSpec = "cubic-bezier(0.25, 0.9, 0.3, 1)",
            summary = "Settings row smoothly expands content height while rotating chevron.",
            cssDirective = "grid-template-rows(0fr -> 1fr) + chevron rotate(180deg)"
        ),
        AnimationPreset(
            id = "list_swipe_action",
            name = "Swipe-to-Action Reveal Tray",
            category = AnimationCategory.LISTS,
            durationMs = 280,
            easingSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            summary = "Sliding a row exposes contextual quick-action buttons underneath.",
            cssDirective = "foreground translateX(-84px) revealing colored action buttons"
        ),
        AnimationPreset(
            id = "list_drag_reorder",
            name = "Elevated Drag-and-Drop Reorder",
            category = AnimationCategory.LISTS,
            durationMs = 240,
            easingSpec = "cubic-bezier(0.2, 0.8, 0.2, 1)",
            summary = "Active item lifts with deeper shadow while neighbors smoothly shift.",
            cssDirective = "scale(1.03) elevated shadow + smooth sibling translateY swap"
        ),
        AnimationPreset(
            id = "list_parallax_header",
            name = "Collapsing Parallax Header",
            category = AnimationCategory.LISTS,
            durationMs = 16,
            easingSpec = "scroll-linked 1:0.55 ratio",
            summary = "Hero header compresses seamlessly into a compact sticky bar on scroll.",
            cssDirective = "scrollTop listener scaling hero typography & sticky blur bar"
        ),
        AnimationPreset(
            id = "list_rubber_band",
            name = "Rubber-Band Overscroll Stretch",
            category = AnimationCategory.LISTS,
            durationMs = 420,
            easingSpec = "spring(damping=0.72, stiffness=340)",
            summary = "Scroll boundaries yield elastically and spring cleanly back to rest.",
            cssDirective = "overscroll-behavior + elastic vertical transform rebound"
        ),

        // 7. Text & Number Interactions (4)
        AnimationPreset(
            id = "txt_floating_label",
            name = "Floating Input Label Glide",
            category = AnimationCategory.TEXT,
            durationMs = 220,
            easingSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            summary = "Placeholder label glides smoothly upward and scales down on focus.",
            cssDirective = "focus/filled translateY(-18px) scale(0.78) accent color"
        ),
        AnimationPreset(
            id = "txt_odometer",
            name = "Mechanical Odometer Digit Roll",
            category = AnimationCategory.TEXT,
            durationMs = 540,
            easingSpec = "cubic-bezier(0.16, 1, 0.3, 1)",
            summary = "Numeric metrics roll smoothly through digits on updates.",
            cssDirective = "requestAnimationFrame interpolated tabular-nums digit roll"
        ),
        AnimationPreset(
            id = "txt_typewriter",
            name = "Streaming Typewriter Reveal",
            category = AnimationCategory.TEXT,
            durationMs = 680,
            easingSpec = "steps(end) with blinking cursor",
            summary = "AI insights and status readouts stream character-by-character.",
            cssDirective = "incremental substring reveal + 500ms cursor caret pulse"
        ),
        AnimationPreset(
            id = "txt_svg_check",
            name = "SVG Checkmark & Strikethrough Draw",
            category = AnimationCategory.TEXT,
            durationMs = 340,
            easingSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            summary = "Vector stroke draws crisply across completed tasks and confirmations.",
            cssDirective = "stroke-dashoffset(48 -> 0) + line-through width(0% -> 100%)"
        )
    )

    fun findDesign(id: String): DesignPreset =
        designPresets.firstOrNull { it.id == id } ?: designPresets.first()

    fun findAnimations(ids: Set<String>): List<AnimationPreset> =
        animationPresets.filter { it.id in ids }

    fun animationsByCategory(category: AnimationCategory): List<AnimationPreset> =
        animationPresets.filter { it.category == category }
}
