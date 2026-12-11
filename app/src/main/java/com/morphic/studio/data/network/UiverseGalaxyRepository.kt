package com.morphic.studio.data.network

import android.content.Context
import com.morphic.studio.data.model.GalaxyItem
import com.morphic.studio.data.model.GalaxyLoadedSnippet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class UiverseGalaxyRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val snippetCache = LinkedHashMap<String, GalaxyLoadedSnippet>()

    suspend fun loadCatalog(forceRefresh: Boolean = false): Result<List<GalaxyItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheFile = File(context.filesDir, "uiverse_galaxy_v3.json")
            if (!forceRefresh && cacheFile.exists() && cacheFile.length() > 1000L) {
                val cached = runCatching {
                    json.decodeFromString(ListSerializer(GalaxyItem.serializer()), cacheFile.readText())
                }.getOrNull()
                if (!cached.isNullOrEmpty()) return@runCatching cached
            }

            val req = Request.Builder()
                .url("https://api.github.com/repos/uiverse-io/galaxy/git/trees/main?recursive=1")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Morphic-Android-v3")
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("GitHub API ${resp.code}")
                val tree = json.parseToJsonElement(body).jsonObject["tree"]?.jsonArray
                    ?: throw IllegalStateException("Empty repository tree")

                val items = ArrayList<GalaxyItem>(4000)
                for (node in tree) {
                    val obj = node.jsonObject
                    if (obj["type"]?.jsonPrimitive?.content != "blob") continue
                    val path = obj["path"]?.jsonPrimitive?.content ?: continue
                    if (!path.endsWith(".html", ignoreCase = true)) continue
                    val slash = path.indexOf('/')
                    if (slash <= 0) continue

                    val rawCat = path.substring(0, slash)
                    val file = path.substring(slash + 1).removeSuffix(".html")
                    val under = file.indexOf('_')
                    val author = if (under > 0) file.substring(0, under) else "uiverse"
                    val slug = if (under > 0) file.substring(under + 1) else file
                    val title = slug.split('-').filter { it.isNotBlank() }
                        .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

                    items.add(
                        GalaxyItem(
                            path = path,
                            category = normalizeCategory(rawCat),
                            author = author,
                            slug = slug,
                            displayTitle = title.ifBlank { file }
                        )
                    )
                }

                if (items.isNotEmpty()) {
                    runCatching {
                        cacheFile.writeText(json.encodeToString(ListSerializer(GalaxyItem.serializer()), items))
                    }
                }
                items
            }
        }
    }

    suspend fun fetchSnippet(item: GalaxyItem): Result<GalaxyLoadedSnippet> = withContext(Dispatchers.IO) {
        synchronized(snippetCache) {
            snippetCache[item.path]?.let { return@withContext Result.success(it) }
        }
        runCatching {
            val encodedPath = item.path.split('/').joinToString("/") { seg ->
                URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
            }
            val url = "https://raw.githubusercontent.com/uiverse-io/galaxy/main/$encodedPath"
            val req = Request.Builder().url(url).header("User-Agent", "Morphic-Android-v3").build()

            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful || raw.isBlank()) throw IllegalStateException("HTTP ${resp.code}")

                val keyframes = Regex("@keyframes\\s+([A-Za-z0-9_-]+)")
                    .findAll(raw).map { it.groupValues[1] }.distinct().take(5).toList()
                val durations = Regex("\\b(\\d+(?:\\.\\d+)?(?:ms|s))\\b")
                    .findAll(raw).map { it.groupValues[1] }.distinct().take(5).toList()
                val curves = Regex("(cubic-bezier\\([^)]+\\)|ease-in-out|ease-out|ease-in|linear)")
                    .findAll(raw).map { it.groupValues[1] }.distinct().take(3).toList()

                val loaded = GalaxyLoadedSnippet(item, raw, keyframes, durations, curves)
                synchronized(snippetCache) {
                    if (snippetCache.size > 60) snippetCache.remove(snippetCache.keys.first())
                    snippetCache[item.path] = loaded
                }
                loaded
            }
        }
    }

    fun buildStageHtml(rawSnippet: String, darkStage: Boolean): String {
        val bg = if (darkStage) "#0D0F14" else "#F4F5F8"
        val fg = if (darkStage) "#EFF1F5" else "#111318"
        val dot = if (darkStage) "rgba(255,255,255,0.06)" else "rgba(0,0,0,0.08)"

        val styleRegex = Regex("<style[^>]*>([\\s\\S]*?)</style>", RegexOption.IGNORE_CASE)
        val styles = styleRegex.findAll(rawSnippet).map { it.groupValues[1] }.joinToString("\n")
        val bodyHtml = rawSnippet
            .replace(styleRegex, "")
            .replace(Regex("<!--([\\s\\S]*?)-->"), "")
            .trim()

        // Always include Tailwind Play CDN safely if HTML uses utility classes
        val usesTw = bodyHtml.contains("class=\"") && (
            bodyHtml.contains("bg-") || bodyHtml.contains("flex") ||
                bodyHtml.contains("rounded-") || bodyHtml.contains("w-") ||
                bodyHtml.contains("h-") || bodyHtml.contains("text-")
        )
        val twScript = if (usesTw) """<script src="https://cdn.tailwindcss.com"></script>""" else ""

        return """
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=2.0" />
$twScript
<style>
  *, *::before, *::after { box-sizing: border-box; }
  html, body {
    margin: 0; padding: 0;
    width: 100%; height: 100vh;
    background-color: $bg;
    background-image: radial-gradient($dot 1px, transparent 1px);
    background-size: 16px 16px;
    color: $fg;
    font-family: -apple-system, BlinkMacSystemFont, 'Inter', sans-serif;
    display: flex; align-items: center; justify-content: center;
    overflow: hidden;
  }
  #stage-root {
    display: flex; align-items: center; justify-content: center;
    padding: 20px;
    transform-origin: center center;
  }
  $styles
</style>
</head>
<body>
  <div id="stage-root">$bodyHtml</div>
  <script>
    window.addEventListener('load', function() {
      var root = document.getElementById('stage-root');
      if (!root) return;
      var r = root.getBoundingClientRect();
      var vw = window.innerWidth - 28;
      var vh = window.innerHeight - 28;
      if (r.width > vw || r.height > vh) {
        var scale = Math.min(vw / r.width, vh / r.height, 1);
        root.style.transform = 'scale(' + scale.toFixed(3) + ')';
      }
    });
  </script>
</body>
</html>
""".trimIndent()
    }

    private fun normalizeCategory(raw: String): String = when (raw.lowercase()) {
        "buttons" -> "Buttons"
        "loaders" -> "Loaders"
        "toggle-switches" -> "Switches"
        "cards" -> "Cards"
        "inputs" -> "Inputs"
        "checkboxes" -> "Checkboxes"
        "forms" -> "Forms"
        "tooltips" -> "Tooltips"
        "notifications" -> "Toasts"
        "radio-buttons" -> "Radios"
        "patterns" -> "Patterns"
        else -> raw.replace('-', ' ').replaceFirstChar { it.uppercase() }
    }
}
