package com.morphic.studio.data.engine

object MorphicBridgeScript {

    fun injectIntoHtml(rawHtml: String): String {
        val runtimeBlock = """
<style id="morphic-inspector-style">
  #morphic-inspect-box {
    position: fixed;
    pointer-events: none;
    z-index: 999990;
    border: 2px solid #F6AD55;
    border-radius: 10px;
    background: rgba(246, 173, 85, 0.10);
    box-shadow: 0 0 0 3px rgba(246, 173, 85, 0.22), 0 6px 20px rgba(0, 0, 0, 0.45);
    transition: all 140ms cubic-bezier(0.22, 1, 0.36, 1);
    display: none;
  }
  #morphic-inspect-tag {
    position: fixed;
    pointer-events: none;
    z-index: 999991;
    background: #F6AD55;
    color: #1A1002;
    font-family: 'JetBrains Mono', monospace;
    font-size: 10px;
    font-weight: 700;
    letter-spacing: 0.4px;
    padding: 3px 8px;
    border-radius: 6px;
    white-space: nowrap;
    max-width: 240px;
    overflow: hidden;
    text-overflow: ellipsis;
    box-shadow: 0 4px 12px rgba(0,0,0,0.4);
    display: none;
  }
  @keyframes morphicPatchFlash {
    0% { box-shadow: 0 0 0 0 rgba(246,173,85,0.85), 0 0 0 2px #F6AD55; }
    60% { box-shadow: 0 0 0 12px rgba(246,173,85,0.0), 0 0 0 2px #4FD1C5; }
    100% { box-shadow: none; }
  }
  .morphic-patch-flash {
    animation: morphicPatchFlash 680ms cubic-bezier(0.22, 1, 0.36, 1) !important;
  }
</style>
<script id="morphic-inspector-runtime">
(function() {
  if (window.__morphicRuntimeReady) return;
  window.__morphicRuntimeReady = true;
  window.__morphicMode = 'INTERACT';
  window.__morphicSelectedId = null;

  function ensureOverlayNodes() {
    var box = document.getElementById('morphic-inspect-box');
    if (!box) {
      box = document.createElement('div');
      box.id = 'morphic-inspect-box';
      document.body.appendChild(box);
    }
    var tag = document.getElementById('morphic-inspect-tag');
    if (!tag) {
      tag = document.createElement('div');
      tag.id = 'morphic-inspect-tag';
      document.body.appendChild(tag);
    }
    return { box: box, tag: tag };
  }

  function inferType(el) {
    var explicit = el.getAttribute('data-morphic-type');
    if (explicit) return explicit;
    var tag = el.tagName.toLowerCase();
    if (tag === 'button' || el.getAttribute('role') === 'button') return 'button';
    if (tag === 'input' || tag === 'textarea' || tag === 'select') return 'input';
    if (tag === 'nav' || el.className.toString().toLowerCase().indexOf('nav') !== -1) return 'navbar';
    if (tag === 'header') return 'header';
    if (el.getAttribute('role') === 'dialog') return 'dialog';
    if (tag === 'h1' || tag === 'h2' || tag === 'h3' || tag === 'p' || tag === 'span') return 'text';
    return 'card';
  }

  function autoTagElements() {
    var counter = 1;
    var candidates = document.querySelectorAll('button, a, input, nav, header, section, article, [role="dialog"], [data-morphic-id], .card, .btn, .dialog-card, .toast, .bento-tile, .row-item');
    candidates.forEach(function(el) {
      if (el.id === 'morphic-inspect-box' || el.id === 'morphic-inspect-tag') return;
      if (!el.getAttribute('data-morphic-id')) {
        el.setAttribute('data-morphic-id', 'el-' + (counter++));
      }
      if (!el.getAttribute('data-morphic-type')) {
        el.setAttribute('data-morphic-type', inferType(el));
      }
      if (!el.getAttribute('data-morphic-label')) {
        var txt = (el.innerText || el.getAttribute('placeholder') || el.getAttribute('aria-label') || el.tagName).trim().replace(/\s+/g, ' ');
        el.setAttribute('data-morphic-label', txt.slice(0, 32) || el.getAttribute('data-morphic-type'));
      }
    });
  }

  function resolveInspectable(target) {
    var cur = target;
    while (cur && cur !== document.body && cur !== document.documentElement) {
      if (cur.id === 'morphic-inspect-box' || cur.id === 'morphic-inspect-tag') return null;
      if (cur.getAttribute && cur.getAttribute('data-morphic-id')) {
        return cur;
      }
      cur = cur.parentElement;
    }
    return null;
  }

  function drawHighlight(el) {
    var nodes = ensureOverlayNodes();
    if (!el) {
      nodes.box.style.display = 'none';
      nodes.tag.style.display = 'none';
      return;
    }
    var r = el.getBoundingClientRect();
    nodes.box.style.display = 'block';
    nodes.box.style.left = Math.max(2, r.left - 3) + 'px';
    nodes.box.style.top = Math.max(2, r.top - 3) + 'px';
    nodes.box.style.width = (r.width + 6) + 'px';
    nodes.box.style.height = (r.height + 6) + 'px';

    var type = (el.getAttribute('data-morphic-type') || 'element').toUpperCase();
    var label = el.getAttribute('data-morphic-label') || el.getAttribute('data-morphic-id');
    nodes.tag.textContent = type + ' • "' + label + '"';
    nodes.tag.style.display = 'block';
    var tagTop = r.top - 26;
    if (tagTop < 6) tagTop = r.bottom + 6;
    nodes.tag.style.left = Math.max(6, Math.min(window.innerWidth - 220, r.left)) + 'px';
    nodes.tag.style.top = tagTop + 'px';
  }

  window.__morphicSetMode = function(mode) {
    window.__morphicMode = mode;
    autoTagElements();
    if (mode !== 'INSPECT_EDIT') {
      window.__morphicSelectedId = null;
      drawHighlight(null);
    }
  };

  window.__morphicClearSelection = function() {
    window.__morphicSelectedId = null;
    drawHighlight(null);
  };

  window.__morphicPatchElement = function(morphicId, patchedHtml, updatedCss, updatedJs) {
    try {
      if (updatedCss && updatedCss.trim().length > 0) {
        var styleId = 'morphic-patch-css-' + morphicId;
        var existingStyle = document.getElementById(styleId);
        if (!existingStyle) {
          existingStyle = document.createElement('style');
          existingStyle.id = styleId;
          document.head.appendChild(existingStyle);
        }
        existingStyle.textContent = updatedCss;
      }

      var target = document.querySelector('[data-morphic-id="' + morphicId + '"]');
      if (target && patchedHtml && patchedHtml.trim().length > 0) {
        var tpl = document.createElement('template');
        tpl.innerHTML = patchedHtml.trim();
        var replacement = tpl.content.firstElementChild;
        if (replacement) {
          if (!replacement.getAttribute('data-morphic-id')) {
            replacement.setAttribute('data-morphic-id', morphicId);
          }
          if (!replacement.getAttribute('data-morphic-type')) {
            replacement.setAttribute('data-morphic-type', target.getAttribute('data-morphic-type') || 'element');
          }
          if (!replacement.getAttribute('data-morphic-label')) {
            replacement.setAttribute('data-morphic-label', target.getAttribute('data-morphic-label') || morphicId);
          }
          target.replaceWith(replacement);
          target = replacement;
        }
      }

      if (updatedJs && updatedJs.trim().length > 0) {
        try {
          (new Function('el', 'morphicId', updatedJs))(target, morphicId);
        } catch (jsErr) {
          console.error('Patch JS error:', jsErr);
        }
      }

      if (target) {
        target.classList.remove('morphic-patch-flash');
        void target.offsetWidth;
        target.classList.add('morphic-patch-flash');
        if (window.__morphicMode === 'INSPECT_EDIT') {
          drawHighlight(target);
        }
      }
      return 'OK';
    } catch (e) {
      return 'ERR:' + e.message;
    }
  };

  window.__morphicTrigger = function(action) {
    if (typeof window.__morphicHandleDemo === 'function') {
      window.__morphicHandleDemo(action);
      return;
    }
    if (action === 'dialog') {
      var dlg = document.querySelector('[data-morphic-type="dialog"], [role="dialog"], .dialog-backdrop');
      if (dlg) dlg.classList.add('open');
    } else if (action === 'toast') {
      var t = document.querySelector('[data-morphic-type="popup"], .toast');
      if (t) {
        t.classList.add('show');
        setTimeout(function() { t.classList.remove('show'); }, 2600);
      }
    } else if (action === 'replay') {
      document.body.style.opacity = '0';
      document.body.style.transform = 'scale(0.94)';
      setTimeout(function() {
        document.body.style.transition = 'all 420ms cubic-bezier(0.22, 1, 0.36, 1)';
        document.body.style.opacity = '1';
        document.body.style.transform = 'scale(1)';
      }, 30);
    }
  };

  document.addEventListener('click', function(e) {
    if (window.__morphicMode !== 'INSPECT_EDIT') return;
    var el = resolveInspectable(e.target);
    if (!el) return;
    e.preventDefault();
    e.stopPropagation();

    window.__morphicSelectedId = el.getAttribute('data-morphic-id');
    drawHighlight(el);

    var cs = window.getComputedStyle(el);
    var summary = 'bg:' + cs.backgroundColor + ' | radius:' + cs.borderRadius + ' | border:' + cs.border + ' | anim:' + cs.animationName;
    var payload = JSON.stringify({
      morphicId: el.getAttribute('data-morphic-id'),
      morphicType: el.getAttribute('data-morphic-type') || inferType(el),
      morphicLabel: el.getAttribute('data-morphic-label') || 'Element',
      outerHtml: el.outerHTML.slice(0, 3200),
      computedSummary: summary
    });
    if (window.MorphicBridge && typeof window.MorphicBridge.onElementSelected === 'function') {
      window.MorphicBridge.onElementSelected(payload);
    }
  }, true);

  window.addEventListener('scroll', function() {
    if (window.__morphicMode === 'INSPECT_EDIT' && window.__morphicSelectedId) {
      var el = document.querySelector('[data-morphic-id="' + window.__morphicSelectedId + '"]');
      if (el) drawHighlight(el);
    }
  }, true);

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', autoTagElements);
  } else {
    autoTagElements();
  }
})();
</script>
""".trimIndent()

        return when {
            rawHtml.contains("</body>", ignoreCase = true) -> {
                val idx = rawHtml.lastIndexOf("</body>", ignoreCase = true)
                rawHtml.substring(0, idx) + "\n" + runtimeBlock + "\n" + rawHtml.substring(idx)
            }
            else -> rawHtml + "\n" + runtimeBlock
        }
    }
}
