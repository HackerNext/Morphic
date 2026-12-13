package com.morphic.studio.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.morphic.studio.data.catalog.DesignCatalog
import com.morphic.studio.data.engine.DesignDeconstructorEngine
import com.morphic.studio.data.model.AppTab
import com.morphic.studio.data.model.DesignDossier
import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.data.model.DesignStyleSpec
import com.morphic.studio.data.model.GalaxyItem
import com.morphic.studio.data.model.GalaxyLoadedSnippet
import com.morphic.studio.data.model.GeminiModelOption
import com.morphic.studio.data.model.MotionCategory
import com.morphic.studio.data.model.MotionTab
import com.morphic.studio.data.model.MotionWebPortal
import com.morphic.studio.data.model.NativeMotionSpec
import com.morphic.studio.data.model.SavedBookmark
import com.morphic.studio.data.model.StylesSubTab
import com.morphic.studio.data.network.UiverseGalaxyRepository
import com.morphic.studio.data.storage.MorphicStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class MorphicV4State(
    val activeTab: AppTab = AppTab.DESIGNS,

    // Tab 1: Designs Home
    val activeSource: DesignSource = DesignSource.BEHANCE,
    val activeTopicLabel: String = "Trending",
    val searchQuery: String = "",
    val feedUrl: String = DesignSource.BEHANCE.homeUrl,
    val feedLoadToken: Long = 1L,
    val currentBrowserUrl: String = DesignSource.BEHANCE.homeUrl,
    val currentBrowserTitle: String = "Behance",

    // Tab 2: Motion
    val motionTab: MotionTab = MotionTab.INTERACTIVE,
    val selectedMotionCategory: MotionCategory = MotionCategory.ALL,
    val activeNativeMotion: NativeMotionSpec? = null,

    val galaxyItems: List<GalaxyItem> = emptyList(),
    val galaxyLoading: Boolean = false,
    val galaxyError: String? = null,
    val galaxySelectedCategory: String = "All",
    val galaxySearchQuery: String = "",
    val galaxyVisibleLimit: Int = 60,
    val activeGalaxyItem: GalaxyItem? = null,
    val activeGalaxySnippet: GalaxyLoadedSnippet? = null,
    val galaxySnippetLoading: Boolean = false,
    val galaxyDarkStage: Boolean = true,

    val activeMotionPortal: MotionWebPortal = MotionWebPortal.LOTTIEFILES,
    val motionWebQuery: String = "",
    val motionWebUrl: String = MotionWebPortal.LOTTIEFILES.homeUrl,
    val motionWebToken: Long = 1L,

    // Tab 3: Styles & Vault
    val stylesSubTab: StylesSubTab = StylesSubTab.SYSTEMS,
    val inspectedStyleSpec: DesignStyleSpec? = null,
    val isAnalyzingScreen: Boolean = false,
    val activeDossier: DesignDossier? = null,
    val savedDossiers: List<DesignDossier> = emptyList(),
    val savedBookmarks: List<SavedBookmark> = emptyList(),

    // Settings, Key Testing & Toast
    val apiKey: String = "",
    val selectedModel: GeminiModelOption = GeminiModelOption.GEMINI_4_HYDROGEN,
    val isTestingKey: Boolean = false,
    val keyTestResult: Pair<Boolean, String>? = null,
    val toastMessage: String? = null
) {
    val galaxyCategories: List<Pair<String, Int>>
        get() {
            if (galaxyItems.isEmpty()) return listOf("All" to 0)
            val counts = galaxyItems.groupingBy { it.category }.eachCount()
            return listOf("All" to galaxyItems.size) + counts.entries.sortedByDescending { it.value }.map { it.key to it.value }
        }

    val filteredGalaxyItems: List<GalaxyItem>
        get() {
            val q = galaxySearchQuery.trim()
            return galaxyItems.filter { item ->
                val catOk = galaxySelectedCategory == "All" || item.category == galaxySelectedCategory
                val qOk = q.isEmpty() || item.displayTitle.contains(q, true) || item.author.contains(q, true) || item.category.contains(q, true)
                catOk && qOk
            }
        }
}

class MorphicViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = MorphicStorage(application)
    val galaxyRepo = UiverseGalaxyRepository(application)
    private val deconstructor = DesignDeconstructorEngine()

    private val _uiState = MutableStateFlow(
        MorphicV4State(
            apiKey = storage.getApiKey(),
            selectedModel = storage.getSelectedModel(),
            savedDossiers = storage.loadDossiers(),
            savedBookmarks = storage.loadBookmarks()
        )
    )
    val uiState: StateFlow<MorphicV4State> = _uiState.asStateFlow()

    init {
        syncGalaxy(false)
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
        if (tab == AppTab.MOTION && _uiState.value.galaxyItems.isEmpty() && !_uiState.value.galaxyLoading) {
            syncGalaxy(false)
        }
    }

    fun updateSearchQuery(q: String) { _uiState.update { it.copy(searchQuery = q) } }

    fun submitDesignSearch(query: String, source: DesignSource = _uiState.value.activeSource) {
        val url = DesignCatalog.buildDesignUrl(source, query)
        _uiState.update {
            it.copy(
                activeTab = AppTab.DESIGNS,
                inspectedStyleSpec = null,
                activeSource = source,
                searchQuery = query,
                activeTopicLabel = if (query.isBlank()) "Trending" else "Custom",
                feedUrl = url,
                currentBrowserUrl = url,
                currentBrowserTitle = source.title,
                feedLoadToken = System.currentTimeMillis()
            )
        }
    }

    fun selectQuickTopic(label: String) {
        val topic = DesignCatalog.quickTopics.firstOrNull { it.label == label } ?: return
        val src = _uiState.value.activeSource
        val url = DesignCatalog.buildDesignUrl(src, topic.query)
        _uiState.update {
            it.copy(
                activeTopicLabel = topic.label,
                searchQuery = topic.query,
                feedUrl = url,
                currentBrowserUrl = url,
                feedLoadToken = System.currentTimeMillis()
            )
        }
    }

    fun switchDesignSource(source: DesignSource) {
        val url = DesignCatalog.buildDesignUrl(source, _uiState.value.searchQuery)
        _uiState.update {
            it.copy(
                activeSource = source,
                feedUrl = url,
                currentBrowserUrl = url,
                currentBrowserTitle = source.title,
                feedLoadToken = System.currentTimeMillis()
            )
        }
    }

    fun openBookmarkedUrl(url: String, title: String) {
        _uiState.update {
            it.copy(
                activeTab = AppTab.DESIGNS,
                feedUrl = url,
                currentBrowserUrl = url,
                currentBrowserTitle = title,
                feedLoadToken = System.currentTimeMillis()
            )
        }
    }

    fun onBrowserNavigated(url: String, title: String?) {
        _uiState.update {
            it.copy(
                currentBrowserUrl = url,
                currentBrowserTitle = title?.takeIf { t -> t.isNotBlank() } ?: it.activeSource.title
            )
        }
    }

    fun bookmarkCurrentPage() {
        val s = _uiState.value
        if (s.currentBrowserUrl.isBlank()) return
        if (s.savedBookmarks.any { it.url == s.currentBrowserUrl }) {
            postToast("Already saved")
            return
        }
        val bm = SavedBookmark(UUID.randomUUID().toString(), s.currentBrowserTitle.take(56), s.currentBrowserUrl, s.activeSource.title)
        val updated = listOf(bm) + s.savedBookmarks
        storage.saveBookmarks(updated)
        _uiState.update { it.copy(savedBookmarks = updated, toastMessage = "Saved to Vault") }
    }

    fun deleteBookmark(id: String) {
        val updated = _uiState.value.savedBookmarks.filterNot { it.id == id }
        storage.saveBookmarks(updated)
        _uiState.update { it.copy(savedBookmarks = updated) }
    }

    // Motion Tab
    fun selectMotionTab(tab: MotionTab) { _uiState.update { it.copy(motionTab = tab) } }
    fun selectMotionCategory(cat: MotionCategory) { _uiState.update { it.copy(selectedMotionCategory = cat) } }
    fun openNativeMotion(spec: NativeMotionSpec?) { _uiState.update { it.copy(activeNativeMotion = spec) } }

    fun syncGalaxy(force: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(galaxyLoading = true, galaxyError = null) }
            galaxyRepo.loadCatalog(force).fold(
                onSuccess = { list -> _uiState.update { it.copy(galaxyItems = list, galaxyLoading = false, galaxyVisibleLimit = 60) } },
                onFailure = { err -> _uiState.update { it.copy(galaxyLoading = false, galaxyError = err.message ?: "Sync error") } }
            )
        }
    }

    fun selectGalaxyCategory(cat: String) { _uiState.update { it.copy(galaxySelectedCategory = cat, galaxyVisibleLimit = 60) } }
    fun updateGalaxySearch(q: String) { _uiState.update { it.copy(galaxySearchQuery = q, galaxyVisibleLimit = 60) } }
    fun loadMoreGalaxy() { _uiState.update { it.copy(galaxyVisibleLimit = it.galaxyVisibleLimit + 60) } }

    fun openGalaxyItem(item: GalaxyItem) {
        _uiState.update { it.copy(activeGalaxyItem = item, activeGalaxySnippet = null, galaxySnippetLoading = true) }
        viewModelScope.launch {
            galaxyRepo.fetchSnippet(item).fold(
                onSuccess = { sn -> _uiState.update { it.copy(activeGalaxySnippet = sn, galaxySnippetLoading = false) } },
                onFailure = { _uiState.update { it.copy(galaxySnippetLoading = false, toastMessage = "Could not load animation") } }
            )
        }
    }

    fun closeGalaxyPreview() { _uiState.update { it.copy(activeGalaxyItem = null, activeGalaxySnippet = null) } }
    fun toggleGalaxyDark() { _uiState.update { it.copy(galaxyDarkStage = !it.galaxyDarkStage) } }

    fun switchMotionPortal(portal: MotionWebPortal) {
        val url = DesignCatalog.buildMotionWebUrl(portal, _uiState.value.motionWebQuery)
        _uiState.update { it.copy(activeMotionPortal = portal, motionWebUrl = url, motionWebToken = System.currentTimeMillis()) }
    }
    fun updateMotionWebQuery(q: String) { _uiState.update { it.copy(motionWebQuery = q) } }
    fun submitMotionWebSearch() {
        val s = _uiState.value
        val url = DesignCatalog.buildMotionWebUrl(s.activeMotionPortal, s.motionWebQuery)
        _uiState.update { it.copy(motionWebUrl = url, motionWebToken = System.currentTimeMillis()) }
    }

    // Styles & Vault
    fun selectStylesSubTab(tab: StylesSubTab) { _uiState.update { it.copy(stylesSubTab = tab) } }
    fun openStyleSpec(spec: DesignStyleSpec?) { _uiState.update { it.copy(inspectedStyleSpec = spec) } }

    fun analyzeBitmap(bitmap: Bitmap, sourceLabel: String, sourceUrl: String) {
        if (_uiState.value.isAnalyzingScreen) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingScreen = true) }
            val s = _uiState.value
            val dossier = deconstructor.analyzeDesignBitmap(bitmap, sourceLabel, sourceUrl, s.apiKey, s.selectedModel.modelId)
            val updated = listOf(dossier) + s.savedDossiers
            storage.saveDossiers(updated)
            _uiState.update { it.copy(isAnalyzingScreen = false, activeDossier = dossier, savedDossiers = updated) }
        }
    }

    fun analyzeImageUri(uri: Uri) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
            } ?: run {
                postToast("Unable to read image")
                return@launch
            }
            _uiState.update { it.copy(activeTab = AppTab.STYLES, stylesSubTab = StylesSubTab.SAVED) }
            analyzeBitmap(bmp, "Screenshot", "")
        }
    }

    fun openDossier(d: DesignDossier?) { _uiState.update { it.copy(activeDossier = d) } }
    fun deleteDossier(id: String) {
        val updated = _uiState.value.savedDossiers.filterNot { it.id == id }
        storage.saveDossiers(updated)
        _uiState.update { it.copy(savedDossiers = updated) }
    }

    // Settings & Live API Key Test
    fun testApiKey(key: String, model: GeminiModelOption) {
        if (_uiState.value.isTestingKey) return
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingKey = true, keyTestResult = null) }
            val result = deconstructor.testApiKey(key, model.modelId)
            _uiState.update { it.copy(isTestingKey = false, keyTestResult = result) }
        }
    }

    fun clearKeyTestResult() { _uiState.update { it.copy(keyTestResult = null) } }

    fun saveSettings(key: String, model: GeminiModelOption) {
        val clean = key.trim()
        storage.saveApiKey(clean)
        storage.saveSelectedModel(model)
        _uiState.update {
            it.copy(
                apiKey = clean,
                selectedModel = model,
                keyTestResult = null,
                toastMessage = if (clean.isNotEmpty()) "Vision Key Saved" else "Cleared API Key"
            )
        }
    }

    fun postToast(msg: String) { _uiState.update { it.copy(toastMessage = msg) } }
    fun clearToast() { _uiState.update { it.copy(toastMessage = null) } }
}
