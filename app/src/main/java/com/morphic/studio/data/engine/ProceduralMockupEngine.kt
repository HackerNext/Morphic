package com.morphic.studio.data.engine

import com.morphic.studio.data.model.AnimationPreset
import com.morphic.studio.data.model.DesignPreset
import com.morphic.studio.data.model.ElementOverride
import com.morphic.studio.data.model.ElementPatchResponse
import com.morphic.studio.data.model.FullGenerationResponse
import com.morphic.studio.data.model.InspectedElement

object ProceduralMockupEngine {

    private data class DomainSpec(
        val appName: String,
        val badgeText: String,
        val heroLabel: String,
        val heroValue: String,
        val heroNumeric: Double,
        val heroPrefix: String,
        val heroSuffix: String,
        val heroDelta: String,
        val primaryCta: String,
        val secondaryCta: String,
        val tabNames: List<String>,
        val metrics: List<Pair<String, String>>,
        val items: List<Triple<String, String, String>>,
        val dialogTitle: String,
        val dialogBody: String,
        val dialogConfirm: String,
        val toastText: String,
        val inputPlaceholder: String,
        val streamNote: String
    )

    fun enhanceIdeaOffline(rawPrompt: String): String {
        val clean = rawPrompt.trim()
        if (clean.isEmpty()) {
            return "A crypto portfolio tracker with live price telemetry, quick token swap sheet, customizable price alert triggers, holdings breakdown cards, and biometric trade confirmation dialog."
        }
        val lower = clean.lowercase()
        val domainAdditions = when {
            lower.containsAny("crypto", "wallet", "coin", "btc", "eth", "swap", "trade", "stock", "finance", "bank", "budget") ->
                "Include a real-time balance hero with odometer roll, 24h delta pill, quick Swap / Send action controls, live watchlist rows with spark indicators, a quick-execute confirmation dialog, and price alert threshold toggles."
            lower.containsAny("fit", "workout", "gym", "run", "health", "calorie", "sleep", "step", "heart") ->
                "Include a daily readiness ring and live calorie/step telemetry hero, quick Start Session CTA, modular workout split cards, recovery trend feed, session summary modal, and wearable sync settings."
            lower.containsAny("shop", "store", "cart", "commerce", "product", "sneaker", "fashion", "buy", "order") ->
                "Include a featured drop showcase card, live filter pills, quick-add cart action with stateful checkmark morph, order summary checkout sheet, live shipping tracker, and saved payment preferences."
            lower.containsAny("music", "audio", "podcast", "player", "beat", "radio", "spotify", "song") ->
                "Include a spatial now-playing deck with animated progress gauge, tactile transport controls, curated queue rows with swipe-to-queue, equalizer modal sheet, and audio quality toggles."
            lower.containsAny("chat", "social", "message", "feed", "community", "friend", "post") ->
                "Include an active presence strip, interactive message/feed cards with quick reactions, floating compose action arc, thread detail modal, live typing indicator, and notification filters."
            lower.containsAny("travel", "flight", "hotel", "trip", "map", "booking", "ride", "taxi") ->
                "Include an active itinerary boarding card with countdown telemetry, quick Check-In / Route CTA, destination discovery tiles, booking confirmation modal, and offline map toggles."
            else ->
                "Include a high-clarity primary dashboard screen with live KPI telemetry, interactive action controls, structured item rows with swipe/expand states, a modal confirmation dialog, toast status feedback, and a compact settings tab."
        }
        return "$clean. $domainAdditions"
    }

    fun generate(
        userPrompt: String,
        primaryStyle: DesignPreset,
        secondaryStyle: DesignPreset?,
        selectedAnimations: List<AnimationPreset>,
        variantSeed: Int
    ): FullGenerationResponse {
        val domain = inferDomain(userPrompt, variantSeed)
        val html = buildInteractiveHtml(
            domain = domain,
            primary = primaryStyle,
            secondary = secondaryStyle,
            animations = selectedAnimations,
            variantSeed = variantSeed
        )
        val masterPrompt = compileMasterPrompt(
            userPrompt = userPrompt,
            primaryStyle = primaryStyle,
            secondaryStyle = secondaryStyle,
            selectedAnimations = selectedAnimations,
            overrides = emptyList()
        )
        return FullGenerationResponse(mockupHtml = html, masterPrompt = masterPrompt)
    }

    fun compileMasterPrompt(
        userPrompt: String,
        primaryStyle: DesignPreset,
        secondaryStyle: DesignPreset?,
        selectedAnimations: List<AnimationPreset>,
        overrides: List<ElementOverride>
    ): String {
        val effectiveAccent = secondaryStyle?.accentHex ?: primaryStyle.accentHex
        val effectiveSecondaryAccent = secondaryStyle?.secondaryAccentHex ?: primaryStyle.secondaryAccentHex
        val effectiveRadius = if (secondaryStyle != null) (primaryStyle.radiusPx + secondaryStyle.radiusPx) / 2 else primaryStyle.radiusPx
        val styleTitle = if (secondaryStyle != null) {
            "${primaryStyle.name} × ${secondaryStyle.name} (Hybrid Blend)"
        } else {
            primaryStyle.name
        }

        val sb = StringBuilder()
        sb.appendLine("# PRODUCTION UI/UX & MOTION ENGINEERING SPECIFICATION")
        sb.appendLine()
        sb.appendLine("## 1. PRODUCT CONCEPT & ARCHITECTURE")
        sb.appendLine("- **App Concept:** ${userPrompt.trim().ifEmpty { "Interactive mobile utility application" }}")
        sb.appendLine("- **Navigation Model:** 3-tab mobile shell (Primary Dashboard, Activity/Catalog Feed, Controls & Settings) + Floating Action trigger + Modal Confirmation Dialog + Dynamic Toast Overlay.")
        sb.appendLine("- **Viewport Target:** Mobile Portrait (390x844 logical px, safe-area inset aware, 60/120fps GPU-composited transforms).")
        sb.appendLine()
        sb.appendLine("## 2. DESIGN SYSTEM & EXACT TOKENS")
        sb.appendLine("- **Active Visual System:** $styleTitle")
        sb.appendLine("- **Canvas Background:** `${primaryStyle.bgHex}`")
        sb.appendLine("- **Elevated Surface:** `${primaryStyle.surfaceHex}`")
        sb.appendLine("- **Secondary Surface / Control Well:** `${primaryStyle.surfaceAltHex}`")
        sb.appendLine("- **Primary Accent:** `$effectiveAccent`")
        sb.appendLine("- **Secondary / Active Highlight Accent:** `$effectiveSecondaryAccent`")
        sb.appendLine("- **Primary Typography Color:** `${primaryStyle.textPrimaryHex}`")
        sb.appendLine("- **Secondary Typography Color:** `${primaryStyle.textSecondaryHex}`")
        sb.appendLine("- **Border Treatment:** `${primaryStyle.borderSpec}`")
        sb.appendLine("- **Elevation & Shadow Spec:** `${primaryStyle.shadowSpec}`")
        sb.appendLine("- **Container Corner Radius:** `${effectiveRadius}px` | **Button Radius:** `${primaryStyle.buttonRadiusPx}px`")
        sb.appendLine("- **Heading Font Stack:** `${primaryStyle.headingFontStack}`")
        sb.appendLine("- **Body Font Stack:** `${primaryStyle.fontStack}`")
        sb.appendLine()
        sb.appendLine("### Visual Language Rules")
        primaryStyle.keyCharacteristics.forEach { rule ->
            sb.appendLine("- $rule")
        }
        if (secondaryStyle != null) {
            sb.appendLine("- **Secondary Blend Influence (${secondaryStyle.name}):** ${secondaryStyle.tagline}; adopt accent palette (`${secondaryStyle.accentHex}` / `${secondaryStyle.secondaryAccentHex}`) and blended corner curvature (`${effectiveRadius}px`).")
        }
        sb.appendLine()
        sb.appendLine("## 3. MOTION & MICRO-INTERACTION MATRIX (${selectedAnimations.size} Active)")
        val grouped = selectedAnimations.groupBy { it.category }
        grouped.forEach { (category, anims) ->
            sb.appendLine("### ${category.title}")
            anims.forEach { anim ->
                sb.appendLine("- **${anim.name}** — `${anim.durationMs}ms` | `${anim.easingSpec}`")
                sb.appendLine("  - Implementation: ${anim.cssDirective} (${anim.summary})")
            }
        }
        sb.appendLine()
        sb.appendLine("## 4. COMPONENT-LEVEL ENGINEERING REQUIREMENTS")
        sb.appendLine("- Use hardware-accelerated `transform` and `opacity` properties exclusively for 60/120fps animations; avoid layout thrashing (`top`/`left`/`width` animations).")
        sb.appendLine("- Maintain minimum 44x44px touch targets on all buttons, list actions, and bottom navigation items.")
        sb.appendLine("- Implement accessible contrast (>= 4.5:1 for body text) and crisp focus/pressed states across all interactive controls.")
        sb.appendLine("- Support interactive overlay triggers: confirmation dialog with backdrop blur scrim, floating toast notification, stateful button confirmation morph, and skeleton shimmer loading toggle.")

        if (overrides.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("## 5. CUSTOM ELEMENT-LEVEL OVERRIDES (LIVE INSPECTOR PATCHES)")
            overrides.forEachIndexed { idx, ov ->
                sb.appendLine("${idx + 1}. **[${ov.elementType.uppercase()}] \"${ov.elementLabel}\"** (`#${ov.morphicId}`)")
                sb.appendLine("   - **Requested Change:** ${ov.instruction}")
                sb.appendLine("   - **Applied Spec:** ${ov.promptDelta}")
            }
        }

        return sb.toString().trimEnd()
    }

    fun patchElementOffline(
        element: InspectedElement,
        instruction: String
    ): ElementPatchResponse {
        val lower = instruction.lowercase()
        val id = element.morphicId
        val sel = "[data-morphic-id=\"$id\"]"
        val cssRules = StringBuilder()
        val jsLines = StringBuilder()
        val specNotes = mutableListOf<String>()
        var patchedHtml = element.outerHtml

        val quoteRegex = Regex("(?:text|label|rename|title|say|to)\\s+[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
        quoteRegex.find(instruction)?.groupValues?.getOrNull(1)?.let { newLabel ->
            val innerTextRegex = Regex(">([^<>]{1,60})<")
            if (innerTextRegex.containsMatchIn(patchedHtml)) {
                patchedHtml = patchedHtml.replaceFirst(innerTextRegex, ">$newLabel<")
                specNotes.add("Updated element label text to \"$newLabel\"")
            }
        }

        val glowColor = when {
            lower.containsAny("cyan", "teal", "aqua") -> "#22D3EE"
            lower.containsAny("pink", "magenta", "rose") -> "#F472B6"
            lower.containsAny("green", "emerald", "mint") -> "#34D399"
            lower.containsAny("amber", "gold", "yellow", "orange") -> "#F6AD55"
            lower.containsAny("red", "crimson", "danger") -> "#F87171"
            lower.containsAny("purple", "iris", "violet") -> "#7C6BFF"
            else -> "#4FD1C5"
        }

        if (lower.containsAny("glow", "neon", "bloom", "aura", "shadow")) {
            cssRules.appendLine("$sel { box-shadow: 0 0 22px ${glowColor}99, 0 0 6px ${glowColor}CC !important; border-color: $glowColor !important; transition: all 240ms cubic-bezier(0.22,1,0.36,1) !important; }")
            cssRules.appendLine("$sel:active { box-shadow: 0 0 34px ${glowColor}EE, inset 0 0 12px ${glowColor}66 !important; }")
            specNotes.add("Applied luminous $glowColor outer glow (`0 0 22px`) with intensified active press bloom")
        }

        if (lower.containsAny("bounce", "elastic", "spring", "squish", "rubber")) {
            val animName = "morphicElastic_${id.replace("-", "_")}"
            cssRules.appendLine("@keyframes $animName { 0%{transform:scale(1)} 30%{transform:scale(0.86, 1.10)} 60%{transform:scale(1.08, 0.94)} 82%{transform:scale(0.98, 1.02)} 100%{transform:scale(1)} }")
            cssRules.appendLine("$sel { transition: transform 320ms cubic-bezier(0.34, 1.56, 0.64, 1) !important; }")
            cssRules.appendLine("$sel.morphic-anim-bounce { animation: $animName 520ms cubic-bezier(0.34, 1.56, 0.64, 1) !important; }")
            jsLines.appendLine("if(el){ el.classList.remove('morphic-anim-bounce'); void el.offsetWidth; el.classList.add('morphic-anim-bounce'); el.addEventListener('click', function(){ el.classList.remove('morphic-anim-bounce'); void el.offsetWidth; el.classList.add('morphic-anim-bounce'); }); }")
            specNotes.add("Bound elastic spring squish-and-rebound physics (`520ms`, `cubic-bezier(0.34, 1.56, 0.64, 1)`) on interaction")
        }

        if (lower.containsAny("slide", "bottom", "overshoot", "rise", "up")) {
            val animName = "morphicSlideUp_${id.replace("-", "_")}"
            cssRules.appendLine("@keyframes $animName { 0%{opacity:0;transform:translateY(48px) scale(0.95)} 70%{opacity:1;transform:translateY(-6px) scale(1.01)} 100%{opacity:1;transform:translateY(0) scale(1)} }")
            cssRules.appendLine("$sel { animation: $animName 440ms cubic-bezier(0.22, 1.24, 0.36, 1) both !important; }")
            specNotes.add("Applied bottom-up slide entrance with rubber-band overshoot (`440ms`, `translateY(48px -> -6px -> 0)`)")
        }

        if (lower.containsAny("shake", "wiggle", "vibrate", "error")) {
            val animName = "morphicShake_${id.replace("-", "_")}"
            cssRules.appendLine("@keyframes $animName { 0%,100%{transform:translateX(0)} 20%{transform:translateX(-8px)} 40%{transform:translateX(8px)} 60%{transform:translateX(-5px)} 80%{transform:translateX(5px)} }")
            cssRules.appendLine("$sel { animation: $animName 400ms cubic-bezier(0.36,0.07,0.19,0.97) !important; border-color: #F87171 !important; }")
            specNotes.add("Added damped horizontal error shake (`400ms`, ±8px oscillation)")
        }

        if (lower.containsAny("pulse", "breathe", "heartbeat", "live")) {
            val animName = "morphicPulse_${id.replace("-", "_")}"
            cssRules.appendLine("@keyframes $animName { 0%,100%{transform:scale(1);filter:brightness(1)} 50%{transform:scale(1.035);filter:brightness(1.16)} }")
            cssRules.appendLine("$sel { animation: $animName 1800ms ease-in-out infinite !important; }")
            specNotes.add("Enabled continuous breathing pulse (`1800ms ease-in-out infinite`, scale 1.0 -> 1.035)")
        }

        if (lower.containsAny("glass", "frost", "blur", "transparent")) {
            cssRules.appendLine("$sel { background: rgba(255,255,255,0.14) !important; backdrop-filter: blur(18px) !important; -webkit-backdrop-filter: blur(18px) !important; border: 1px solid rgba(255,255,255,0.28) !important; }")
            specNotes.add("Converted surface to frosted glass (`rgba(255,255,255,0.14)`, `backdrop-filter: blur(18px)`, specular border)")
        }

        if (lower.containsAny("pill", "round", "circle")) {
            cssRules.appendLine("$sel { border-radius: 999px !important; }")
            specNotes.add("Set full pill geometry (`border-radius: 999px`)")
        }

        if (lower.containsAny("gradient", "iris", "cyber", "vibrant")) {
            cssRules.appendLine("$sel { background: linear-gradient(135deg, #7C6BFF, #4FD1C5) !important; color: #0B0D12 !important; border: none !important; font-weight: 700 !important; }")
            specNotes.add("Applied Electric Iris -> Mint Teal linear gradient (`135deg`, `#7C6BFF` to `#4FD1C5`)")
        }

        if (lower.containsAny("bigger", "larger", "bold", "prominent", "scale")) {
            cssRules.appendLine("$sel { transform: scale(1.05); font-weight: 800 !important; padding: 14px 20px !important; }")
            specNotes.add("Increased visual prominence (scale 1.05, 800 weight, expanded padding)")
        }

        if (specNotes.isEmpty()) {
            val animName = "morphicCustom_${id.replace("-", "_")}"
            cssRules.appendLine("@keyframes $animName { 0%{transform:scale(0.95);opacity:0.85} 65%{transform:scale(1.04);opacity:1} 100%{transform:scale(1)} }")
            cssRules.appendLine("$sel { animation: $animName 380ms cubic-bezier(0.34,1.56,0.64,1) !important; border: 1.5px solid $glowColor !important; box-shadow: 0 8px 24px ${glowColor}44 !important; }")
            specNotes.add("Applied custom spring accent styling (`$glowColor` highlight ring + `380ms` spring settle) matching: $instruction")
        }

        return ElementPatchResponse(
            patchedElementHtml = patchedHtml,
            updatedCss = cssRules.toString(),
            updatedJs = jsLines.toString(),
            promptDelta = specNotes.joinToString("; ")
        )
    }

    private fun inferDomain(prompt: String, variantSeed: Int): DomainSpec {
        val lower = prompt.lowercase()
        val alt = variantSeed % 2 == 0
        return when {
            lower.containsAny("crypto", "coin", "btc", "eth", "wallet", "defi", "swap", "portfolio", "trade") -> DomainSpec(
                appName = if (alt) "VORTEX DEX" else "ORBIT VAULT",
                badgeText = "LIVE MAINNET",
                heroLabel = "TOTAL PORTFOLIO",
                heroValue = if (alt) "$84,219.40" else "$42,890.55",
                heroNumeric = if (alt) 84219.40 else 42890.55,
                heroPrefix = "$",
                heroSuffix = "",
                heroDelta = "+6.84% (24H)",
                primaryCta = "Quick Swap",
                secondaryCta = "Price Alert",
                tabNames = listOf("Vault", "Markets", "Alerts"),
                metrics = listOf("BTC" to "$96,420", "ETH" to "$3,680", "SOL" to "$218.40"),
                items = listOf(
                    Triple("Bitcoin (BTC)", "0.342 BTC • +4.2%", "$32,975"),
                    Triple("Ethereum (ETH)", "2.15 ETH • +2.9%", "$7,912"),
                    Triple("Solana (SOL)", "9.18 SOL • +8.6%", "$2,003")
                ),
                dialogTitle = "Confirm Instant Swap",
                dialogBody = "Swap 0.50 ETH → 1,838.40 USDC via Aggregator Route. Slippage tolerance 0.3%, est. network fee $0.42.",
                dialogConfirm = "Execute Swap",
                toastText = "Alert armed: BTC above $98,000",
                inputPlaceholder = "Token or alert price...",
                streamNote = "Liquidity optimal across 4 pools • gas 9 gwei"
            )
            lower.containsAny("fit", "workout", "gym", "run", "health", "calorie", "step", "sleep") -> DomainSpec(
                appName = if (alt) "PULSE LAB" else "KINETIC PRO",
                badgeText = "RECOVERY 92%",
                heroLabel = "ACTIVE ENERGY",
                heroValue = if (alt) "784 kcal" else "642 kcal",
                heroNumeric = if (alt) 784.0 else 642.0,
                heroPrefix = "",
                heroSuffix = " kcal",
                heroDelta = "+14% vs 7d avg",
                primaryCta = "Start Session",
                secondaryCta = "Log Set",
                tabNames = listOf("Today", "Workouts", "Body"),
                metrics = listOf("HRV" to "68 ms", "STEPS" to "9,420", "SLEEP" to "7h 48m"),
                items = listOf(
                    Triple("Upper Hypertrophy", "45 min • 6 exercises", "READY"),
                    Triple("Zone 2 Tempo Run", "6.2 km • 142 bpm", "DONE"),
                    Triple("Core & Mobility", "18 min • Guided", "NEXT")
                ),
                dialogTitle = "Begin Live Workout?",
                dialogBody = "Heart-rate telemetry and rest timer haptics will sync automatically for Upper Hypertrophy.",
                dialogConfirm = "Launch Timer",
                toastText = "Session synced • +120 readiness pts",
                inputPlaceholder = "Log exercise or weight...",
                streamNote = "Optimal training window detected for peak output"
            )
            lower.containsAny("shop", "store", "cart", "commerce", "product", "sneaker", "buy", "order") -> DomainSpec(
                appName = if (alt) "ATELIER DROP" else "KINETA SHOP",
                badgeText = "LIMITED DROP",
                heroLabel = "CART SUBTOTAL",
                heroValue = if (alt) "$318.00" else "$245.00",
                heroNumeric = if (alt) 318.0 else 245.0,
                heroPrefix = "$",
                heroSuffix = ".00",
                heroDelta = "Express Free",
                primaryCta = "Instant Checkout",
                secondaryCta = "Save Drop",
                tabNames = listOf("Drops", "Bag", "Orders"),
                metrics = listOf("ITEMS" to "3", "POINTS" to "1,420", "ETA" to "2 Days"),
                items = listOf(
                    Triple("Aero Runner V4", "Size US 10 • Obsidian", "$165"),
                    Triple("Tech Shell Jacket", "Size M • Slate Matte", "$120"),
                    Triple("Merino Crew Pack", "3-Pack • Charcoal", "$33")
                ),
                dialogTitle = "Express Order Summary",
                dialogBody = "Ship 3 items to Primary Address via Next-Day Courier. Tokenized card ending 4092.",
                dialogConfirm = "Pay Now",
                toastText = "Added to bag • Reserved for 10m",
                inputPlaceholder = "Search drops, SKU, size...",
                streamNote = "Low stock alert: 4 units left in size US 10"
            )
            lower.containsAny("music", "audio", "podcast", "player", "song", "beat", "radio") -> DomainSpec(
                appName = if (alt) "SONIC DECK" else "WAVELENGTH",
                badgeText = "LOSSLESS 24-BIT",
                heroLabel = "NOW PLAYING",
                heroValue = "128 BPM",
                heroNumeric = 128.0,
                heroPrefix = "",
                heroSuffix = " BPM",
                heroDelta = "Spatial Audio ON",
                primaryCta = "Play Mix",
                secondaryCta = "EQ Studio",
                tabNames = listOf("Deck", "Queue", "Audio"),
                metrics = listOf("BITRATE" to "1411k", "QUEUE" to "14", "KEY" to "F# Min"),
                items = listOf(
                    Triple("Midnight Telemetry", "Kiasmos • 04:18", "PLAYING"),
                    Triple("Obsidian Horizon", "Rival Consoles • 05:02", "NEXT"),
                    Triple("Glass Resonance", "Nils Frahm • 03:49", "03")
                ),
                dialogTitle = "Spatial Equalizer Preset",
                dialogBody = "Switch DSP chain to Studio Reference with sub-bass +2.5dB shelf and crisp 12kHz air boost.",
                dialogConfirm = "Apply DSP",
                toastText = "Added next in playback queue",
                inputPlaceholder = "Filter tracks, BPM, mood...",
                streamNote = "DAC locked at 96kHz • Zero buffer dropouts"
            )
            lower.containsAny("travel", "flight", "hotel", "trip", "map", "booking", "ride") -> DomainSpec(
                appName = if (alt) "AERO PASS" else "NOMAD GRID",
                badgeText = "GATE B14 • ON TIME",
                heroLabel = "DEPARTURE IN",
                heroValue = "42 min",
                heroNumeric = 42.0,
                heroPrefix = "",
                heroSuffix = " min",
                heroDelta = "Tokyo HND → SFO",
                primaryCta = "Boarding Pass",
                secondaryCta = "Track Bag",
                tabNames = listOf("Trip", "Explore", "Passes"),
                metrics = listOf("SEAT" to "14A", "ZONE" to "01", "TERM" to "T3"),
                items = listOf(
                    Triple("NH 008 • Boarding", "Gate B14 • 19:20 JST", "ON TIME"),
                    Triple("Shibuya Loft Check-In", "Confirmed • 4 Nights", "PAID"),
                    Triple("Narita Express Pass", "Car 06 • Seat 4D", "ACTIVE")
                ),
                dialogTitle = "Mobile Boarding Pass",
                dialogBody = "Passenger verified • Priority Lane unlocked. Brightness boosted automatically for gate scanner.",
                dialogConfirm = "Add to Wallet",
                toastText = "Gate B14 boarding starts in 12m",
                inputPlaceholder = "Search flights, lounges...",
                streamNote = "Fast-track security wait time: 4 minutes"
            )
            else -> {
                val words = prompt.trim()
                    .replace(Regex("[^A-Za-z0-9 ]"), " ")
                    .split(Regex("\\s+"))
                    .filter { it.length > 2 && it.lowercase() !in setOf("the", "and", "with", "for", "app", "that", "from", "make", "build", "create") }
                val titleWord = words.firstOrNull()?.uppercase() ?: "MORPHIC"
                val secondWord = words.getOrNull(1)?.uppercase() ?: "FLOW"
                DomainSpec(
                    appName = "$titleWord $secondWord".take(16),
                    badgeText = "LIVE WORKSPACE",
                    heroLabel = "ACTIVE SCORE",
                    heroValue = if (alt) "94.6%" else "88.4%",
                    heroNumeric = if (alt) 94.6 else 88.4,
                    heroPrefix = "",
                    heroSuffix = "%",
                    heroDelta = "+12.4% this week",
                    primaryCta = "New Action",
                    secondaryCta = "Inspect",
                    tabNames = listOf("Overview", "Activity", "Config"),
                    metrics = listOf("TASKS" to "18", "STREAK" to "12d", "SYNC" to "14ms"),
                    items = listOf(
                        Triple(words.take(2).joinToString(" ").ifBlank { "Primary Module" }.replaceFirstChar { it.uppercase() }, "Active pipeline • Priority High", "LIVE"),
                        Triple("Automated Workflow", "Triggered 8m ago • 0 errors", "OK"),
                        Triple("Realtime Analytics", "Streaming telemetry enabled", "99.9%")
                    ),
                    dialogTitle = "Confirm Operation",
                    dialogBody = "Apply live configuration changes and broadcast real-time state across active workspace nodes.",
                    dialogConfirm = "Confirm",
                    toastText = "Action completed cleanly",
                    inputPlaceholder = "Command or filter items...",
                    streamNote = "Engine synchronized • All subsystems nominal"
                )
            }
        }
    }

    private fun buildInteractiveHtml(
        domain: DomainSpec,
        primary: DesignPreset,
        secondary: DesignPreset?,
        animations: List<AnimationPreset>,
        variantSeed: Int
    ): String {
        val animIds = animations.map { it.id }.toSet()
        val accent = secondary?.accentHex ?: primary.accentHex
        val accent2 = secondary?.secondaryAccentHex ?: primary.secondaryAccentHex
        val radius = if (secondary != null) (primary.radiusPx + secondary.radiusPx) / 2 else primary.radiusPx
        val btnRadius = if (secondary != null) (primary.buttonRadiusPx + secondary.buttonRadiusPx) / 2 else primary.buttonRadiusPx
        val onAccent = if (primary.id in setOf("neo_brutalism", "dark_oled", "retro_y2k_pixel", "spatial_hud")) "#09090B" else "#FFFFFF"

        val specialStyleCss = buildPresetSpecificCss(primary, accent, accent2)
        val extraLayoutClass = if (primary.id == "bento_grid" || variantSeed % 2 == 0) "bento-mode" else "stack-mode"
        val hasStagger = "launch_stagger" in animIds
        val hasContainerLaunch = "launch_container" in animIds
        val hasElastic = "btn_elastic_squish" in animIds
        val hasRipple = "btn_ink_ripple" in animIds
        val hasPillMorph = "btn_pill_morph" in animIds
        val hasOdometer = "txt_odometer" in animIds
        val hasTypewriter = "txt_typewriter" in animIds
        val hasBottomSheet = "ovl_bottom_sheet" in animIds || "nav_modal_scale" in animIds
        val hasModalScale = "nav_modal_scale" in animIds
        val hasErrorShake = "ovl_error_shake" in animIds

        val metricsHtml = domain.metrics.mapIndexed { idx, (k, v) ->
            "<div class=\"metric-tile\" data-morphic-id=\"kpi-$idx\" data-morphic-type=\"card\" data-morphic-label=\"$k Metric\"><span class=\"metric-k\">$k</span><span class=\"metric-v\">$v</span></div>"
        }.joinToString("\n")

        val itemsHtml = domain.items.mapIndexed { idx, (title, sub, value) ->
            val safeTitle = title.replace("'", "\\'")
            "<div class=\"row-item stagger-item\" style=\"animation-delay:${175 + idx * 35}ms\" onclick=\"openModalWith('$safeTitle')\" data-morphic-id=\"item-row-$idx\" data-morphic-type=\"card\" data-morphic-label=\"$title\"><div><div class=\"row-title\">$title</div><div class=\"row-sub\">$sub</div></div><div class=\"row-val\">$value</div></div>"
        }.joinToString("\n")

        val feedHtml = domain.items.mapIndexed { idx, (title, sub, value) ->
            val safeTitle = title.replace("'", "\\'")
            "<div class=\"card\" onclick=\"showToast('$safeTitle verified')\" data-morphic-id=\"feed-card-$idx\" data-morphic-type=\"card\" data-morphic-label=\"Feed: $title\"><div style=\"display:flex;justify-content:space-between;align-items:center;\"><strong style=\"font-size:14px;\">$title</strong><span class=\"delta-badge\">$value</span></div><div style=\"font-size:12px;color:var(--text-dim);margin-top:6px;\">$sub • Tap to trigger live feedback</div></div>"
        }.joinToString("\n")

        val navHtml = domain.tabNames.mapIndexed { idx, name ->
            val activeCls = if (idx == 0) "active" else ""
            "<button class=\"nav-btn $activeCls\" onclick=\"switchTab($idx, this)\" data-morphic-id=\"nav-tab-$idx\" data-morphic-type=\"button\" data-morphic-label=\"Tab: $name\">$name</button>"
        }.joinToString("\n")

        val safeToast = domain.toastText.replace("'", "\\'")
        val safeStream = domain.streamNote.replace("'", "\\'")
        val safePrefix = domain.heroPrefix.replace("'", "\\'")
        val safeSuffix = domain.heroSuffix.replace("'", "\\'")
        val blendLabel = if (secondary != null) " + ${secondary.name}" else ""

        return """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
<title>${domain.appName}</title>
<style>
  :root {
    --bg: ${primary.bgHex};
    --surface: ${primary.surfaceHex};
    --surface-alt: ${primary.surfaceAltHex};
    --accent: $accent;
    --accent-2: $accent2;
    --text: ${primary.textPrimaryHex};
    --text-dim: ${primary.textSecondaryHex};
    --on-accent: $onAccent;
    --border: ${primary.borderSpec};
    --shadow: ${primary.shadowSpec};
    --radius: ${radius}px;
    --btn-radius: ${btnRadius}px;
    --font-body: ${primary.fontStack};
    --font-head: ${primary.headingFontStack};
  }

  * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
  html, body {
    margin: 0; padding: 0;
    width: 100%; min-height: 100vh;
    background: var(--bg);
    color: var(--text);
    font-family: var(--font-body);
    overflow-x: hidden;
  }

  .backdrop-fx {
    position: fixed; inset: 0; pointer-events: none; z-index: 0; overflow: hidden;
  }

  .app-shell {
    position: relative; z-index: 1;
    min-height: 100vh;
    padding: 14px 16px 96px;
    display: flex; flex-direction: column; gap: 14px;
    transition: transform 340ms cubic-bezier(0.22,1,0.36,1), filter 340ms ease, border-radius 340ms ease;
  }
  .app-shell.scaled-back {
    transform: scale(0.93);
    filter: brightness(0.72);
    border-radius: 26px;
  }

  @keyframes launchExpand {
    0% { opacity: 0; transform: scale(0.86); border-radius: 42px; }
    100% { opacity: 1; transform: scale(1); border-radius: 0; }
  }
  @keyframes staggerIn {
    0% { opacity: 0; transform: translateY(18px); }
    100% { opacity: 1; transform: translateY(0); }
  }
  @keyframes shimmerSweep {
    0% { background-position: -200% 0; }
    100% { background-position: 200% 0; }
  }
  @keyframes morphSpin {
    0% { border-radius: 50%; transform: rotate(0deg) scale(1); }
    50% { border-radius: 22%; transform: rotate(180deg) scale(1.12); }
    100% { border-radius: 50%; transform: rotate(360deg) scale(1); }
  }
  @keyframes errShake {
    0%,100% { transform: translateX(0); }
    20% { transform: translateX(-8px); }
    40% { transform: translateX(8px); }
    60% { transform: translateX(-5px); }
    80% { transform: translateX(5px); }
  }

  .launch-root {
    ${if (hasContainerLaunch) "animation: launchExpand 420ms cubic-bezier(0.22,1,0.36,1) both;" else ""}
  }

  .stagger-item {
    ${if (hasStagger) "animation: staggerIn 380ms cubic-bezier(0.22,1,0.36,1) both;" else ""}
  }

  .app-header {
    display: flex; align-items: center; justify-content: space-between;
    padding: 4px 2px;
    position: sticky; top: 0; z-index: 20;
  }
  .brand-row { display: flex; align-items: center; gap: 10px; }
  .brand-mark {
    width: 34px; height: 34px; border-radius: 10px;
    background: var(--accent); color: var(--on-accent);
    display: flex; align-items: center; justify-content: center;
    font-weight: 800; font-family: var(--font-head); font-size: 14px;
    box-shadow: var(--shadow); border: var(--border);
  }
  .brand-title {
    font-family: var(--font-head); font-size: 16px; font-weight: 800;
    letter-spacing: -0.3px; margin: 0;
  }
  .status-pill {
    font-size: 10px; font-weight: 700; letter-spacing: 0.6px;
    padding: 5px 10px; border-radius: 999px;
    background: var(--surface-alt); color: var(--accent-2);
    border: var(--border);
  }

  .card {
    background: var(--surface);
    border: var(--border);
    border-radius: var(--radius);
    box-shadow: var(--shadow);
    padding: 16px;
    position: relative;
    overflow: hidden;
    transition: transform 240ms cubic-bezier(0.34,1.56,0.64,1), box-shadow 240ms ease;
  }

  .hero-label {
    font-size: 11px; font-weight: 700; letter-spacing: 0.9px;
    color: var(--text-dim); text-transform: uppercase;
  }
  .hero-value {
    font-family: var(--font-head); font-size: 32px; font-weight: 800;
    letter-spacing: -1px; margin: 6px 0 8px;
    font-variant-numeric: tabular-nums;
  }
  .hero-meta {
    display: flex; align-items: center; justify-content: space-between; gap: 8px;
  }
  .delta-badge {
    display: inline-flex; align-items: center; gap: 4px;
    padding: 4px 10px; border-radius: 999px;
    background: color-mix(in srgb, var(--accent-2) 18%, transparent);
    color: var(--accent-2); font-size: 11px; font-weight: 700;
  }
  .stream-line {
    margin-top: 10px; font-size: 11px; color: var(--text-dim);
    font-family: 'JetBrains Mono', monospace; min-height: 15px;
  }

  .gauge-track {
    margin-top: 12px; height: 7px; width: 100%;
    background: var(--surface-alt); border-radius: 999px; overflow: hidden;
  }
  .gauge-fill {
    height: 100%; width: 76%;
    background: linear-gradient(90deg, var(--accent), var(--accent-2));
    border-radius: 999px;
    transition: width 750ms cubic-bezier(0.34,1.4,0.64,1);
  }

  .cta-row {
    display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 14px;
  }
  .btn {
    position: relative; overflow: hidden;
    border-radius: var(--btn-radius);
    padding: 12px 14px;
    font-family: var(--font-body); font-size: 13px; font-weight: 700;
    cursor: pointer; border: var(--border);
    display: inline-flex; align-items: center; justify-content: center; gap: 8px;
    transition: transform 240ms cubic-bezier(0.34,1.56,0.64,1), box-shadow 200ms ease, background 200ms ease;
    user-select: none;
  }
  .btn-primary {
    background: var(--accent); color: var(--on-accent);
    box-shadow: var(--shadow);
  }
  .btn-secondary {
    background: var(--surface-alt); color: var(--text);
  }
  .btn:active {
    transform: ${if (hasElastic) "scale(0.92)" else "scale(0.96)"};
  }
  .btn.morph-done {
    background: var(--accent-2) !important;
    color: #061A17 !important;
  }

  .ripple-dot {
    position: absolute; border-radius: 50%;
    background: rgba(255,255,255,0.42);
    transform: scale(0); pointer-events: none;
    animation: rippleWave 440ms cubic-bezier(0.2,0,0,1) forwards;
  }
  @keyframes rippleWave {
    to { transform: scale(4.2); opacity: 0; }
  }

  .metrics-grid {
    display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px;
  }
  .bento-mode .metrics-grid {
    grid-template-columns: 1.25fr 1fr 1fr;
  }
  .metric-tile {
    background: var(--surface);
    border: var(--border);
    border-radius: var(--radius);
    box-shadow: var(--shadow);
    padding: 12px 10px;
    display: flex; flex-direction: column; gap: 4px;
  }
  .metric-k { font-size: 10px; font-weight: 700; color: var(--text-dim); letter-spacing: 0.6px; }
  .metric-v { font-family: var(--font-head); font-size: 15px; font-weight: 800; }

  .input-wrap {
    position: relative;
    background: var(--surface-alt);
    border: var(--border);
    border-radius: calc(var(--radius) * 0.72);
    padding: 16px 12px 8px;
  }
  .input-wrap input {
    width: 100%; background: transparent; border: none; outline: none;
    color: var(--text); font-family: var(--font-body); font-size: 13px; font-weight: 600;
  }
  .floating-lbl {
    position: absolute; left: 12px; top: 13px;
    font-size: 12px; color: var(--text-dim); pointer-events: none;
    transition: all 220ms cubic-bezier(0.22,1,0.36,1);
  }
  .input-wrap input:focus + .floating-lbl,
  .input-wrap input:not(:placeholder-shown) + .floating-lbl {
    top: 4px; font-size: 9px; color: var(--accent); font-weight: 700;
  }

  .section-hdr {
    display: flex; align-items: center; justify-content: space-between;
    font-size: 11px; font-weight: 700; letter-spacing: 0.8px;
    color: var(--text-dim); text-transform: uppercase; padding: 2px 2px;
  }

  .item-list { display: flex; flex-direction: column; gap: 10px; }
  .row-item {
    background: var(--surface);
    border: var(--border);
    border-radius: var(--radius);
    box-shadow: var(--shadow);
    padding: 13px 14px;
    display: flex; align-items: center; justify-content: space-between; gap: 10px;
    cursor: pointer;
    transition: transform 240ms cubic-bezier(0.22,1,0.36,1);
  }
  .row-item:active { transform: scale(0.98); }
  .row-title { font-size: 13px; font-weight: 700; }
  .row-sub { font-size: 11px; color: var(--text-dim); margin-top: 2px; }
  .row-val {
    font-family: var(--font-head); font-size: 13px; font-weight: 800;
    color: var(--accent);
  }

  .tab-panel { display: none; flex-direction: column; gap: 12px; }
  .tab-panel.active {
    display: flex;
    animation: tabSlideIn 280ms cubic-bezier(0.25,0.9,0.3,1);
  }
  @keyframes tabSlideIn {
    from { opacity: 0; transform: translateX(18px); }
    to { opacity: 1; transform: translateX(0); }
  }

  .accordion-body {
    max-height: 0; overflow: hidden; opacity: 0;
    transition: max-height 300ms cubic-bezier(0.25,0.9,0.3,1), opacity 220ms ease;
    font-size: 12px; color: var(--text-dim);
  }
  .accordion-card.expanded .accordion-body {
    max-height: 120px; opacity: 1; margin-top: 10px;
  }

  .toggle-track {
    width: 46px; height: 26px; border-radius: 999px;
    background: var(--surface-alt); border: var(--border);
    position: relative; cursor: pointer; transition: background 260ms ease;
  }
  .toggle-track.on { background: var(--accent); }
  .toggle-thumb {
    position: absolute; top: 2px; left: 2px;
    width: 20px; height: 20px; border-radius: 999px;
    background: #FFFFFF;
    transition: transform 280ms cubic-bezier(0.34,1.56,0.64,1);
  }
  .toggle-track.on .toggle-thumb { transform: translateX(20px); }

  .bottom-nav {
    position: fixed; left: 14px; right: 14px; bottom: 14px; z-index: 40;
    background: var(--surface);
    border: var(--border);
    border-radius: calc(var(--radius) + 4px);
    box-shadow: var(--shadow);
    display: grid; grid-template-columns: repeat(3, 1fr);
    padding: 6px; gap: 4px;
  }
  .nav-btn {
    border: none; background: transparent; color: var(--text-dim);
    padding: 9px 6px; border-radius: calc(var(--radius) - 2px);
    font-family: var(--font-body); font-size: 11px; font-weight: 700;
    cursor: pointer; transition: all 240ms cubic-bezier(0.22,1,0.36,1);
  }
  .nav-btn.active {
    background: var(--accent); color: var(--on-accent);
  }

  .fab-btn {
    position: fixed; right: 18px; bottom: 80px; z-index: 38;
    width: 48px; height: 48px; border-radius: 999px;
    background: var(--accent); color: var(--on-accent);
    border: var(--border); box-shadow: var(--shadow);
    font-size: 22px; font-weight: 700; cursor: pointer;
    display: flex; align-items: center; justify-content: center;
    transition: transform 300ms cubic-bezier(0.34,1.56,0.64,1);
  }
  .fab-btn.open { transform: rotate(45deg); }

  .dialog-backdrop {
    position: fixed; inset: 0; z-index: 80;
    background: rgba(5, 7, 12, 0.62);
    backdrop-filter: blur(8px);
    display: flex; align-items: ${if (hasBottomSheet) "flex-end" else "center"};
    justify-content: center;
    padding: 16px;
    opacity: 0; pointer-events: none;
    transition: opacity 260ms ease;
  }
  .dialog-backdrop.open { opacity: 1; pointer-events: auto; }
  .dialog-card {
    width: 100%; max-width: 360px;
    background: var(--surface);
    border: var(--border);
    border-radius: var(--radius);
    box-shadow: 0 24px 54px rgba(0,0,0,0.55);
    padding: 20px;
    transform: ${if (hasBottomSheet) "translateY(80px)" else "scale(0.88)"};
    transition: transform 340ms cubic-bezier(0.34,1.42,0.64,1);
  }
  .dialog-backdrop.open .dialog-card {
    transform: translateY(0) scale(1);
  }
  .dialog-title { font-family: var(--font-head); font-size: 17px; font-weight: 800; margin: 0 0 8px; }
  .dialog-body { font-size: 13px; color: var(--text-dim); line-height: 1.5; margin: 0 0 16px; }

  .toast {
    position: fixed; top: 14px; left: 16px; right: 16px; z-index: 95;
    background: var(--surface);
    border: 1.5px solid var(--accent-2);
    color: var(--text);
    border-radius: 999px;
    padding: 11px 16px;
    font-size: 12px; font-weight: 700;
    box-shadow: 0 14px 32px rgba(0,0,0,0.45);
    display: flex; align-items: center; justify-content: space-between;
    transform: translateY(-130%); opacity: 0;
    transition: transform 320ms cubic-bezier(0.34,1.45,0.64,1), opacity 220ms ease;
  }
  .toast.show { transform: translateY(0); opacity: 1; }

  .shimmer-overlay {
    position: fixed; inset: 0; z-index: 70;
    background: var(--bg);
    padding: 22px 16px;
    display: none; flex-direction: column; gap: 14px;
  }
  .shimmer-overlay.active { display: flex; }
  .skel {
    border-radius: var(--radius);
    background: linear-gradient(110deg, var(--surface) 25%, var(--surface-alt) 50%, var(--surface) 75%);
    background-size: 220% 100%;
    animation: shimmerSweep 1200ms linear infinite;
  }
  .morph-loader {
    width: 34px; height: 34px; margin: 8px auto;
    background: linear-gradient(135deg, var(--accent), var(--accent-2));
    animation: morphSpin 900ms cubic-bezier(0.65,0,0.35,1) infinite;
  }
  .shake-now { animation: errShake 380ms cubic-bezier(0.36,0.07,0.19,0.97) !important; }

  $specialStyleCss
</style>
</head>
<body class="$extraLayoutClass">
  <div class="backdrop-fx"></div>

  <div class="toast" id="morphicToast" data-morphic-id="toast-banner" data-morphic-type="popup" data-morphic-label="Status Toast">
    <span id="toastMessage">${domain.toastText}</span>
    <span style="color:var(--accent-2)">✓</span>
  </div>

  <div class="shimmer-overlay" id="loadingOverlay">
    <div class="morph-loader"></div>
    <div class="skel" style="height:140px;"></div>
    <div style="display:grid;grid-template-columns:1fr 1fr 1fr;gap:10px;">
      <div class="skel" style="height:66px;"></div>
      <div class="skel" style="height:66px;"></div>
      <div class="skel" style="height:66px;"></div>
    </div>
    <div class="skel" style="height:68px;"></div>
    <div class="skel" style="height:68px;"></div>
  </div>

  <div class="app-shell launch-root" id="appShell">
    <header class="app-header stagger-item" style="animation-delay:0ms" data-morphic-id="top-header" data-morphic-type="header" data-morphic-label="${domain.appName} Header">
      <div class="brand-row">
        <div class="brand-mark" data-morphic-id="brand-icon" data-morphic-type="button" data-morphic-label="Brand Mark">${domain.appName.take(2)}</div>
        <h1 class="brand-title" data-morphic-id="app-title" data-morphic-type="text" data-morphic-label="${domain.appName}">${domain.appName}</h1>
      </div>
      <span class="status-pill" data-morphic-id="status-badge" data-morphic-type="text" data-morphic-label="${domain.badgeText}">${domain.badgeText}</span>
    </header>

    <main class="tab-panel active" id="panel-0">
      <section class="card stagger-item" style="animation-delay:35ms" data-morphic-id="hero-card" data-morphic-type="card" data-morphic-label="Hero Telemetry Card">
        <div class="hero-label" data-morphic-id="hero-label" data-morphic-type="text" data-morphic-label="${domain.heroLabel}">${domain.heroLabel}</div>
        <div class="hero-value" id="heroValue" data-morphic-id="hero-value" data-morphic-type="text" data-morphic-label="Primary Metric">${domain.heroValue}</div>
        <div class="hero-meta">
          <span class="delta-badge" data-morphic-id="delta-pill" data-morphic-type="text" data-morphic-label="${domain.heroDelta}">${domain.heroDelta}</span>
          <span style="font-size:11px;color:var(--text-dim);font-weight:600;">${primary.name}</span>
        </div>
        <div class="gauge-track" data-morphic-id="liquid-gauge" data-morphic-type="card" data-morphic-label="Progress Gauge">
          <div class="gauge-fill" id="gaugeFill"></div>
        </div>
        <div class="stream-line" id="streamLine" data-morphic-id="stream-note" data-morphic-type="text" data-morphic-label="Live Telemetry Note">${domain.streamNote}</div>
        <div class="cta-row">
          <button class="btn btn-primary" id="primaryCta" data-morphic-id="btn-primary-cta" data-morphic-type="button" data-morphic-label="${domain.primaryCta}">${domain.primaryCta}</button>
          <button class="btn btn-secondary" id="secondaryCta" data-morphic-id="btn-secondary-cta" data-morphic-type="button" data-morphic-label="${domain.secondaryCta}">${domain.secondaryCta}</button>
        </div>
      </section>

      <div class="metrics-grid stagger-item" style="animation-delay:70ms" data-morphic-id="metrics-strip" data-morphic-type="card" data-morphic-label="KPI Tile Strip">
        $metricsHtml
      </div>

      <div class="input-wrap stagger-item" style="animation-delay:105ms" data-morphic-id="quick-input-box" data-morphic-type="input" data-morphic-label="Quick Action Input">
        <input id="quickInput" type="text" placeholder=" " />
        <label class="floating-lbl">${domain.inputPlaceholder}</label>
      </div>

      <div class="section-hdr stagger-item" style="animation-delay:140ms">
        <span>LIVE ITEMS</span>
        <span>TAP ROW TO INSPECT</span>
      </div>

      <div class="item-list">
        $itemsHtml
      </div>
    </main>

    <main class="tab-panel" id="panel-1">
      <div class="section-hdr"><span>RECENT STREAM</span><span>REALTIME</span></div>
      $feedHtml
      <button class="btn btn-primary" onclick="triggerLoadingDemo()" data-morphic-id="btn-refresh-feed" data-morphic-type="button" data-morphic-label="Refresh Telemetry">Refresh Telemetry</button>
    </main>

    <main class="tab-panel" id="panel-2">
      <div class="section-hdr"><span>SYSTEM CONTROLS</span><span>LIVE</span></div>
      <div class="card" style="display:flex;align-items:center;justify-content:space-between;" data-morphic-id="setting-toggle-1" data-morphic-type="card" data-morphic-label="Live Alerts Toggle">
        <div>
          <div class="row-title">Instant Push Alerts</div>
          <div class="row-sub">Trigger toast &amp; haptic feedback</div>
        </div>
        <div class="toggle-track on" onclick="toggleSwitch(this, 'Push Alerts')" data-morphic-id="toggle-alerts" data-morphic-type="button" data-morphic-label="Push Alerts Switch">
          <div class="toggle-thumb"></div>
        </div>
      </div>

      <div class="card accordion-card" onclick="this.classList.toggle('expanded')" data-morphic-id="setting-accordion" data-morphic-type="card" data-morphic-label="Motion Engine Accordion">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <div class="row-title">Active Design &amp; Motion Tokens</div>
          <span style="color:var(--accent);font-weight:800;">▾</span>
        </div>
        <div class="accordion-body">
          Theme: ${primary.name}$blendLabel<br/>
          Radius: ${radius}px • Active Animations: ${animations.size}
        </div>
      </div>

      <button class="btn btn-secondary" onclick="triggerErrorShake(this)" data-morphic-id="btn-test-shake" data-morphic-type="button" data-morphic-label="Test Error Shake">Test Validation Shake</button>
    </main>
  </div>

  <button class="fab-btn" id="fabBtn" data-morphic-id="fab-action" data-morphic-type="button" data-morphic-label="Floating Action Button">+</button>

  <nav class="bottom-nav" data-morphic-id="bottom-navbar" data-morphic-type="navbar" data-morphic-label="Bottom Navigation Bar">
    $navHtml
  </nav>

  <div class="dialog-backdrop" id="dialogBackdrop" onclick="if(event.target===this) closeModal()">
    <div class="dialog-card" role="dialog" data-morphic-id="confirm-dialog" data-morphic-type="dialog" data-morphic-label="${domain.dialogTitle}">
      <h2 class="dialog-title" id="dialogTitle">${domain.dialogTitle}</h2>
      <p class="dialog-body" id="dialogBody">${domain.dialogBody}</p>
      <div class="cta-row">
        <button class="btn btn-secondary" onclick="closeModal()" data-morphic-id="dialog-cancel" data-morphic-type="button" data-morphic-label="Cancel">Cancel</button>
        <button class="btn btn-primary" onclick="confirmModal()" data-morphic-id="dialog-confirm" data-morphic-type="button" data-morphic-label="${domain.dialogConfirm}">${domain.dialogConfirm}</button>
      </div>
    </div>
  </div>

<script>
  function attachRipple(btn, e) {
    if (!${hasRipple}) return;
    var r = btn.getBoundingClientRect();
    var dot = document.createElement('span');
    dot.className = 'ripple-dot';
    var sz = Math.max(r.width, r.height);
    dot.style.width = dot.style.height = sz + 'px';
    dot.style.left = (e.clientX - r.left - sz / 2) + 'px';
    dot.style.top = (e.clientY - r.top - sz / 2) + 'px';
    btn.appendChild(dot);
    setTimeout(function() { dot.remove(); }, 460);
  }

  document.querySelectorAll('.btn').forEach(function(b) {
    b.addEventListener('click', function(e) { attachRipple(b, e); });
  });

  function switchTab(idx, btn) {
    document.querySelectorAll('.tab-panel').forEach(function(p, i) {
      p.classList.toggle('active', i === idx);
    });
    document.querySelectorAll('.nav-btn').forEach(function(n) { n.classList.remove('active'); });
    if (btn) btn.classList.add('active');
  }

  function openModal() {
    document.getElementById('dialogBackdrop').classList.add('open');
    if (${hasModalScale}) document.getElementById('appShell').classList.add('scaled-back');
  }

  function openModalWith(title) {
    document.getElementById('dialogTitle').textContent = title;
    openModal();
  }

  function closeModal() {
    document.getElementById('dialogBackdrop').classList.remove('open');
    document.getElementById('appShell').classList.remove('scaled-back');
  }

  function confirmModal() {
    closeModal();
    showToast('$safeToast');
    rollOdometer();
  }

  function showToast(msg) {
    var t = document.getElementById('morphicToast');
    document.getElementById('toastMessage').textContent = msg || '$safeToast';
    t.classList.add('show');
    clearTimeout(window.__toastTimer);
    window.__toastTimer = setTimeout(function() { t.classList.remove('show'); }, 2400);
  }

  function toggleSwitch(el, label) {
    el.classList.toggle('on');
    showToast(label + (el.classList.contains('on') ? ' enabled' : ' muted'));
  }

  function triggerErrorShake(el) {
    el.classList.remove('shake-now');
    void el.offsetWidth;
    el.classList.add('shake-now');
    showToast('Validation shake triggered');
  }

  function triggerLoadingDemo() {
    var ov = document.getElementById('loadingOverlay');
    ov.classList.add('active');
    setTimeout(function() {
      ov.classList.remove('active');
      rollOdometer();
      showToast('Telemetry refreshed');
    }, 1150);
  }

  function rollOdometer() {
    if (!${hasOdometer}) return;
    var el = document.getElementById('heroValue');
    if (!el) return;
    var target = ${domain.heroNumeric} * (0.98 + Math.random() * 0.05);
    var start = target * 0.88;
    var t0 = performance.now();
    var dur = 540;
    function step(now) {
      var p = Math.min(1, (now - t0) / dur);
      var eased = 1 - Math.pow(1 - p, 3);
      var cur = start + (target - start) * eased;
      var fmt = cur >= 1000 ? cur.toLocaleString('en-US', {maximumFractionDigits: 2, minimumFractionDigits: 2}) : cur.toFixed(1);
      el.textContent = '$safePrefix' + fmt + '$safeSuffix';
      if (p < 1) requestAnimationFrame(step);
    }
    requestAnimationFrame(step);
  }

  function runTypewriter() {
    if (!${hasTypewriter}) return;
    var el = document.getElementById('streamLine');
    if (!el) return;
    var full = '$safeStream';
    el.textContent = '';
    var i = 0;
    var iv = setInterval(function() {
      el.textContent = full.slice(0, ++i) + (i < full.length ? '▌' : '');
      if (i >= full.length) clearInterval(iv);
    }, 22);
  }

  document.getElementById('primaryCta').addEventListener('click', function() {
    var btn = this;
    if (${hasPillMorph}) {
      var orig = btn.textContent;
      btn.textContent = '•••';
      setTimeout(function() {
        btn.classList.add('morph-done');
        btn.textContent = '✓ Ready';
        openModal();
        setTimeout(function() {
          btn.classList.remove('morph-done');
          btn.textContent = orig;
        }, 1200);
      }, 420);
    } else {
      openModal();
    }
  });

  document.getElementById('secondaryCta').addEventListener('click', function() {
    if (${hasErrorShake}) {
      triggerErrorShake(this);
    } else {
      showToast('$safeToast');
    }
    var g = document.getElementById('gaugeFill');
    if (g) g.style.width = (52 + Math.floor(Math.random() * 44)) + '%';
  });

  document.getElementById('fabBtn').addEventListener('click', function() {
    this.classList.toggle('open');
    openModal();
  });

  window.__morphicHandleDemo = function(action) {
    if (action === 'dialog') openModal();
    else if (action === 'toast') showToast('$safeToast');
    else if (action === 'loading') triggerLoadingDemo();
    else if (action === 'replay') {
      var sh = document.getElementById('appShell');
      sh.classList.remove('launch-root');
      void sh.offsetWidth;
      sh.classList.add('launch-root');
      document.querySelectorAll('.stagger-item').forEach(function(item) {
        item.style.animation = 'none';
        void item.offsetWidth;
        item.style.animation = '';
      });
      rollOdometer();
      runTypewriter();
    }
  };

  setTimeout(function() {
    rollOdometer();
    runTypewriter();
  }, 180);
</script>
</body>
</html>
""".trimIndent()
    }

    private fun buildPresetSpecificCss(
        preset: DesignPreset,
        accent: String,
        accent2: String
    ): String {
        return when (preset.id) {
            "glassmorphism", "apple_liquid_glass" -> """
                .backdrop-fx {
                  background:
                    radial-gradient(circle at 18% 15%, ${accent}66 0%, transparent 45%),
                    radial-gradient(circle at 85% 30%, ${accent2}55 0%, transparent 45%),
                    radial-gradient(circle at 50% 88%, #6366F155 0%, transparent 50%);
                }
                .card, .metric-tile, .row-item, .bottom-nav, .dialog-card {
                  backdrop-filter: blur(20px);
                  -webkit-backdrop-filter: blur(20px);
                }
            """.trimIndent()
            "aurora_mesh" -> """
                .backdrop-fx {
                  background:
                    radial-gradient(ellipse at 12% 10%, ${accent}70 0%, transparent 52%),
                    radial-gradient(ellipse at 88% 24%, ${accent2}60 0%, transparent 48%),
                    radial-gradient(ellipse at 40% 85%, #7C3AED66 0%, transparent 55%);
                }
                .card, .metric-tile, .row-item, .bottom-nav {
                  backdrop-filter: blur(18px);
                }
                .btn-primary {
                  background: linear-gradient(135deg, $accent, $accent2);
                  color: #070913;
                  border: none;
                }
            """.trimIndent()
            "neo_brutalism" -> """
                .btn:active {
                  transform: translate(3px, 3px) !important;
                  box-shadow: 2px 2px 0px #09090B !important;
                }
                .brand-title, .hero-label, .section-hdr { text-transform: uppercase; }
                .metric-tile:nth-child(1) { background: #FDE047; }
                .metric-tile:nth-child(2) { background: #BAE6FD; }
                .metric-tile:nth-child(3) { background: #FBCFE8; }
            """.trimIndent()
            "neumorphism" -> """
                .input-wrap {
                  box-shadow: inset 4px 4px 9px #C5CCD9, inset -4px -4px 9px #FFFFFF;
                  border: none;
                }
                .btn-secondary {
                  box-shadow: 5px 5px 12px #C5CCD9, -5px -5px 12px #FFFFFF;
                }
                .btn-secondary:active {
                  box-shadow: inset 4px 4px 9px #C5CCD9, inset -4px -4px 9px #FFFFFF;
                }
            """.trimIndent()
            "skeuomorphism" -> """
                .card, .metric-tile, .row-item {
                  background: linear-gradient(180deg, #343A44 0%, #242931 100%);
                }
                .input-wrap {
                  background: #13161A;
                  box-shadow: inset 0 2px 6px rgba(0,0,0,0.75);
                }
                .status-pill::before {
                  content: "● "; color: #22C55E; text-shadow: 0 0 8px #22C55E;
                }
            """.trimIndent()
            "retro_y2k_pixel" -> """
                .backdrop-fx {
                  background: repeating-linear-gradient(
                    0deg,
                    rgba(0, 255, 157, 0.04) 0px,
                    rgba(0, 255, 157, 0.04) 1px,
                    transparent 1px,
                    transparent 3px
                  );
                }
                .card::before {
                  content: ""; position: absolute; top: 0; left: 0; right: 0; height: 4px;
                  background: linear-gradient(90deg, $accent, $accent2);
                }
            """.trimIndent()
            "editorial_swiss" -> """
                .hero-value { font-size: 38px; font-weight: 700; letter-spacing: -1.5px; }
                .card { border-radius: 2px; border-top: 3px solid #111111; }
            """.trimIndent()
            "text_cli" -> """
                .hero-label::before { content: "> "; color: $accent; }
                .section-hdr::before { content: "$ "; color: $accent2; }
            """.trimIndent()
            "spatial_hud" -> """
                .backdrop-fx {
                  background:
                    radial-gradient(circle at 50% 35%, rgba(34,211,238,0.18), transparent 60%),
                    linear-gradient(rgba(34,211,238,0.05) 1px, transparent 1px),
                    linear-gradient(90deg, rgba(34,211,238,0.05) 1px, transparent 1px);
                  background-size: 100% 100%, 28px 28px, 28px 28px;
                }
                .card, .metric-tile, .row-item, .bottom-nav {
                  backdrop-filter: blur(16px);
                }
            """.trimIndent()
            else -> ""
        }
    }

    private fun String.containsAny(vararg tokens: String): Boolean =
        tokens.any { this.contains(it) }
}
