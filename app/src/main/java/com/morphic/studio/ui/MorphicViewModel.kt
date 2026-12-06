package com.morphic.studio.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.morphic.studio.data.catalog.DesignCatalog
import com.morphic.studio.data.engine.MorphicBridgeScript
import com.morphic.studio.data.engine.ProceduralMockupEngine
import com.morphic.studio.data.model.DesignPreset
import com.morphic.studio.data.model.ElementOverride
import com.morphic.studio.data.model.EngineMode
import com.morphic.studio.data.model.GeminiModelOption
import com.morphic.studio.data.model.InspectedElement
import com.morphic.studio.data.model.MockupVersion
import com.morphic.studio.data.model.MorphicTab
import com.morphic.studio.data.model.SandboxMode
import com.morphic.studio.data.network.GeminiApiClient
import com.morphic.studio.data.storage.SecurePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PatchCommand(
    val patchId: Long,
    val morphicId: String,
    val patchedHtml: String,
    val updatedCss: String,
    val updatedJs: String
)

data class MorphicUiState(
    val activeTab: MorphicTab = MorphicTab.STUDIO,
    val appPrompt: String = "",
    val primaryDesignId: String = "m3_expressive",
    val secondaryDesignId: String? = null,
    val selectedAnimationIds: Set<String> = DesignCatalog.findDesign("m3_expressive").recommendedAnimationIds.toSet(),
    val versions: List<MockupVersion> = emptyList(),
    val activeVersionIndex: Int = -1,
    val sandboxMode: SandboxMode = SandboxMode.INTERACT,
    val inspectedElement: InspectedElement? = null,
    val pendingPatch: PatchCommand? = null,
    val isGenerating: Boolean = false,
    val isEnhancing: Boolean = false,
    val isPatching: Boolean = false,
    val statusBanner: String? = null,
    val apiKey: String = "",
    val selectedModel: GeminiModelOption = GeminiModelOption.GEMINI_4_NEON,
    val engineMode: EngineMode = EngineMode.OFFLINE_ENGINE
) {
    val primaryDesign: DesignPreset
        get() = DesignCatalog.findDesign(primaryDesignId)

    val secondaryDesign: DesignPreset?
        get() = secondaryDesignId?.let { DesignCatalog.findDesign(it) }

    val activeVersion: MockupVersion?
        get() = versions.getOrNull(activeVersionIndex)
}

class MorphicViewModel(application: Application) : AndroidViewModel(application) {

    private val securePrefs = SecurePreferences(application)
    private val geminiClient = GeminiApiClient()

    private val _uiState = MutableStateFlow(
        MorphicUiState(
            apiKey = securePrefs.getApiKey(),
            selectedModel = securePrefs.getSelectedModel(),
            engineMode = securePrefs.getEngineMode()
        )
    )
    val uiState: StateFlow<MorphicUiState> = _uiState.asStateFlow()

    fun selectTab(tab: MorphicTab) {
        _uiState.update { it.copy(activeTab = tab, statusBanner = null) }
    }

    fun updatePrompt(text: String) {
        _uiState.update { it.copy(appPrompt = text) }
    }

    fun selectPrimaryDesign(designId: String) {
        _uiState.update { state ->
            val cleanedSecondary = if (state.secondaryDesignId == designId) null else state.secondaryDesignId
            state.copy(primaryDesignId = designId, secondaryDesignId = cleanedSecondary)
        }
    }

    fun selectSecondaryDesign(designId: String?) {
        _uiState.update { state ->
            val valid = if (designId == state.primaryDesignId) null else designId
            state.copy(secondaryDesignId = valid)
        }
    }

    fun toggleAnimation(animId: String) {
        _uiState.update { state ->
            val updated = state.selectedAnimationIds.toMutableSet()
            if (!updated.add(animId)) {
                updated.remove(animId)
            }
            state.copy(selectedAnimationIds = updated)
        }
    }

    fun autoMatchAnimationsToStyle() {
        _uiState.update { state ->
            val primaryRecs = state.primaryDesign.recommendedAnimationIds.toSet()
            val secondaryRecs = state.secondaryDesign?.recommendedAnimationIds?.take(2)?.toSet().orEmpty()
            state.copy(
                selectedAnimationIds = primaryRecs + secondaryRecs,
                statusBanner = "Matched ${(primaryRecs + secondaryRecs).size} animations to ${state.primaryDesign.name}"
            )
        }
    }

    fun saveEngineSettings(apiKey: String, model: GeminiModelOption, mode: EngineMode) {
        val trimmed = apiKey.trim()
        securePrefs.saveApiKey(trimmed)
        securePrefs.saveSelectedModel(model)
        val effectiveMode = if (mode == EngineMode.GEMINI_API && trimmed.isBlank()) {
            EngineMode.OFFLINE_ENGINE
        } else {
            mode
        }
        securePrefs.saveEngineMode(effectiveMode)
        _uiState.update {
            it.copy(
                apiKey = trimmed,
                selectedModel = model,
                engineMode = effectiveMode,
                statusBanner = if (effectiveMode == EngineMode.GEMINI_API) {
                    "Active engine: ${model.modelId}"
                } else {
                    "Active engine: Offline Procedural"
                }
            )
        }
    }

    fun enhanceIdea() {
        val state = _uiState.value
        if (state.isEnhancing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isEnhancing = true, statusBanner = null) }
            val useApi = state.engineMode == EngineMode.GEMINI_API && state.apiKey.isNotBlank() && state.appPrompt.isNotBlank()
            val enhanced = if (useApi) {
                geminiClient.enhanceIdea(
                    apiKey = state.apiKey,
                    modelId = state.selectedModel.modelId,
                    rawIdea = state.appPrompt
                ).map { it.enhancedPrompt }.getOrElse {
                    ProceduralMockupEngine.enhanceIdeaOffline(state.appPrompt)
                }
            } else {
                ProceduralMockupEngine.enhanceIdeaOffline(state.appPrompt)
            }
            _uiState.update {
                it.copy(
                    appPrompt = enhanced,
                    isEnhancing = false
                )
            }
        }
    }

    fun generateMockup(isNewVariant: Boolean = false) {
        val state = _uiState.value
        if (state.isGenerating) return

        val effectivePrompt = state.appPrompt.trim().ifEmpty {
            "A crypto portfolio tracker with live price alerts and quick swap"
        }
        val nextVariant = if (isNewVariant) state.versions.size + 1 else 1
        val selectedAnims = DesignCatalog.findAnimations(state.selectedAnimationIds)

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    appPrompt = effectivePrompt,
                    isGenerating = true,
                    inspectedElement = null,
                    statusBanner = null
                )
            }

            val useApi = state.engineMode == EngineMode.GEMINI_API && state.apiKey.isNotBlank()
            var generatedBy = "Offline Engine"
            var fallbackNotice: String? = null

            val response = if (useApi) {
                val apiResult = geminiClient.generateFullMockup(
                    apiKey = state.apiKey,
                    modelId = state.selectedModel.modelId,
                    userPrompt = effectivePrompt,
                    primaryStyle = state.primaryDesign,
                    secondaryStyle = state.secondaryDesign,
                    selectedAnimations = selectedAnims,
                    variantNumber = nextVariant
                )
                apiResult.fold(
                    onSuccess = {
                        generatedBy = state.selectedModel.modelId
                        it
                    },
                    onFailure = { err ->
                        fallbackNotice = "API fallback to Offline Engine (${err.message?.take(48) ?: "network"})"
                        ProceduralMockupEngine.generate(
                            userPrompt = effectivePrompt,
                            primaryStyle = state.primaryDesign,
                            secondaryStyle = state.secondaryDesign,
                            selectedAnimations = selectedAnims,
                            variantSeed = nextVariant
                        )
                    }
                )
            } else {
                ProceduralMockupEngine.generate(
                    userPrompt = effectivePrompt,
                    primaryStyle = state.primaryDesign,
                    secondaryStyle = state.secondaryDesign,
                    selectedAnimations = selectedAnims,
                    variantSeed = nextVariant
                )
            }

            val injectedHtml = MorphicBridgeScript.injectIntoHtml(response.mockupHtml)
            val newVersion = MockupVersion(
                versionNumber = nextVariant,
                htmlContent = injectedHtml,
                masterPrompt = response.masterPrompt,
                generatedBy = generatedBy,
                overrides = emptyList()
            )

            _uiState.update { cur ->
                val updatedList = if (isNewVariant) cur.versions + newVersion else listOf(newVersion)
                cur.copy(
                    versions = updatedList,
                    activeVersionIndex = updatedList.lastIndex,
                    activeTab = MorphicTab.MOCKUP,
                    sandboxMode = SandboxMode.INTERACT,
                    isGenerating = false,
                    statusBanner = fallbackNotice
                )
            }
        }
    }

    fun selectVersion(index: Int) {
        _uiState.update { state ->
            if (index in state.versions.indices) {
                state.copy(
                    activeVersionIndex = index,
                    inspectedElement = null,
                    pendingPatch = null
                )
            } else state
        }
    }

    fun setSandboxMode(mode: SandboxMode) {
        _uiState.update {
            it.copy(
                sandboxMode = mode,
                inspectedElement = if (mode == SandboxMode.INTERACT) null else it.inspectedElement
            )
        }
    }

    fun onElementInspected(element: InspectedElement) {
        _uiState.update { it.copy(inspectedElement = element) }
    }

    fun dismissElementInspector() {
        _uiState.update { it.copy(inspectedElement = null) }
    }

    fun applyElementPatch(instruction: String) {
        val state = _uiState.value
        val target = state.inspectedElement ?: return
        val activeVer = state.activeVersion ?: return
        val cleanInstruction = instruction.trim()
        if (cleanInstruction.isEmpty() || state.isPatching) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPatching = true, statusBanner = null) }

            val useApi = state.engineMode == EngineMode.GEMINI_API && state.apiKey.isNotBlank()
            val patch = if (useApi) {
                geminiClient.patchElement(
                    apiKey = state.apiKey,
                    modelId = state.selectedModel.modelId,
                    element = target,
                    userInstruction = cleanInstruction,
                    activeStyle = state.primaryDesign
                ).getOrElse {
                    ProceduralMockupEngine.patchElementOffline(target, cleanInstruction)
                }
            } else {
                ProceduralMockupEngine.patchElementOffline(target, cleanInstruction)
            }

            val overrideRecord = ElementOverride(
                morphicId = target.morphicId,
                elementType = target.morphicType,
                elementLabel = target.morphicLabel,
                instruction = cleanInstruction,
                promptDelta = patch.promptDelta
            )

            val updatedOverrides = activeVer.overrides.filterNot { it.morphicId == target.morphicId } + overrideRecord
            val updatedPrompt = if (activeVer.generatedBy == "Offline Engine") {
                ProceduralMockupEngine.compileMasterPrompt(
                    userPrompt = state.appPrompt,
                    primaryStyle = state.primaryDesign,
                    secondaryStyle = state.secondaryDesign,
                    selectedAnimations = DesignCatalog.findAnimations(state.selectedAnimationIds),
                    overrides = updatedOverrides
                )
            } else {
                appendOverrideToMasterPrompt(activeVer.masterPrompt, overrideRecord)
            }

            val updatedVersion = activeVer.copy(
                masterPrompt = updatedPrompt,
                overrides = updatedOverrides
            )

            _uiState.update { cur ->
                val list = cur.versions.toMutableList()
                if (cur.activeVersionIndex in list.indices) {
                    list[cur.activeVersionIndex] = updatedVersion
                }
                cur.copy(
                    versions = list,
                    pendingPatch = PatchCommand(
                        patchId = System.currentTimeMillis(),
                        morphicId = target.morphicId,
                        patchedHtml = patch.patchedElementHtml,
                        updatedCss = patch.updatedCss,
                        updatedJs = patch.updatedJs
                    ),
                    inspectedElement = null,
                    isPatching = false,
                    statusBanner = "Patched [${target.morphicType.uppercase()}] ${target.morphicLabel}"
                )
            }
        }
    }

    fun consumePendingPatch() {
        _uiState.update { it.copy(pendingPatch = null) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun appendOverrideToMasterPrompt(basePrompt: String, override: ElementOverride): String {
        val header = "## CUSTOM ELEMENT-LEVEL OVERRIDES"
        val entry = "- **[${override.elementType.uppercase()}] \"${override.elementLabel}\"** (`#${override.morphicId}`): ${override.instruction} -> *${override.promptDelta}*"
        return if (basePrompt.contains(header)) {
            "$basePrompt\n$entry"
        } else {
            "$basePrompt\n\n$header\n$entry"
        }
    }
}
