package com.morphic.studio.data.catalog

import com.morphic.studio.data.model.MotionCategory
import com.morphic.studio.data.model.NativeMotionSpec

object NativeMotionCatalog {
    val items: List<NativeMotionSpec> = listOf(
        NativeMotionSpec(
            id = "floating_label",
            name = "Floating Label",
            category = MotionCategory.INPUTS,
            platform = "All",
            durationMs = 220,
            easing = "cubic-bezier(0.22, 1, 0.36, 1)",
            trigger = "Focus",
            cssCode = """input:focus + label {
  transform: translateY(-12px) scale(0.76);
  color: #7AA2F7;
  transition: transform 220ms cubic-bezier(0.22,1,0.36,1);
}"""
        ),
        NativeMotionSpec(
            id = "input_shake",
            name = "Validation Shake",
            category = MotionCategory.INPUTS,
            platform = "All",
            durationMs = 380,
            easing = "cubic-bezier(0.36, 0.07, 0.19, 0.97)",
            trigger = "Error",
            cssCode = """@keyframes shake {
  0%,100%{transform:translateX(0)}
  20%{transform:translateX(-8px)}
  40%{transform:translateX(8px)}
  60%{transform:translateX(-5px)}
  80%{transform:translateX(5px)}
}"""
        ),
        NativeMotionSpec(
            id = "cmd_search",
            name = "Expanding Search",
            category = MotionCategory.INPUTS,
            platform = "PC / Web",
            durationMs = 300,
            easing = "cubic-bezier(0.22, 1, 0.36, 1)",
            trigger = "Click / ⌘K",
            cssCode = """.search { width: 110px; transition: width 300ms cubic-bezier(0.22,1,0.36,1); }
.search.open { width: 240px; }"""
        ),
        NativeMotionSpec(
            id = "odometer",
            name = "Odometer Roll",
            category = MotionCategory.INPUTS,
            platform = "All",
            durationMs = 540,
            easing = "cubic-bezier(0.16, 1, 0.3, 1)",
            trigger = "Data Update",
            cssCode = """font-variant-numeric: tabular-nums;
/* easeOutCubic(t) = 1 - Math.pow(1 - t, 3) */"""
        ),
        NativeMotionSpec(
            id = "dialog_pop",
            name = "Dialog Pop & Close",
            category = MotionCategory.DIALOGS,
            platform = "All",
            durationMs = 280,
            easing = "Open: spring(0.68) | Close: 180ms ease-in",
            trigger = "Modal Toggle",
            cssCode = """.dialog { transform: scale(0.84); opacity: 0; transition: all 180ms ease-in; }
.dialog.open { transform: scale(1); opacity: 1; transition: all 280ms cubic-bezier(0.34,1.56,0.64,1); }"""
        ),
        NativeMotionSpec(
            id = "sheet_scale",
            name = "Sheet Scale-Back",
            category = MotionCategory.DIALOGS,
            platform = "Mobile",
            durationMs = 340,
            easing = "cubic-bezier(0.22, 1.15, 0.36, 1)",
            trigger = "Sheet Drag",
            cssCode = """.parent.dim { transform: scale(0.92); opacity: 0.6; }
.sheet.open { transform: translateY(0); transition: transform 340ms cubic-bezier(0.22,1.15,0.36,1); }"""
        ),
        NativeMotionSpec(
            id = "toast_island",
            name = "Dynamic Toast",
            category = MotionCategory.DIALOGS,
            platform = "All",
            durationMs = 320,
            easing = "cubic-bezier(0.34, 1.45, 0.64, 1)",
            trigger = "Notification",
            cssCode = """.toast { transform: translateY(-130%) scale(0.85); opacity: 0; }
.toast.show { transform: translateY(0) scale(1); opacity: 1; }"""
        ),
        NativeMotionSpec(
            id = "push_pop",
            name = "Screen Push / Pop",
            category = MotionCategory.SCREENS,
            platform = "Mobile",
            durationMs = 320,
            easing = "cubic-bezier(0.2, 0.85, 0.25, 1)",
            trigger = "Navigation",
            cssCode = """.prev.pushed { transform: translateX(-28%); opacity: 0.5; }
.next.active { transform: translateX(0); }"""
        ),
        NativeMotionSpec(
            id = "shared_hero",
            name = "Shared Card Morph",
            category = MotionCategory.SCREENS,
            platform = "All",
            durationMs = 360,
            easing = "cubic-bezier(0.22, 1, 0.36, 1)",
            trigger = "Card Tap",
            cssCode = """.card { transition: all 360ms cubic-bezier(0.22,1,0.36,1); }
.card.expanded { inset: 0; border-radius: 12px; }"""
        ),
        NativeMotionSpec(
            id = "tab_glide",
            name = "Gliding Tab Pill",
            category = MotionCategory.SCREENS,
            platform = "All",
            durationMs = 260,
            easing = "spring(damping=0.72, stiffness=420)",
            trigger = "Tab Switch",
            cssCode = """.indicator { transition: transform 260ms cubic-bezier(0.34,1.38,0.64,1); }"""
        ),
        NativeMotionSpec(
            id = "btn_morph",
            name = "Button Check Morph",
            category = MotionCategory.CONTROLS,
            platform = "All",
            durationMs = 420,
            easing = "cubic-bezier(0.34, 1.4, 0.64, 1)",
            trigger = "Submit",
            cssCode = """.btn { width: 150px; transition: all 320ms cubic-bezier(0.34,1.4,0.64,1); }
.btn.loading { width: 42px; border-radius: 999px; }"""
        ),
        NativeMotionSpec(
            id = "liquid_toggle",
            name = "Liquid Switch",
            category = MotionCategory.CONTROLS,
            platform = "All",
            durationMs = 260,
            easing = "spring(damping=0.62, stiffness=480)",
            trigger = "Toggle",
            cssCode = """.thumb { transition: transform 260ms cubic-bezier(0.34,1.56,0.64,1); }
.switch.on .thumb { transform: translateX(26px); }"""
        ),
        NativeMotionSpec(
            id = "ink_ripple",
            name = "Radial Ink Ripple",
            category = MotionCategory.CONTROLS,
            platform = "Mobile",
            durationMs = 440,
            easing = "cubic-bezier(0.2, 0, 0, 1)",
            trigger = "Pointer Down",
            cssCode = """@keyframes ripple { to { transform: scale(4); opacity: 0; } }"""
        ),
        NativeMotionSpec(
            id = "fab_arc",
            name = "FAB Speed Dial",
            category = MotionCategory.CONTROLS,
            platform = "Mobile",
            durationMs = 300,
            easing = "spring(damping=0.65, stiffness=440)",
            trigger = "FAB Tap",
            cssCode = """.fab.open { transform: rotate(45deg); }
.mini-fab.open { transform: translate(var(--dx), var(--dy)) scale(1); }"""
        ),
        NativeMotionSpec(
            id = "pc_window",
            name = "Window Minimize",
            category = MotionCategory.DESKTOP,
            platform = "PC / Mac",
            durationMs = 340,
            easing = "cubic-bezier(0.22, 1, 0.36, 1)",
            trigger = "Dock / Minimize",
            cssCode = """.window { transform-origin: bottom center; transition: transform 340ms cubic-bezier(0.22,1,0.36,1), opacity 220ms; }
.window.min { transform: translateY(60px) scale(0.18); opacity: 0; }"""
        ),
        NativeMotionSpec(
            id = "pc_dock",
            name = "Dock Wave Zoom",
            category = MotionCategory.DESKTOP,
            platform = "PC / Mac",
            durationMs = 220,
            easing = "spring(damping=0.72, stiffness=450)",
            trigger = "Hover",
            cssCode = """.dock-icon.peak { transform: translateY(-9px) scale(1.42); }
.dock-icon.near { transform: translateY(-4px) scale(1.18); }"""
        ),
        NativeMotionSpec(
            id = "pc_tilt",
            name = "3D Specular Tilt",
            category = MotionCategory.DESKTOP,
            platform = "PC / Web",
            durationMs = 200,
            easing = "cubic-bezier(0.22, 1, 0.36, 1)",
            trigger = "Pointer Move",
            cssCode = """transform: perspective(600px) rotateX(var(--rx)) rotateY(var(--ry));"""
        ),
        NativeMotionSpec(
            id = "accordion",
            name = "Grid Accordion",
            category = MotionCategory.LISTS,
            platform = "All",
            durationMs = 280,
            easing = "cubic-bezier(0.25, 0.9, 0.3, 1)",
            trigger = "Row Tap",
            cssCode = """.panel { display: grid; grid-template-rows: 0fr; transition: grid-template-rows 280ms; }
.panel.open { grid-template-rows: 1fr; }"""
        ),
        NativeMotionSpec(
            id = "swipe_tray",
            name = "Swipe Action Row",
            category = MotionCategory.LISTS,
            platform = "Mobile",
            durationMs = 260,
            easing = "cubic-bezier(0.22, 1, 0.36, 1)",
            trigger = "Horizontal Swipe",
            cssCode = """.row.swiped .fg { transform: translateX(-72px); transition: transform 260ms; }"""
        ),
        NativeMotionSpec(
            id = "shimmer_check",
            name = "Shimmer & Check",
            category = MotionCategory.LISTS,
            platform = "All",
            durationMs = 1100,
            easing = "linear infinite",
            trigger = "Loading State",
            cssCode = """background: linear-gradient(110deg, #14171D 25%, #262C3A 50%, #14171D 75%);
background-size: 220% 100%; animation: shimmer 1.1s linear infinite;"""
        )
    )
}
