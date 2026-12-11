package com.morphic.studio.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.morphic.studio.data.catalog.DesignEncyclopedia
import com.morphic.studio.data.engine.DesignDeconstructorEngine
import com.morphic.studio.data.model.DesignDossier
import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.data.model.DesignStyleSpec
import com.morphic.studio.data.model.GalaxyItem
import com.morphic.studio.data.model.GalaxyLoadedSnippet
import com.morphic.studio.data.model.GeminiModelOption
import com.morphic.studio.data.model.MainTab
import com.morphic.studio.data.model.MotionDomain
import com.morphic.studio.data.model.MotionLabEntry
import com.morphic.studio.data.model.MotionSubTab
import com.morphic.studio.data.model.MotionWebPortal
import com.morphic.studio.data.model.SavedBookmark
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

data class MorphicV2State(
    val activeTab: MainTab = MainTab.INDEX,
    val homeSearchQuery: String = "",
    val inspectedStyleSpec: DesignStyleSpec? = null,

    // Explore (Endless Multi-Source Real Designs)
    val activeSource: DesignSource = DesignSource.DRIBBBLE,
    val exploreQuery: String = "",
    val exploreUrl: String = DesignSource.DRIBBBLE.baseHomeUrl,
    val exploreLoadToken: Long = 1L,
    val currentBrowserUrl: String = DesignSource.DRIBBBLE.baseHomeUrl,
    val currentBrowserTitle: String = "Dribbble",

    // Motion (Galaxy 3.8K+ + Motion Lab + Endless Web Portals)
    val motionSubTab: MotionSubTab = MotionSubTab.GALAXY,
    val galaxyItems: List<GalaxyItem> = emptyList(),
    val galaxyLoading: Boolean = false,
    val galaxyError: String? = null,
    val galaxySelectedCategory: String = "ALL",
    val galaxySearchQuery: String = "",
    val galaxyVisibleLimit: Int = 60,
    val activeGalaxyItem: GalaxyItem? = null,
    val activeGalaxySnippet: GalaxyLoadedSnippet? = null,
    val galaxySnippetLoading: Boolean = false,
    val galaxyDarkStage: Boolean = true,

    val activeMotionDomain: MotionDomain? = null,
    val activeMotionLabEntry: MotionLabEntry? = null,

    val activeMotionPortal: MotionWebPortal = MotionWebPortal.LOTTIEFILES,
    val motionPortalQuery: String = "",
    val motionPortalUrl: String = MotionWebPortal.LOTTIEFILES.homeUrl,
    val motionPortalLoadToken: Long = 1L,

    // Inspector & Vault
    val isAnalyzingScreen: Boolean = false,
    val activeDossier: DesignDossier? = null,
    val savedDossiers: List<DesignDossier> = emptyList(),
    val savedBookmarks: List<SavedBookmark> = emptyList(),

    // Settings & Feedback
    val apiKey: String = "",
    val selectedModel: GeminiModelOption = GeminiModelOption.GEMINI_2_5_FLASH,
    val statusToast: String? = null
) {
    val galaxyCategories: List<Pair<String, Int>>
        get() {
            if (galaxyItems.isEmpty()) return listOf("ALL" to 0)
            val counts = galaxyItems.groupingBy { it.category }.eachCount()
            return listOf("ALL" to galaxyItems.size) + counts.entries
                .sortedByDescending { it.value }
                .map { it.key to it.value }
        }

    val filteredGalaxyItems: List<GalaxyItem>
        get() {
            val q = galaxySearchQuery.trim()
            return galaxyItems.filter { item ->
                val catMatch = galaxySelectedCategory == "ALL" || item.category == galaxySelectedCategory
                val qMatch = q.isEmpty() ||
                    item.displayTitle.contains(q, ignoreCase = true) ||
                    item.author.contains(q, ignoreCase = true) ||
                    item.category.contains(q, ignoreCase = true)
                catMatch && qMatch
            }
        }
}

class MorphicViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = MorphicStorage(application)
    val galaxyRepo = UiverseGalaxyRepository(application)
    private val deconstructor = DesignDeconstructorEngine()

    private val _uiState = MutableStateFlow(
        MorphicV2State(
            apiKey = storage.getApiKey(),
            selectedModel = storage.getSelectedModel(),
            savedDossiers = storage.loadDossiers(),
            savedBookmarks = storage.loadBookmarks()
        )
    )
    val uiState: StateFlow<MorphicV2State> = _uiState.asStateFlow()

    init {
        syncGalaxyCatalog(forceRefresh = false)
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
        if (tab == MainTab.MOTION && _uiState.value.galaxyItems.isEmpty() && !_uiState.value.galaxyLoading) {
            syncGalaxyCatalog(forceRefresh = false)
        }
    }

    fun updateHomeSearch(query: String) {
        _uiState.update { it.copy(homeSearchQuery = query) }
    }

    fun openStyleSpecSheet(spec: DesignStyleSpec?) {
        _uiState.update { it.copy(inspectedStyleSpec = spec) }
    }

    fun launchDesignSearch(query: String, source: DesignSource = _uiState.value.activeSource) {
        val url = DesignEncyclopedia.buildDesignSearchUrl(source, query)
        _uiState.update {
            it.copy(
                activeTab = MainTab.EXPLORE,
                inspectedStyleSpec = null,
                activeSource = source,
                exploreQuery = query,
                exploreUrl = url,
                currentBrowserUrl = url,
                currentBrowserTitle = source.title,
                exploreLoadToken = System.currentTimeMillis()
            )
        }
    }

    fun openDirectExploreUrl(url: String, title: String) {
        _uiState.update {
            it.copy(
                activeTab = MainTab.EXPLORE,
                exploreUrl = url,
                currentBrowserUrl = url,
                currentBrowserTitle = title,
                exploreLoadToken = System.currentTimeMillis()
            )
        }
    }

    fun updateExploreQueryText(q: String) {
        _uiState.update { it.copy(exploreQuery = q) }
    }

    fun switchExploreSource(source: DesignSource) {
        val q = _uiState.value.exploreQuery
        val url = DesignEncyclopedia.buildDesignSearchUrl(source, q)
        _uiState.update {
            it.copy(
                activeSource = source,
                exploreUrl = url,
                currentBrowserUrl = url,
                currentBrowserTitle = source.title,
                exploreLoadToken = System.currentTimeMillis()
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
        val url = s.currentBrowserUrl
        if (url.isBlank()) return
        val existing = s.savedBookmarks.any { it.url == url }
        if (existing) {
            postToast("Already saved in Vault")
            return
        }
        val bm = SavedBookmark(
            id = UUID.randomUUID().toString(),
            title = s.currentBrowserTitle.take(64),
            url = url,
            sourceName = s.activeSource.title
        )
        val updated = listOf(bm) + s.savedBookmarks
        storage.saveBookmarks(updated)
        _uiState.update { it.copy(savedBookmarks = updated, statusToast = "Bookmarked to Vault") }
    }

    fun deleteBookmark(id: String) {
        val updated = _uiState.value.savedBookmarks.filterNot { it.id == id }
        storage.saveBookmarks(updated)
        _uiState.update { it.copy(savedBookmarks = updated) }
    }

    // --- MOTION TAB ---
    fun selectMotionSubTab(sub: MotionSubTab) {
        _uiState.update { it.copy(motionSubTab = sub) }
        if (sub == MotionSubTab.GALAXY && _uiState.value.galaxyItems.isEmpty() && !_uiState.value.galaxyLoading) {
            syncGalaxyCatalog(forceRefresh = false)
        }
    }

    fun syncGalaxyCatalog(forceRefresh: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(galaxyLoading = true, galaxyError = null) }
            val result = galaxyRepo.loadCatalog(forceRefresh)
            result.fold(
                onSuccess = { items ->
                    _uiState.update {
                        it.copy(
                            galaxyItems = items,
                            galaxyLoading = false,
                            galaxyError = null,
                            galaxyVisibleLimit = 60
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            galaxyLoading = false,
                            galaxyError = err.message ?: "Failed to sync Uiverse Galaxy"
                        )
                    }
                }
            )
        }
    }

    fun selectGalaxyCategory(cat: String) {
        _uiState.update { it.copy(galaxySelectedCategory = cat, galaxyVisibleLimit = 60) }
    }

    fun updateGalaxySearch(q: String) {
        _uiState.update { it.copy(galaxySearchQuery = q, galaxyVisibleLimit = 60) }
    }

    fun loadMoreGalaxyItems() {
        _uiState.update { it.copy(galaxyVisibleLimit = it.galaxyVisibleLimit + 60) }
    }

    fun openGalaxyPreview(item: GalaxyItem) {
        _uiState.update {
            it.copy(
                activeGalaxyItem = item,
                activeGalaxySnippet = null,
                galaxySnippetLoading = true
            )
        }
        viewModelScope.launch {
            val res = galaxyRepo.fetchSnippet(item)
            res.fold(
                onSuccess = { snippet ->
                    _uiState.update {
                        it.copy(activeGalaxySnippet = snippet, galaxySnippetLoading = false)
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            galaxySnippetLoading = false,
                            statusToast = "Could not load snippet: ${err.message?.take(48)}"
                        )
                    }
                }
            )
        }
    }

    fun closeGalaxyPreview() {
        _uiState.update { it.copy(activeGalaxyItem = null, activeGalaxySnippet = null) }
    }

    fun toggleGalaxyDarkStage() {
        _uiState.update { it.copy(galaxyDarkStage = !it.galaxyDarkStage) }
    }

    fun selectMotionDomain(domain: MotionDomain?) {
        _uiState.update { it.copy(activeMotionDomain = domain) }
    }

    fun openMotionLabEntry(entry: MotionLabEntry?) {
        _uiState.update { it.copy(activeMotionLabEntry = entry) }
    }

    fun switchMotionPortal(portal: MotionWebPortal) {
        val q = _uiState.value.motionPortalQuery
        val url = DesignEncyclopedia.buildMotionPortalUrl(portal, q)
        _uiState.update {
            it.copy(
                activeMotionPortal = portal,
                motionPortalUrl = url,
                motionPortalLoadToken = System.currentTimeMillis()
            )
        }
    }

    fun updateMotionPortalQuery(q: String) {
        _uiState.update { it.copy(motionPortalQuery = q) }
    }

    fun submitMotionPortalSearch() {
        val s = _uiState.value
        val url = DesignEncyclopedia.buildMotionPortalUrl(s.activeMotionPortal, s.motionPortalQuery)
        _uiState.update {
            it.copy(
                motionPortalUrl = url,
                motionPortalLoadToken = System.currentTimeMillis()
            )
        }
    }

    // --- DESIGN DECONSTRUCTOR (LIVE CAPTURE & GALLERY IMPORT) ---
    fun analyzeCapturedBitmap(bitmap: Bitmap, sourceLabel: String, sourceUrl: String) {
        if (_uiState.value.isAnalyzingScreen) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingScreen = true, statusToast = "Scanning pixels & design specs...") }
            val s = _uiState.value
            val dossier = deconstructor.analyzeDesignBitmap(
                bitmap = bitmap,
                sourceLabel = sourceLabel,
                sourceUrl = sourceUrl,
                apiKey = s.apiKey,
                modelId = s.selectedModel.modelId
            )
            val updatedDossiers = listOf(dossier) + s.savedDossiers
            storage.saveDossiers(updatedDossiers)
            _uiState.update {
                it.copy(
                    isAnalyzingScreen = false,
                    activeDossier = dossier,
                    savedDossiers = updatedDossiers,
                    statusToast = "Spec Dossier extracted & saved"
                )
            }
        }
    }

    fun analyzeImageUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }.getOrNull()
            }
            if (bitmap == null) {
                postToast("Unable to decode image")
                return@launch
            }
            _uiState.update { it.copy(activeTab = MainTab.VAULT) }
            analyzeCapturedBitmap(bitmap, "Imported Screenshot", "")
        }
    }

    fun openDossier(dossier: DesignDossier?) {
        _uiState.update { it.copy(activeDossier = dossier) }
    }

    fun deleteDossier(id: String) {
        val updated = _uiState.value.savedDossiers.filterNot { it.id == id }
        storage.saveDossiers(updated)
        _uiState.update { it.copy(savedDossiers = updated) }
    }

    // --- ENGINE SETTINGS ---
    fun saveSettings(apiKey: String, model: GeminiModelOption) {
        val clean = apiKey.trim()
        storage.saveApiKey(clean)
        storage.saveSelectedModel(model)
        _uiState.update {
            it.copy(
                apiKey = clean,
                selectedModel = model,
                statusToast = if (clean.isNotBlank()) "Vision Engine armed: ${model.modelId}" else "Local Pixel Engine active"
            )
        }
    }

    fun postToast(msg: String) {
        _uiState.update { it.copy(statusToast = msg) }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }
}
