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
            val cacheFile = File(context.filesDir, CACHE_FILE)
            if (!forceRefresh && cacheFile.exists() && cacheFile.length() > 1000L) {
                val cached = runCatching {
                    json.decodeFromString(ListSerializer(GalaxyItem.serializer()), cacheFile.readText())
                }.getOrNull()
                if (!cached.isNullOrEmpty()) {
                    return@runCatching cached
                }
            }

            val request = Request.Builder()
                .url("https://api.github.com/repos/uiverse-io/galaxy/git/trees/main?recursive=1")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Morphic-Android-v2")
                .build()

            client.newCall(request).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("GitHub API ${resp.code}: ${body.take(160)}")
                }
                val root = json.parseToJsonElement(body).jsonObject
                val tree = root["tree"]?.jsonArray
                    ?: throw IllegalStateException("Empty GitHub tree payload")

                val items = ArrayList<GalaxyItem>(4000)
                for (node in tree) {
                    val obj = node.jsonObject
                    val type = obj["type"]?.jsonPrimitive?.content ?: continue
                    if (type != "blob") continue
                    val path = obj["path"]?.jsonPrimitive?.content ?: continue
                    if (!path.endsWith(".html", ignoreCase = true)) continue
                    val slash = path.indexOf('/')
                    if (slash <= 0) continue

                    val rawCategory = path.substring(0, slash)
                    val fileName = path.substring(slash + 1).removeSuffix(".html")
                    val underscore = fileName.indexOf('_')
                    val author = if (underscore > 0) fileName.substring(0, underscore) else "uiverse"
                    val slug = if (underscore > 0) fileName.substring(underscore + 1) else fileName
                    val cleanTitle = slug
                        .split('-')
                        .filter { it.isNotBlank() }
                        .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

                    items.add(
                        GalaxyItem(
                            path = path,
                            category = normalizeCategory(rawCategory),
                            author = author,
                            slug = slug,
                            displayTitle = cleanTitle.ifBlank { fileName }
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
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Morphic-Android-v2")
                .build()

            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful || raw.isBlank()) {
                    throw IllegalStateException("Fetch failed (${resp.code})")
                }

                val tags = extractTags(raw)
                val keyframes = Regex("@keyframes\\s+([A-Za-z0-9_-]+)")
                    .findAll(raw).map { it.groupValues[1] }.distinct().take(6).toList()
                val durations = Regex("\\b(\\d+(?:\\.\\d+)?(?:ms|s))\\b")
                    .findAll(raw).map { it.groupValues[1] }.distinct().take(6).toList()
                val curves = Regex("(cubic-bezier\\([^)]+\\)|ease-in-out|ease-out|ease-in|linear)")
                    .findAll(raw).map { it.groupValues[1] }.distinct().take(4).toList()

                val snippet = GalaxyLoadedSnippet(
                    item = item,
                    rawHtml = raw,
                    tags = tags,
                    detectedAnimations = keyframes,
                    detectedDurations = durations,
                    detectedCurves = curves
                )
                synchronized(snippetCache) {
                    if (snippetCache.size > 60) {
                        val firstKey = snippetCache.keys.firstOrNull()
                        if (firstKey != null) snippetCache.remove(firstKey)
                    }
                    snippetCache[item.path] = snippet
                }
                snippet
            }
        }
    }

    fun buildLivePreviewDocument(rawSnippet: String, darkStage: Boolean): String {
        val bg = if (darkStage) "#0D0F13" else "#F3F4F6"
        val fg = if (darkStage) "#EEF1F6" else "#111827"
        val gridDot = if (darkStage) "rgba(255,255,255,0.06)" else "rgba(0,0,0,0.08)"
        val needsTailwind = rawSnippet.contains("class=\"") && (
            rawSnippet.contains("bg-") || rawSnippet.contains("flex ") ||
                rawSnippet.contains("rounded-") || rawSnippet.contains("px-") ||
                rawSnippet.contains("hover:")
        )
        val twTag = if (needsTailwind) """<script src="https://cdn.tailwindcss.com"></script>""" else ""

        // Extract <style> blocks vs body markup cleanly
        val styleRegex = Regex("<style[^>]*>([\\s\\S]*?)</style>", RegexOption.IGNORE_CASE)
        val extractedStyles = styleRegex.findAll(rawSnippet).map { it.groupValues[1] }.joinToString("\n")
        val cleanedBody = rawSnippet
            .replace(styleRegex, "")
            .replace(Regex("<!--([\\s\\S]*?)-->"), "")
            .trim()

        return """
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.5" />
$twTag
<style>
  *, *::before, *::after { box-sizing: border-box; }
  html, body {
    margin: 0; padding: 0; width: 100%; height: 100%;
    background-color: $bg;
    background-image: radial-gradient($gridDot 1px, transparent 1px);
    background-size: 16px 16px;
    color: $fg;
    font-family: -apple-system, BlinkMacSystemFont, 'Inter', sans-serif;
    display: flex; align-items: center; justify-content: center;
    overflow: auto;
  }
  .morphic-stage-wrap {
    display: flex; align-items: center; justify-content: center;
    padding: 24px; min-width: 100%; min-height: 100%;
  }
  $extractedStyles
</style>
</head>
<body>
  <div class="morphic-stage-wrap">
    $cleanedBody
  </div>
</body>
</html>
""".trimIndent()
    }

    private fun extractTags(raw: String): List<String> {
        val m = Regex("Tags:\\s*([^\\n\\r-]+)", RegexOption.IGNORE_CASE).find(raw) ?: return emptyList()
        return m.groupValues[1]
            .replace("-->", "")
            .split(',')
            .map { it.trim() }
            .filter { it.isNotBlank() && it.length <= 24 }
            .take(8)
    }

    private fun normalizeCategory(raw: String): String = when (raw.lowercase()) {
        "buttons" -> "Buttons"
        "loaders" -> "Loaders"
        "toggle-switches" -> "Toggle Switches"
        "cards" -> "Cards"
        "inputs" -> "Inputs"
        "checkboxes" -> "Checkboxes"
        "forms" -> "Forms"
        "tooltips" -> "Tooltips"
        "notifications" -> "Notifications"
        "radio-buttons" -> "Radio Buttons"
        "patterns" -> "Patterns"
        else -> raw.replace('-', ' ').replaceFirstChar { it.uppercase() }
    }

    companion object {
        private const val CACHE_FILE = "uiverse_galaxy_tree_v1.json"
    }
}
