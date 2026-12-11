package com.morphic.studio.data.catalog

import com.morphic.studio.data.model.MotionDomain
import com.morphic.studio.data.model.MotionLabEntry
import com.morphic.studio.data.model.MotionPlatform

object MotionLabCatalog {

    private fun wrapDemo(title: String, css: String, body: String, js: String = ""): String = """
<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
<style>
  * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
  html, body {
    margin: 0; padding: 0; width: 100%; height: 100%;
    background: #0D0F13; color: #EEF1F6;
    font-family: -apple-system, BlinkMacSystemFont, 'Inter', sans-serif;
    display: flex; align-items: center; justify-content: center;
    overflow: hidden;
  }
  .stage {
    width: 100%; height: 100%;
    display: flex; flex-direction: column; align-items: center; justify-content: center;
    padding: 18px; gap: 14px; position: relative;
  }
  .hint {
    position: absolute; bottom: 10px;
    font-family: monospace; font-size: 10px; letter-spacing: 0.8px;
    color: #565E6F; text-transform: uppercase;
  }
  .btn-demo {
    background: #FF5500; color: #0A0B0D; border: none;
    padding: 12px 22px; border-radius: 8px; font-weight: 700; font-size: 13px;
    cursor: pointer; font-family: monospace; letter-spacing: 0.5px;
  }
  $css
</style>
</head>
<body>
  <div class="stage" id="stage">
    $body
    <div class="hint">$title • TAP TO INTERACT</div>
  </div>
  <script>
    $js
  </script>
</body>
</html>
""".trimIndent()

    val entries: List<MotionLabEntry> = listOf(
        // 01. TEXT BOXES & INPUTS
        MotionLabEntry(
            id = "txt_floating_glide",
            code = "M-01",
            name = "Floating Input Label Glide",
            domain = MotionDomain.TEXT_INPUTS,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 220,
            curveSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            triggerType = "Focus / Non-Empty State",
            technicalDetails = "Transforms placeholder text smoothly into a top-aligned micro-label on focus while lighting the recessed input perimeter in signal accent. Prevents context loss during multi-field mobile & desktop form entry.",
            cssCode = """.field input:focus + label,
.field input:not(:placeholder-shown) + label {
  transform: translateY(-14px) scale(0.76);
  color: #FF5500;
  transition: transform 220ms cubic-bezier(0.22,1,0.36,1), color 180ms ease;
}""",
            demoHtml = wrapDemo(
                title = "TAP INPUT FIELD",
                css = """
                    .box { position: relative; width: 250px; background: #14171D; border: 1.5px solid #2A303D; border-radius: 8px; padding: 20px 14px 8px; transition: border-color 200ms, box-shadow 200ms; }
                    .box:focus-within { border-color: #FF5500; box-shadow: 0 0 0 3px rgba(255,85,0,0.18); }
                    .box input { width: 100%; background: transparent; border: none; outline: none; color: #EEF1F6; font-size: 14px; font-weight: 600; }
                    .box label { position: absolute; left: 14px; top: 15px; color: #8C94A6; font-size: 13px; pointer-events: none; transform-origin: left top; transition: transform 220ms cubic-bezier(0.22,1,0.36,1), color 200ms; }
                    .box input:focus + label, .box input:not(:placeholder-shown) + label { transform: translateY(-10px) scale(0.76); color: #FF5500; font-family: monospace; }
                """,
                body = """<div class="box"><input type="text" placeholder=" " id="inp"/><label>WORKSPACE EMAIL</label></div>"""
            )
        ),
        MotionLabEntry(
            id = "txt_error_shake",
            code = "M-02",
            name = "Text Box Validation Shake",
            domain = MotionDomain.TEXT_INPUTS,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 380,
            curveSpec = "cubic-bezier(0.36, 0.07, 0.19, 0.97)",
            triggerType = "Invalid Input Submit",
            technicalDetails = "Damped horizontal oscillation (±8px → ±5px → ±2px → 0) paired with crimson border flash. Mimics a physical head-shake so users spot input errors instantaneously without reading error prose first.",
            cssCode = """@keyframes inputShake {
  0%,100% { transform: translateX(0); }
  20% { transform: translateX(-8px); }
  40% { transform: translateX(8px); }
  60% { transform: translateX(-5px); }
  80% { transform: translateX(5px); }
}
.invalid { animation: inputShake 380ms cubic-bezier(0.36,0.07,0.19,0.97); border-color: #FF4D4F; }""",
            demoHtml = wrapDemo(
                title = "TAP VALIDATE TO SHAKE",
                css = """
                    @keyframes shk { 0%,100%{transform:translateX(0)} 20%{transform:translateX(-9px)} 40%{transform:translateX(9px)} 60%{transform:translateX(-5px)} 80%{transform:translateX(5px)} }
                    .err-box { width: 240px; padding: 12px 14px; border-radius: 8px; background: #14171D; border: 1.5px solid #2A303D; color: #EEF1F6; font-family: monospace; font-size: 13px; transition: border-color 180ms; }
                    .err-box.shake { animation: shk 380ms cubic-bezier(0.36,0.07,0.19,0.97); border-color: #FF4D4F; box-shadow: 0 0 0 3px rgba(255,77,79,0.2); }
                """,
                body = """<div class="err-box" id="eb">pass_123 (too short)</div><button class="btn-demo" onclick="fire()">TRIGGER VALIDATION</button>""",
                js = """function fire(){ var e=document.getElementById('eb'); e.classList.remove('shake'); void e.offsetWidth; e.classList.add('shake'); } setTimeout(fire, 300);"""
            )
        ),
        MotionLabEntry(
            id = "txt_expand_search",
            code = "M-03",
            name = "Expanding Command Search Box",
            domain = MotionDomain.TEXT_INPUTS,
            platform = MotionPlatform.DESKTOP_PC,
            durationMs = 300,
            curveSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            triggerType = "Click / ⌘K Shortcut",
            technicalDetails = "Compact pill search trigger smoothly widens horizontally into a full-width command input well while revealing a keyboard shortcut badge (`ESC`). Widely used in Linear, Raycast, and macOS desktop toolbars.",
            cssCode = """.cmd-bar { width: 130px; transition: width 300ms cubic-bezier(0.22,1,0.36,1), border-color 200ms; }
.cmd-bar.open { width: 270px; border-color: #00E5A0; }""",
            demoHtml = wrapDemo(
                title = "TAP SEARCH BAR TO EXPAND",
                css = """
                    .bar { height: 42px; width: 132px; background: #14171D; border: 1.5px solid #2A303D; border-radius: 8px; display: flex; align-items: center; padding: 0 12px; gap: 8px; cursor: pointer; transition: width 320ms cubic-bezier(0.22,1,0.36,1), border-color 200ms, box-shadow 200ms; overflow: hidden; }
                    .bar.open { width: 268px; border-color: #00E5A0; box-shadow: 0 0 0 3px rgba(0,229,160,0.16); }
                    .bar span { font-family: monospace; font-size: 12px; color: #8C94A6; white-space: nowrap; }
                    .kbd { margin-left: auto; background: #1F242E; color: #EEF1F6; padding: 2px 6px; border-radius: 4px; font-size: 10px; font-family: monospace; }
                """,
                body = """<div class="bar" id="cb" onclick="this.classList.toggle('open')"><span style="color:#00E5A0">⌕</span><span id="txt">Search...</span><span class="kbd">⌘K</span></div>""",
                js = """setTimeout(function(){ document.getElementById('cb').classList.add('open'); }, 400);"""
            )
        ),
        MotionLabEntry(
            id = "txt_odometer_roll",
            code = "M-04",
            name = "Mechanical Odometer Digit Roll",
            domain = MotionDomain.TEXT_INPUTS,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 560,
            curveSpec = "cubic-bezier(0.16, 1, 0.3, 1)",
            triggerType = "Live Data / Metric Update",
            technicalDetails = "Tabular monospace numerals roll smoothly through intermediate values using cubic ease-out deceleration so live prices, calories, or counters feel tactile rather than abruptly snapping.",
            cssCode = """font-variant-numeric: tabular-nums;
/* requestAnimationFrame easeOutCubic: 1 - Math.pow(1 - p, 3) */""",
            demoHtml = wrapDemo(
                title = "TAP TO ROLL METRIC",
                css = """.num { font-family: monospace; font-size: 38px; font-weight: 800; font-variant-numeric: tabular-nums; color: #00E5A0; letter-spacing: -1px; }""",
                body = """<div class="num" id="val">$0.00</div><button class="btn-demo" onclick="roll()">UPDATE BALANCE</button>""",
                js = """var cur=1240; function roll(){ var target=cur + (Math.random()*900 + 180); var start=cur; cur=target; var t0=performance.now(); function step(n){ var p=Math.min(1,(n-t0)/560); var e=1-Math.pow(1-p,3); document.getElementById('val').textContent='$'+(start+(target-start)*e).toLocaleString('en-US',{minimumFractionDigits:2,maximumFractionDigits:2}); if(p<1) requestAnimationFrame(step); } requestAnimationFrame(step); } setTimeout(roll, 260);"""
            )
        ),

        // 02. DIALOGS & POPUPS
        MotionLabEntry(
            id = "dlg_open_close",
            code = "M-05",
            name = "Dialog Scale-Pop Open & Collapse Close",
            domain = MotionDomain.DIALOGS_MODALS,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 280,
            curveSpec = "Open: cubic-bezier(0.34,1.56,0.64,1) | Close: ease-in 180ms",
            triggerType = "Modal Open / Dismiss",
            technicalDetails = "Asymmetric enter/exit physics: dialog opens energetically from 0.86x scale with spring overshoot over a blurred scrim, then closes faster (180ms, 0.92x scale + opacity 0) so dismissal feels instantaneous.",
            cssCode = """.dialog { transform: scale(0.86); opacity: 0; transition: transform 180ms ease-in, opacity 160ms ease; }
.dialog.open { transform: scale(1); opacity: 1; transition: transform 300ms cubic-bezier(0.34,1.56,0.64,1), opacity 200ms ease; }""",
            demoHtml = wrapDemo(
                title = "OPEN & CLOSE DIALOG",
                css = """
                    .scrim { position: absolute; inset: 0; background: rgba(5,6,9,0.72); backdrop-filter: blur(6px); display: flex; align-items: center; justify-content: center; opacity: 0; pointer-events: none; transition: opacity 200ms; }
                    .scrim.open { opacity: 1; pointer-events: auto; }
                    .dlg { width: 245px; background: #161922; border: 1px solid #363D4B; border-radius: 10px; padding: 16px; transform: scale(0.86) translateY(8px); opacity: 0; transition: transform 180ms ease-in, opacity 150ms ease; }
                    .scrim.open .dlg { transform: scale(1) translateY(0); opacity: 1; transition: transform 300ms cubic-bezier(0.34,1.56,0.64,1), opacity 200ms ease; }
                    .dt { font-family: monospace; font-size: 13px; font-weight: 700; margin-bottom: 6px; }
                    .db { font-size: 12px; color: #8C94A6; margin-bottom: 14px; line-height: 1.4; }
                """,
                body = """<button class="btn-demo" onclick="tog(true)">OPEN DIALOG BOX</button>
                <div class="scrim" id="sc" onclick="if(event.target===this)tog(false)">
                  <div class="dlg"><div class="dt">CONFIRM DEPLOY</div><div class="db">Notice crisp spring entry &amp; fast 180ms collapse exit.</div><button class="btn-demo" style="width:100%" onclick="tog(false)">CLOSE DIALOG</button></div>
                </div>""",
                js = """function tog(on){ document.getElementById('sc').classList.toggle('open', on); } setTimeout(function(){ tog(true); }, 320);"""
            )
        ),
        MotionLabEntry(
            id = "dlg_bottom_sheet",
            code = "M-06",
            name = "Velocity Bottom Sheet + Parent Scale-Back",
            domain = MotionDomain.DIALOGS_MODALS,
            platform = MotionPlatform.MOBILE,
            durationMs = 360,
            curveSpec = "cubic-bezier(0.22, 1.15, 0.36, 1)",
            triggerType = "Sheet Trigger / Swipe Dismiss",
            technicalDetails = "Mobile spatial depth pattern: the bottom sheet rises from translateY(100%) with slight damped overshoot while the underlying screen recedes to 0.92x scale and dims, establishing physical z-axis hierarchy.",
            cssCode = """.parent.back { transform: scale(0.92); filter: brightness(0.6); border-radius: 18px; }
.sheet { transform: translateY(105%); transition: transform 360ms cubic-bezier(0.22,1.15,0.36,1); }
.sheet.open { transform: translateY(0); }""",
            demoHtml = wrapDemo(
                title = "TOGGLE BOTTOM SHEET",
                css = """
                    .bg-card { width: 220px; height: 150px; background: #191D26; border: 1px solid #2E3442; border-radius: 12px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 10px; transition: transform 340ms cubic-bezier(0.22,1,0.36,1), filter 300ms; }
                    .bg-card.back { transform: scale(0.91); filter: brightness(0.55); }
                    .sheet { position: absolute; left: 12px; right: 12px; bottom: 0; background: #14171D; border: 1px solid #363D4B; border-bottom: none; border-radius: 16px 16px 0 0; padding: 14px 16px 22px; transform: translateY(105%); transition: transform 360ms cubic-bezier(0.22,1.15,0.36,1); }
                    .sheet.open { transform: translateY(0); }
                    .pill { width: 38px; height: 4px; background: #363D4B; border-radius: 99px; margin: 0 auto 12px; }
                """,
                body = """<div class="bg-card" id="bgc"><span style="font-family:monospace;font-size:11px;color:#8C94A6">PARENT VIEWPORT</span><button class="btn-demo" onclick="sh(true)">RAISE SHEET</button></div>
                <div class="sheet" id="sh"><div class="pill"></div><div style="font-family:monospace;font-size:12px;margin-bottom:10px;">ACTION SHEET // 360MS</div><button class="btn-demo" style="width:100%" onclick="sh(false)">DISMISS</button></div>""",
                js = """function sh(on){ document.getElementById('sh').classList.toggle('open',on); document.getElementById('bgc').classList.toggle('back',on); } setTimeout(function(){ sh(true); }, 350);"""
            )
        ),
        MotionLabEntry(
            id = "dlg_toast_island",
            code = "M-07",
            name = "Dynamic Toast / Island Pill Drop",
            domain = MotionDomain.DIALOGS_MODALS,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 340,
            curveSpec = "cubic-bezier(0.34, 1.45, 0.64, 1)",
            triggerType = "System Notification / Save",
            technicalDetails = "Compact pill notification drops from the top edge while expanding horizontally from a narrow indicator into a readable confirmation banner, then auto-retracts cleanly.",
            cssCode = """.toast { transform: translateY(-130%) scale(0.84); opacity: 0; transition: all 340ms cubic-bezier(0.34,1.45,0.64,1); }
.toast.show { transform: translateY(0) scale(1); opacity: 1; }""",
            demoHtml = wrapDemo(
                title = "FIRE STATUS TOAST",
                css = """
                    .toast { position: absolute; top: 14px; background: #14171D; border: 1px solid #00E5A0; color: #EEF1F6; border-radius: 999px; padding: 9px 16px; font-family: monospace; font-size: 11px; display: flex; align-items: center; gap: 8px; transform: translateY(-140%) scale(0.82); opacity: 0; transition: all 340ms cubic-bezier(0.34,1.45,0.64,1); box-shadow: 0 10px 28px rgba(0,0,0,0.5); }
                    .toast.show { transform: translateY(0) scale(1); opacity: 1; }
                    .dot { width: 7px; height: 7px; border-radius: 50%; background: #00E5A0; }
                """,
                body = """<div class="toast" id="tst"><span class="dot"></span><span>SYNCED TO VAULT • 12ms</span></div><button class="btn-demo" onclick="pop()">FIRE TOAST</button>""",
                js = """var tm; function pop(){ var t=document.getElementById('tst'); t.classList.add('show'); clearTimeout(tm); tm=setTimeout(function(){ t.classList.remove('show'); }, 1900); } setTimeout(pop, 280);"""
            )
        ),

        // 03. SCREEN TRANSITIONS
        MotionLabEntry(
            id = "nav_push_pop",
            code = "M-08",
            name = "Hierarchical Push / Pop Depth Slide",
            domain = MotionDomain.SCREENS_NAV,
            platform = MotionPlatform.MOBILE,
            durationMs = 320,
            curveSpec = "cubic-bezier(0.2, 0.85, 0.25, 1)",
            triggerType = "Route Push / Back Navigation",
            technicalDetails = "Standard spatial navigation grammar: incoming detail screen glides 100% → 0% from right while the outgoing parent screen shifts only 28% left and dims slightly, preserving mental spatial orientation.",
            cssCode = """.parent.pushed { transform: translateX(-28%); filter: brightness(0.65); }
.child { transform: translateX(100%); transition: transform 320ms cubic-bezier(0.2,0.85,0.25,1); }
.child.active { transform: translateX(0); }""",
            demoHtml = wrapDemo(
                title = "PUSH / POP SCREEN",
                css = """
                    .phone { width: 210px; height: 155px; border: 1.5px solid #363D4B; border-radius: 14px; overflow: hidden; position: relative; background: #121418; }
                    .scr { position: absolute; inset: 0; padding: 14px; display: flex; flex-direction: column; justify-content: space-between; transition: transform 320ms cubic-bezier(0.2,0.85,0.25,1), filter 320ms; }
                    .s1 { background: #14171D; }
                    .s1.out { transform: translateX(-28%); filter: brightness(0.55); }
                    .s2 { background: #1B202B; border-left: 1px solid #363D4B; transform: translateX(102%); }
                    .s2.in { transform: translateX(0); }
                """,
                body = """<div class="phone">
                  <div class="scr s1" id="s1"><span style="font-family:monospace;font-size:11px;color:#8C94A6">01 / FEED</span><button class="btn-demo" onclick="go(true)">PUSH DETAIL →</button></div>
                  <div class="scr s2" id="s2"><span style="font-family:monospace;font-size:11px;color:#00E5A0">02 / DETAIL</span><button class="btn-demo" style="background:#EEF1F6" onclick="go(false)">← POP BACK</button></div>
                </div>""",
                js = """function go(f){ document.getElementById('s1').classList.toggle('out',f); document.getElementById('s2').classList.toggle('in',f); } setTimeout(function(){ go(true); }, 450);"""
            )
        ),
        MotionLabEntry(
            id = "nav_shared_hero",
            code = "M-09",
            name = "Shared-Element Container Morph",
            domain = MotionDomain.SCREENS_NAV,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 380,
            curveSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            triggerType = "Card-to-Screen Expansion",
            technicalDetails = "Eliminates hard screen cuts by morphing the tapped card's exact bounding box, corner radius, and hero media seamlessly into the full detail view (FLIP / SharedTransitionScope pattern).",
            cssCode = """.card-morph { transition: all 380ms cubic-bezier(0.22, 1, 0.36, 1); }
.card-morph.expanded { inset: 8px; border-radius: 14px; }""",
            demoHtml = wrapDemo(
                title = "TAP CARD TO MORPH",
                css = """
                    .wrap { width: 230px; height: 165px; border: 1px solid #2A303D; border-radius: 12px; position: relative; background: #0A0B0D; overflow: hidden; }
                    .hero { position: absolute; left: 14px; top: 14px; width: 96px; height: 68px; background: linear-gradient(135deg,#FF5500,#FF944D); border-radius: 10px; cursor: pointer; padding: 10px; color: #0A0B0D; font-family: monospace; font-weight: 800; font-size: 11px; transition: all 380ms cubic-bezier(0.22,1,0.36,1); }
                    .hero.exp { left: 0; top: 0; width: 100%; height: 100%; border-radius: 12px; padding: 18px; font-size: 14px; }
                """,
                body = """<div class="wrap"><div class="hero" id="hm" onclick="this.classList.toggle('exp')">CARD 01<div style="font-size:10px;opacity:0.75;margin-top:6px;">Tap to expand/collapse</div></div></div>""",
                js = """setTimeout(function(){ document.getElementById('hm').classList.add('exp'); }, 450);"""
            )
        ),
        MotionLabEntry(
            id = "nav_sliding_pill",
            code = "M-10",
            name = "Spring Gliding Tab Indicator",
            domain = MotionDomain.SCREENS_NAV,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 280,
            curveSpec = "cubic-bezier(0.34, 1.38, 0.64, 1)",
            triggerType = "Tab Bar / Segmented Switch",
            technicalDetails = "Single active indicator capsule glides smoothly across navigation slots with subtle spring overshoot, keeping horizontal context unbroken on both mobile nav bars and desktop segmented controls.",
            cssCode = """.indicator { transition: transform 280ms cubic-bezier(0.34,1.38,0.64,1); }""",
            demoHtml = wrapDemo(
                title = "SWITCH TABS",
                css = """
                    .rail { position: relative; width: 252px; height: 42px; background: #14171D; border: 1px solid #2A303D; border-radius: 9px; display: grid; grid-template-columns: repeat(3,1fr); padding: 4px; }
                    .ind { position: absolute; top: 4px; left: 4px; width: 80px; height: 32px; background: #FF5500; border-radius: 6px; transition: transform 280ms cubic-bezier(0.34,1.38,0.64,1); }
                    .tab { position: relative; z-index: 2; border: none; background: transparent; color: #8C94A6; font-family: monospace; font-size: 11px; font-weight: 700; cursor: pointer; transition: color 200ms; }
                    .tab.act { color: #0A0B0D; }
                """,
                body = """<div class="rail"><div class="ind" id="ind"></div><button class="tab act" onclick="mv(0,this)">INDEX</button><button class="tab" onclick="mv(1,this)">MOTION</button><button class="tab" onclick="mv(2,this)">SPECS</button></div>""",
                js = """function mv(i,b){ document.getElementById('ind').style.transform='translateX('+(i*81)+'px)'; document.querySelectorAll('.tab').forEach(function(t){t.classList.remove('act')}); b.classList.add('act'); }"""
            )
        ),

        // 04. BUTTONS & SWITCHES
        MotionLabEntry(
            id = "btn_state_morph",
            code = "M-11",
            name = "Button Pill → Spinner → Check Morph",
            domain = MotionDomain.BUTTONS_SWITCHES,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 460,
            curveSpec = "cubic-bezier(0.34, 1.4, 0.64, 1)",
            triggerType = "Async Action Submit",
            technicalDetails = "Primary CTA contracts horizontally into a circular spinner during network latency, then expands smoothly into a phosphor-mint confirmation badge—eliminating jarring layout shifts or separate alert dialogs.",
            cssCode = """.morph-btn { width: 170px; transition: width 320ms cubic-bezier(0.34,1.4,0.64,1), background 240ms; }
.morph-btn.loading { width: 46px; border-radius: 999px; }
.morph-btn.done { width: 150px; background: #00E5A0; }""",
            demoHtml = wrapDemo(
                title = "TAP SUBMIT BUTTON",
                css = """
                    .mb { height: 44px; width: 176px; border-radius: 8px; background: #FF5500; color: #0A0B0D; border: none; font-family: monospace; font-weight: 800; font-size: 12px; cursor: pointer; display: flex; align-items: center; justify-content: center; transition: all 320ms cubic-bezier(0.34,1.4,0.64,1); }
                    .mb.load { width: 44px; border-radius: 999px; background: #191C22; border: 2px solid #FF5500; color: #FF5500; }
                    .mb.done { width: 158px; border-radius: 999px; background: #00E5A0; color: #041A12; }
                """,
                body = """<button class="mb" id="mb" onclick="run()">SAVE CONFIG</button>""",
                js = """var busy=false; function run(){ if(busy)return; busy=true; var b=document.getElementById('mb'); b.className='mb load'; b.textContent='◌'; setTimeout(function(){ b.className='mb done'; b.textContent='✓ SAVED'; setTimeout(function(){ b.className='mb'; b.textContent='SAVE CONFIG'; busy=false; }, 1200); }, 700); }"""
            )
        ),
        MotionLabEntry(
            id = "btn_liquid_switch",
            code = "M-12",
            name = "Mechanical Detent & Liquid Toggle",
            domain = MotionDomain.BUTTONS_SWITCHES,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 280,
            curveSpec = "cubic-bezier(0.34, 1.56, 0.64, 1)",
            triggerType = "Binary State Switch",
            technicalDetails = "Thumb stretches horizontally mid-travel and settles with crisp spring overshoot while an integrated status LED switches from matte graphite to phosphor mint.",
            cssCode = """.thumb { transition: transform 280ms cubic-bezier(0.34,1.56,0.64,1), width 160ms; }
.sw:active .thumb { width: 30px; }
.sw.on .thumb { transform: translateX(30px); }""",
            demoHtml = wrapDemo(
                title = "TAP TOGGLE SWITCH",
                css = """
                    .sw { width: 66px; height: 34px; border-radius: 999px; background: #1A1E26; border: 1.5px solid #363D4B; position: relative; cursor: pointer; transition: background 240ms, border-color 240ms; }
                    .sw.on { background: #00E5A0; border-color: #00E5A0; }
                    .th { position: absolute; top: 3px; left: 3px; width: 26px; height: 26px; border-radius: 999px; background: #EEF1F6; transition: transform 280ms cubic-bezier(0.34,1.56,0.64,1), width 140ms; box-shadow: 0 3px 8px rgba(0,0,0,0.4); }
                    .sw:active .th { width: 32px; }
                    .sw.on .th { transform: translateX(31px); background: #0A0B0D; }
                """,
                body = """<div class="sw on" onclick="this.classList.toggle('on')"><div class="th"></div></div>"""
            )
        ),
        MotionLabEntry(
            id = "btn_ink_ripple",
            code = "M-13",
            name = "Touch-Coordinate Ink Ripple",
            domain = MotionDomain.BUTTONS_SWITCHES,
            platform = MotionPlatform.MOBILE,
            durationMs = 440,
            curveSpec = "cubic-bezier(0.2, 0, 0, 1)",
            triggerType = "Pointer Down (x, y)",
            technicalDetails = "Spawns an expanding translucent radial wave originating from the exact pixel coordinate of the user's finger or mouse click, giving immediate spatial confirmation.",
            cssCode = """@keyframes ripple { to { transform: scale(4.2); opacity: 0; } }""",
            demoHtml = wrapDemo(
                title = "TAP ANYWHERE ON PLATE",
                css = """
                    .plate { width: 240px; height: 90px; background: #14171D; border: 1.5px solid #363D4B; border-radius: 10px; position: relative; overflow: hidden; display: flex; align-items: center; justify-content: center; font-family: monospace; font-size: 12px; cursor: pointer; }
                    .rip { position: absolute; border-radius: 50%; background: rgba(255,85,0,0.45); transform: scale(0); animation: rw 460ms cubic-bezier(0.2,0,0,1) forwards; pointer-events: none; }
                    @keyframes rw { to { transform: scale(4.4); opacity: 0; } }
                """,
                body = """<div class="plate" id="pl">TOUCH COORDINATE SURFACE</div>""",
                js = """document.getElementById('pl').addEventListener('click',function(e){ var r=this.getBoundingClientRect(); var d=document.createElement('span'); d.className='rip'; var s=70; d.style.width=d.style.height=s+'px'; d.style.left=(e.clientX-r.left-s/2)+'px'; d.style.top=(e.clientY-r.top-s/2)+'px'; this.appendChild(d); setTimeout(function(){d.remove();},480); });"""
            )
        ),

        // 05. PC / DESKTOP HOVER & WINDOWS
        MotionLabEntry(
            id = "pc_window_genie",
            code = "M-14",
            name = "Desktop Window Minimize & Restore",
            domain = MotionDomain.DESKTOP_HOVER,
            platform = MotionPlatform.DESKTOP_PC,
            durationMs = 360,
            curveSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            triggerType = "Window Traffic-Light / Dock Click",
            technicalDetails = "macOS / Linux / Windows desktop window spatial collapse: window scales smoothly down toward its dock anchor origin while fading opacity, then springs back into exact viewport coordinates on restore.",
            cssCode = """.win { transform-origin: bottom center; transition: transform 360ms cubic-bezier(0.22,1,0.36,1), opacity 240ms; }
.win.min { transform: translateY(74px) scale(0.16); opacity: 0; }""",
            demoHtml = wrapDemo(
                title = "MINIMIZE / RESTORE WINDOW",
                css = """
                    .win { width: 240px; height: 130px; background: #161A22; border: 1px solid #363D4B; border-radius: 10px; overflow: hidden; transform-origin: bottom center; transition: transform 360ms cubic-bezier(0.22,1,0.36,1), opacity 240ms; }
                    .win.min { transform: translateY(72px) scale(0.14); opacity: 0; }
                    .tb { height: 28px; background: #1D222D; display: flex; align-items: center; gap: 6px; padding: 0 10px; border-bottom: 1px solid #2A303D; }
                    .tl { width: 9px; height: 9px; border-radius: 50%; cursor: pointer; }
                    .dock { position: absolute; bottom: 28px; padding: 5px 14px; background: #191D26; border: 1px solid #363D4B; border-radius: 8px; font-family: monospace; font-size: 10px; cursor: pointer; }
                """,
                body = """<div class="win" id="w"><div class="tb"><span class="tl" style="background:#FF5F56" onclick="mw()"></span><span class="tl" style="background:#FFBD2E" onclick="mw()"></span><span class="tl" style="background:#27C93F"></span><span style="margin-left:auto;font-family:monospace;font-size:9px;color:#8C94A6">STUDIO.APP</span></div><div style="padding:14px;font-family:monospace;font-size:11px;color:#8C94A6">Tap yellow dot or dock pill to test PC window physics.</div></div>
                <div class="dock" onclick="mw()">DOCK: RESTORE / MINIMIZE</div>""",
                js = """function mw(){ document.getElementById('w').classList.toggle('min'); }"""
            )
        ),
        MotionLabEntry(
            id = "pc_dock_magnify",
            code = "M-15",
            name = "Desktop Dock Wave Magnification",
            domain = MotionDomain.DESKTOP_HOVER,
            platform = MotionPlatform.DESKTOP_PC,
            durationMs = 240,
            curveSpec = "spring(damping=0.72, stiffness=420)",
            triggerType = "Cursor Hover / Focus Proximity",
            technicalDetails = "Icon under cursor scales to 1.42x while adjacent neighbors scale proportionally (1.18x) using a smooth parabolic falloff curve, signature of desktop dock launchers.",
            cssCode = """.dock-item { transition: transform 240ms cubic-bezier(0.34,1.45,0.64,1); transform-origin: bottom; }
.dock-item.peak { transform: translateY(-10px) scale(1.42); }
.dock-item.near { transform: translateY(-4px) scale(1.18); }""",
            demoHtml = wrapDemo(
                title = "TAP ANY DOCK ICON",
                css = """
                    .dk { display: flex; align-items: flex-end; gap: 10px; padding: 10px 14px; background: #14171D; border: 1px solid #2E3442; border-radius: 14px; }
                    .ic { width: 36px; height: 36px; border-radius: 9px; background: #222733; border: 1px solid #363D4B; display: flex; align-items: center; justify-content: center; font-family: monospace; font-size: 11px; font-weight: 700; cursor: pointer; transform-origin: bottom; transition: transform 240ms cubic-bezier(0.34,1.45,0.64,1), background 200ms; }
                    .ic.p { transform: translateY(-10px) scale(1.42); background: #FF5500; color: #0A0B0D; }
                    .ic.n { transform: translateY(-4px) scale(1.16); background: #2D3445; }
                """,
                body = """<div class="dk" id="dk"><div class="ic" onclick="hi(0)">01</div><div class="ic" onclick="hi(1)">02</div><div class="ic p" onclick="hi(2)">03</div><div class="ic n" onclick="hi(3)">04</div><div class="ic" onclick="hi(4)">05</div></div>""",
                js = """function hi(idx){ var list=document.querySelectorAll('.ic'); list.forEach(function(el,i){ el.className='ic'+(i===idx?' p':(Math.abs(i-idx)===1?' n':'')); }); }"""
            )
        ),
        MotionLabEntry(
            id = "pc_3d_tilt",
            code = "M-16",
            name = "Desktop 3D Perspective Specular Tilt",
            domain = MotionDomain.DESKTOP_HOVER,
            platform = MotionPlatform.DESKTOP_PC,
            durationMs = 200,
            curveSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            triggerType = "Pointer Move / Hover",
            technicalDetails = "Tracks pointer offset relative to card center and applies subtle ±12deg rotateX/rotateY perspective along with a shifting specular sheen, common in fintech cards & modern SaaS hero showcases.",
            cssCode = """transform: perspective(600px) rotateX(var(--rx)) rotateY(var(--ry)) scale(1.03);""",
            demoHtml = wrapDemo(
                title = "DRAG OR TAP ACROSS CARD",
                css = """
                    .c3d { width: 225px; height: 125px; border-radius: 12px; background: linear-gradient(135deg,#1B202C,#101319); border: 1px solid #3D4556; padding: 16px; display: flex; flex-direction: column; justify-content: space-between; transition: transform 180ms cubic-bezier(0.22,1,0.36,1); box-shadow: 0 18px 36px rgba(0,0,0,0.55); cursor: pointer; }
                """,
                body = """<div class="c3d" id="c3d"><div style="display:flex;justify-content:space-between;font-family:monospace;font-size:10px;color:#FF5500"><span>TITANIUM SPEC</span><span>3D TILT</span></div><div style="font-family:monospace;font-size:16px;font-weight:800">4820 •••• 9012</div></div>""",
                js = """var c=document.getElementById('c3d'); function tilt(x,y){ var r=c.getBoundingClientRect(); var dx=(x-r.left)/r.width-0.5; var dy=(y-r.top)/r.height-0.5; c.style.transform='perspective(500px) rotateX('+(-dy*24)+'deg) rotateY('+(dx*24)+'deg) scale(1.04)'; } c.addEventListener('pointermove',function(e){tilt(e.clientX,e.clientY);}); c.addEventListener('pointerdown',function(e){tilt(e.clientX,e.clientY);}); c.addEventListener('pointerleave',function(){c.style.transform='';});"""
            )
        ),

        // 06. LISTS, CARDS & SCROLL
        MotionLabEntry(
            id = "list_accordion_grid",
            code = "M-17",
            name = "Smooth CSS Grid Accordion Expand",
            domain = MotionDomain.LISTS_SCROLL,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 280,
            curveSpec = "cubic-bezier(0.25, 0.9, 0.3, 1)",
            triggerType = "Row Click / Tap",
            technicalDetails = "Animates height smoothly to intrinsic `auto` height without JavaScript measurement by interpolating `grid-template-rows: 0fr -> 1fr` while rotating the chevron 180deg.",
            cssCode = """.body { display: grid; grid-template-rows: 0fr; transition: grid-template-rows 280ms cubic-bezier(0.25,0.9,0.3,1); }
.item.open .body { grid-template-rows: 1fr; }""",
            demoHtml = wrapDemo(
                title = "TAP ROW TO EXPAND",
                css = """
                    .acc { width: 252px; background: #14171D; border: 1px solid #2A303D; border-radius: 9px; padding: 13px 14px; cursor: pointer; }
                    .hdr { display: flex; justify-content: space-between; font-family: monospace; font-size: 12px; font-weight: 700; }
                    .chv { color: #FF5500; transition: transform 260ms ease; }
                    .acc.open .chv { transform: rotate(180deg); }
                    .bd { display: grid; grid-template-rows: 0fr; transition: grid-template-rows 280ms cubic-bezier(0.25,0.9,0.3,1); }
                    .acc.open .bd { grid-template-rows: 1fr; }
                    .inner { overflow: hidden; font-size: 12px; color: #8C94A6; line-height: 1.45; }
                """,
                body = """<div class="acc open" onclick="this.classList.toggle('open')"><div class="hdr"><span>TYPOGRAPHY SPEC</span><span class="chv">▾</span></div><div class="bd"><div class="inner"><div style="padding-top:10px">Display: Space Grotesk 700<br/>Body: Plus Jakarta Sans 500<br/>Mono: JetBrains Mono 400</div></div></div></div>"""
            )
        ),
        MotionLabEntry(
            id = "list_swipe_tray",
            code = "M-18",
            name = "Swipe-to-Action Reveal Row",
            domain = MotionDomain.LISTS_SCROLL,
            platform = MotionPlatform.MOBILE,
            durationMs = 260,
            curveSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            triggerType = "Horizontal Swipe / Tap Toggle",
            technicalDetails = "Foreground row glides cleanly left (`translateX(-92px)`) to expose color-coded Archive and Delete action buttons anchored beneath without disturbing list vertical rhythm.",
            cssCode = """.fg { transition: transform 260ms cubic-bezier(0.22,1,0.36,1); }
.row.swiped .fg { transform: translateX(-92px); }""",
            demoHtml = wrapDemo(
                title = "TAP ROW TO REVEAL TRAY",
                css = """
                    .wrap { width: 256px; height: 58px; border-radius: 9px; overflow: hidden; position: relative; border: 1px solid #2A303D; }
                    .bg { position: absolute; inset: 0; display: flex; justify-content: flex-end; }
                    .act { width: 46px; display: flex; align-items: center; justify-content: center; font-family: monospace; font-size: 10px; font-weight: 800; }
                    .fg { position: absolute; inset: 0; background: #14171D; padding: 0 14px; display: flex; align-items: center; justify-content: space-between; cursor: pointer; transition: transform 260ms cubic-bezier(0.22,1,0.36,1); }
                    .wrap.sw .fg { transform: translateX(-92px); }
                """,
                body = """<div class="wrap sw" onclick="this.classList.toggle('sw')"><div class="bg"><div class="act" style="background:#00E5A0;color:#041A12">PIN</div><div class="act" style="background:#FF4D4F;color:#fff">DEL</div></div><div class="fg"><span style="font-size:13px;font-weight:600">Design Spec #14</span><span style="font-family:monospace;font-size:10px;color:#8C94A6">← SWIPE</span></div></div>"""
            )
        ),

        // 07. LOADERS & FEEDBACK
        MotionLabEntry(
            id = "load_skeleton_shimmer",
            code = "M-19",
            name = "Skeleton Diagonal Shimmer Sweep",
            domain = MotionDomain.LOADERS_PROGRESS,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 1250,
            curveSpec = "linear infinite",
            triggerType = "Async Content Fetch",
            technicalDetails = "Diagonal 110deg specular highlight sweeps continuously across structural card placeholders, reducing perceived wait time by previewing exact content geometry before data resolves.",
            cssCode = """.skel {
  background: linear-gradient(110deg, #14171D 25%, #232834 50%, #14171D 75%);
  background-size: 220% 100%;
  animation: sweep 1250ms linear infinite;
}""",
            demoHtml = wrapDemo(
                title = "LIVE 60FPS SHIMMER",
                css = """
                    @keyframes swp { 0%{background-position:200% 0} 100%{background-position:-200% 0} }
                    .sk { border-radius: 7px; background: linear-gradient(110deg,#14171D 25%,#262C3A 50%,#14171D 75%); background-size: 220% 100%; animation: swp 1250ms linear infinite; }
                """,
                body = """<div style="width:240px;display:flex;flex-direction:column;gap:10px"><div class="sk" style="height:64px"></div><div class="sk" style="height:16px;width:72%"></div><div class="sk" style="height:14px;width:48%"></div></div>"""
            )
        ),
        MotionLabEntry(
            id = "load_svg_check",
            code = "M-20",
            name = "SVG Vector Checkmark Draw",
            domain = MotionDomain.LOADERS_PROGRESS,
            platform = MotionPlatform.CROSS_PLATFORM,
            durationMs = 420,
            curveSpec = "cubic-bezier(0.22, 1, 0.36, 1)",
            triggerType = "Payment / Task Completion",
            technicalDetails = "Animates `stroke-dashoffset` from full path length to 0 inside a crisp expanding ring, delivering unmistakable tactile completion feedback.",
            cssCode = """path { stroke-dasharray: 48; stroke-dashoffset: 48; animation: draw 420ms cubic-bezier(0.22,1,0.36,1) forwards; }""",
            demoHtml = wrapDemo(
                title = "TAP TO REPLAY STROKE",
                css = """
                    @keyframes drw { to { stroke-dashoffset: 0; } }
                    .ring { width: 72px; height: 72px; border-radius: 50%; background: rgba(0,229,160,0.12); border: 2px solid #00E5A0; display: flex; align-items: center; justify-content: center; cursor: pointer; }
                    .chk { stroke-dasharray: 48; stroke-dashoffset: 48; animation: drw 420ms cubic-bezier(0.22,1,0.36,1) forwards; }
                """,
                body = """<div class="ring" onclick="rep()"><svg width="34" height="34" viewBox="0 0 36 36"><path id="cp" class="chk" d="M8 18 L15 25 L28 11" fill="none" stroke="#00E5A0" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round"/></svg></div>""",
                js = """function rep(){ var p=document.getElementById('cp'); p.style.animation='none'; void p.offsetWidth; p.style.animation=''; }"""
            )
        )
    )

    fun byDomain(domain: MotionDomain?): List<MotionLabEntry> =
        if (domain == null) entries else entries.filter { it.domain == domain }
}
