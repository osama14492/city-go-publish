package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CaptionGenerator
import com.example.data.FirestoreRepository
import com.example.data.PublishStorage
import com.example.i18n.stringsFor
import com.example.media.MediaHelper
import com.example.model.AiUiState
import com.example.model.AppLanguage
import com.example.model.BrandPreset
import com.example.model.BrandPresetConfig
import com.example.model.DefaultBrandPresets
import com.example.model.DraftEntry
import com.example.model.PickedMedia
import com.example.model.QueueItemStatus
import com.example.model.SocialPlatform
import com.example.share.ShareHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

private const val TAG = "PublishViewModel"

enum class MainTab {
    CREATE,
    HISTORY,
    SETTINGS,
}

data class PublishUiState(
    val currentTab: MainTab = MainTab.CREATE,
    val language: AppLanguage = AppLanguage.AR,
    val presets: List<BrandPresetConfig> = DefaultBrandPresets.defaults(),
    val selectedPresetId: String = BrandPreset.CITY_GO_HURGHADA.id,
    val masterCaption: String = "",
    val pickedMedia: PickedMedia? = null,
    val isProcessingMedia: Boolean = false,
    val selectedPlatformIds: Set<String> = setOf(
        SocialPlatform.FACEBOOK.id,
        SocialPlatform.INSTAGRAM.id,
        SocialPlatform.TIKTOK.id,
        SocialPlatform.WHATSAPP.id,
    ),
    val tailoredCaptions: Map<String, String> = emptyMap(),
    val aiUiState: AiUiState = AiUiState.Idle,
    val history: List<DraftEntry> = emptyList(),
    val isQueueOpen: Boolean = false,
    val queueOrder: List<SocialPlatform> = emptyList(),
    val queueIndex: Int = 0,
    val queueStatuses: Map<String, QueueItemStatus> = emptyMap(),
    val userDisplayName: String? = null,
    val userEmail: String? = null,
    val isCloudSynced: Boolean = false,
    val cloudSyncError: String? = null,
)

sealed interface UiFeedbackEvent {
    data class ShowMessage(val text: String) : UiFeedbackEvent
}

class PublishViewModel(
    private val appContext: Context,
    private val currentUserId: String,
    private val userDisplayName: String?,
    private val userEmail: String?,
    private val storage: PublishStorage,
    private val firestoreRepository: FirestoreRepository,
) : ViewModel() {

    private val captionGenerator = CaptionGenerator()

    private val _uiState = MutableStateFlow(
        PublishUiState(
            userDisplayName = userDisplayName,
            userEmail = userEmail,
        ),
    )
    val uiState: StateFlow<PublishUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiFeedbackEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiFeedbackEvent> = _events.asSharedFlow()

    private var draftSaveJob: Job? = null
    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            val initial = storage.appDataFlow.first()
            val restoredMedia = initial.activeDraft?.let { draft ->
                val path = draft.cachedMediaPath
                val kind = draft.mediaKind
                val name = draft.mediaFileName
                val mime = draft.mediaMimeType
                if (!path.isNullOrBlank() && kind != null && !name.isNullOrBlank() && File(path).exists()) {
                    PickedMedia(
                        cachedFilePath = path,
                        fileName = name,
                        mimeType = mime ?: "video/mp4",
                        kind = kind,
                        sizeBytes = draft.mediaSizeBytes ?: File(path).length(),
                        durationMs = draft.mediaDurationMs,
                    )
                } else {
                    null
                }
            }

            _uiState.update { state ->
                state.copy(
                    language = initial.language,
                    presets = initial.presets,
                    selectedPresetId = initial.activeDraft?.presetId ?: BrandPreset.CITY_GO_HURGHADA.id,
                    masterCaption = initial.activeDraft?.masterCaption.orEmpty(),
                    pickedMedia = restoredMedia,
                    selectedPlatformIds = initial.activeDraft?.selectedPlatformIds
                        ?.takeIf { it.isNotEmpty() }
                        ?: state.selectedPlatformIds,
                    tailoredCaptions = initial.activeDraft?.tailoredCaptions ?: emptyMap(),
                    history = initial.history,
                )
            }

            firestoreRepository.ensureUserProfile(
                userId = currentUserId,
                displayName = userDisplayName,
                email = userEmail,
                defaultLanguage = initial.language,
            )

            launch { observeCloudDrafts() }
            launch { observeCloudPresets() }
            launch { observeCloudLanguage() }
        }
    }

    private suspend fun observeCloudDrafts() {
        firestoreRepository.observeDrafts(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing cloud drafts", rootError)
                _uiState.update {
                    it.copy(cloudSyncError = rootError.localizedMessage ?: "Cloud sync error")
                }
            }
            .collect { cloudDrafts ->
                _uiState.update { state ->
                    state.copy(
                        history = cloudDrafts,
                        isCloudSynced = true,
                        cloudSyncError = null,
                    )
                }
                storage.saveHistory(cloudDrafts)
            }
    }

    private suspend fun observeCloudPresets() {
        firestoreRepository.observePresets(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing cloud presets", rootError)
                _uiState.update {
                    it.copy(cloudSyncError = rootError.localizedMessage ?: "Cloud sync error")
                }
            }
            .collect { cloudPresets ->
                if (cloudPresets.isNotEmpty()) {
                    val merged = DefaultBrandPresets.defaults().map { defaultPreset ->
                        cloudPresets.firstOrNull { it.id == defaultPreset.id } ?: defaultPreset
                    }
                    _uiState.update {
                        it.copy(presets = merged, isCloudSynced = true, cloudSyncError = null)
                    }
                    storage.savePresets(merged)
                }
            }
    }

    private suspend fun observeCloudLanguage() {
        firestoreRepository.observeUserLanguage(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing cloud language", firestoreError ?: error)
            }
            .collect { cloudLang ->
                if (cloudLang != null && cloudLang != _uiState.value.language) {
                    _uiState.update { it.copy(language = cloudLang) }
                    storage.saveLanguage(cloudLang)
                }
            }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch {
            storage.saveLanguage(language)
            firestoreRepository.saveUserLanguage(currentUserId, language)
        }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        setLanguage(next)
    }

    fun selectPreset(presetId: String) {
        _uiState.update { it.copy(selectedPresetId = presetId) }
        scheduleActiveDraftSave()
    }

    fun updateMasterCaption(text: String) {
        _uiState.update { it.copy(masterCaption = text) }
        scheduleActiveDraftSave()
    }

    fun appendPresetFooter() {
        val state = _uiState.value
        val preset = state.presets.firstOrNull { it.id == state.selectedPresetId } ?: return
        val footerParts = buildList {
            if (preset.handle.isNotBlank()) add(preset.handle)
            if (preset.whatsappNumber.isNotBlank()) {
                val prefix = if (state.language == AppLanguage.AR) "واتساب:" else "WhatsApp:"
                add("$prefix ${preset.whatsappNumber}")
            }
            if (preset.defaultHashtags.isNotBlank()) add(preset.defaultHashtags)
        }
        if (footerParts.isEmpty()) return
        val footer = footerParts.joinToString("\n")
        val updated = if (state.masterCaption.isBlank()) {
            footer
        } else {
            "${state.masterCaption.trimEnd()}\n\n$footer"
        }
        updateMasterCaption(updated)
    }

    fun onMediaPicked(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingMedia = true) }
            val processed = MediaHelper.processPickedMedia(appContext, uri)
            _uiState.update {
                it.copy(
                    pickedMedia = processed ?: it.pickedMedia,
                    isProcessingMedia = false,
                )
            }
            scheduleActiveDraftSave()
        }
    }

    fun removeMedia() {
        _uiState.update { it.copy(pickedMedia = null) }
        scheduleActiveDraftSave()
    }

    fun togglePlatform(platform: SocialPlatform) {
        _uiState.update { state ->
            val updated = state.selectedPlatformIds.toMutableSet()
            if (!updated.add(platform.id)) {
                updated.remove(platform.id)
            }
            state.copy(selectedPlatformIds = updated)
        }
        scheduleActiveDraftSave()
    }

    fun selectAllPlatforms() {
        _uiState.update { state ->
            state.copy(selectedPlatformIds = SocialPlatform.entries.map { it.id }.toSet())
        }
        scheduleActiveDraftSave()
    }

    fun clearAllPlatforms() {
        _uiState.update { state ->
            state.copy(selectedPlatformIds = emptySet())
        }
        scheduleActiveDraftSave()
    }

    fun updatePlatformCaption(platform: SocialPlatform, caption: String) {
        _uiState.update { state ->
            val updated = state.tailoredCaptions.toMutableMap()
            updated[platform.id] = caption
            state.copy(tailoredCaptions = updated)
        }
        scheduleActiveDraftSave()
    }

    fun generateTailoredCaptions() {
        val state = _uiState.value
        val strings = stringsFor(state.language)
        if (state.masterCaption.isBlank() && state.pickedMedia == null) {
            emitMessage(strings.toastEnterCaptionOrMedia)
            return
        }

        val preset = state.presets.firstOrNull { it.id == state.selectedPresetId }
            ?: state.presets.first()

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            if (!captionGenerator.isNetworkConnected(appContext)) {
                _uiState.update { it.copy(aiUiState = AiUiState.Error(strings.offlineErrorHint)) }
                return@launch
            }

            _uiState.update { it.copy(aiUiState = AiUiState.Loading) }
            try {
                val inputSeed = state.masterCaption.ifBlank {
                    state.pickedMedia?.fileName ?: preset.labelEn
                }
                val generated = captionGenerator.generateWithGemini(
                    masterCaption = inputSeed,
                    preset = preset,
                    language = state.language,
                    mediaKind = state.pickedMedia?.kind,
                    onProgressChars = { chars ->
                        _uiState.update { it.copy(aiUiState = AiUiState.Streaming(chars)) }
                    },
                )
                _uiState.update {
                    it.copy(
                        tailoredCaptions = generated,
                        aiUiState = AiUiState.Success(usedSmartTemplates = false),
                    )
                }
                scheduleActiveDraftSave()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Caption generation timed out after fallback", e)
                _uiState.update {
                    it.copy(aiUiState = AiUiState.Error(strings.offlineErrorHint))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI caption generation failed", e)
                val detail = e.localizedMessage?.takeIf { it.isNotBlank() } ?: strings.offlineErrorHint
                _uiState.update {
                    it.copy(aiUiState = AiUiState.Error(detail))
                }
            }
        }
    }

    fun applySmartTemplates() {
        val state = _uiState.value
        val preset = state.presets.firstOrNull { it.id == state.selectedPresetId }
            ?: state.presets.first()
        val generated = captionGenerator.buildSmartOfflineCaptions(
            masterCaption = state.masterCaption,
            preset = preset,
            language = state.language,
        )
        _uiState.update {
            it.copy(
                tailoredCaptions = generated,
                aiUiState = AiUiState.Success(usedSmartTemplates = true),
            )
        }
        scheduleActiveDraftSave()
    }

    fun effectiveCaptionFor(platform: SocialPlatform): String {
        val state = _uiState.value
        val custom = state.tailoredCaptions[platform.id]
        if (!custom.isNullOrBlank()) return custom
        return state.masterCaption.trim()
    }

    fun copyOnly(platform: SocialPlatform) {
        val state = _uiState.value
        val strings = stringsFor(state.language)
        val caption = effectiveCaptionFor(platform)
        if (caption.isBlank()) {
            emitMessage(strings.toastEnterCaptionOrMedia)
            return
        }
        ShareHelper.copyToClipboard(appContext, platform.labelEn, caption)
        emitMessage(strings.toastCopiedOnly)
    }

    fun copyAndShare(platform: SocialPlatform) {
        val state = _uiState.value
        val strings = stringsFor(state.language)
        val caption = effectiveCaptionFor(platform)
        if (caption.isBlank() && state.pickedMedia == null) {
            emitMessage(strings.toastEnterCaptionOrMedia)
            return
        }
        val launched = ShareHelper.copyAndLaunchShareSheet(
            context = appContext,
            platform = platform,
            caption = caption,
            media = state.pickedMedia,
            chooserTitle = strings.shareChooserTitle,
        )
        emitMessage(
            if (launched) strings.toastCopiedReadyToShare else strings.toastNoShareApp,
        )
    }

    fun startSequentialQueue() {
        val state = _uiState.value
        val strings = stringsFor(state.language)
        val selected = SocialPlatform.entries.filter { it.id in state.selectedPlatformIds }
        if (selected.isEmpty()) {
            emitMessage(strings.toastSelectPlatformFirst)
            return
        }
        if (state.masterCaption.isBlank() && state.pickedMedia == null && state.tailoredCaptions.isEmpty()) {
            emitMessage(strings.toastEnterCaptionOrMedia)
            return
        }

        val initialStatuses = selected.mapIndexed { index, platform ->
            platform.id to if (index == 0) QueueItemStatus.READY else QueueItemStatus.PENDING
        }.toMap()

        _uiState.update {
            it.copy(
                isQueueOpen = true,
                queueOrder = selected,
                queueIndex = 0,
                queueStatuses = initialStatuses,
            )
        }
    }

    fun closeQueue() {
        _uiState.update { it.copy(isQueueOpen = false) }
    }

    fun queueCopyAndShareCurrent() {
        val state = _uiState.value
        val platform = state.queueOrder.getOrNull(state.queueIndex) ?: return
        copyAndShare(platform)
    }

    fun queueMarkDoneAndNext() {
        val state = _uiState.value
        val strings = stringsFor(state.language)
        val order = state.queueOrder
        val current = order.getOrNull(state.queueIndex) ?: return

        val updatedStatuses = state.queueStatuses.toMutableMap()
        updatedStatuses[current.id] = QueueItemStatus.DONE

        val nextIdx = state.queueIndex + 1
        if (nextIdx < order.size) {
            val nextPlatform = order[nextIdx]
            updatedStatuses[nextPlatform.id] = QueueItemStatus.READY
            _uiState.update {
                it.copy(
                    queueIndex = nextIdx,
                    queueStatuses = updatedStatuses,
                )
            }
        } else {
            val doneIds = updatedStatuses
                .filterValues { it == QueueItemStatus.DONE }
                .keys
            val entry = buildCurrentDraftEntry(
                isPublishedLog = true,
                donePlatformIds = doneIds,
            )
            val newHistory = listOf(entry) + state.history
            _uiState.update {
                it.copy(
                    isQueueOpen = false,
                    queueStatuses = updatedStatuses,
                    history = newHistory,
                )
            }
            viewModelScope.launch {
                storage.saveHistory(newHistory)
                val result = firestoreRepository.saveDraft(currentUserId, entry)
                result.onFailure { err ->
                    _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
                }
            }
            emitMessage(strings.toastQueueCompleted)
        }
    }

    fun saveCurrentAsDraft() {
        val state = _uiState.value
        val strings = stringsFor(state.language)
        if (state.masterCaption.isBlank() && state.pickedMedia == null && state.tailoredCaptions.isEmpty()) {
            emitMessage(strings.toastEnterCaptionOrMedia)
            return
        }
        val entry = buildCurrentDraftEntry(isPublishedLog = false, donePlatformIds = emptySet())
        val newHistory = listOf(entry) + state.history
        _uiState.update { it.copy(history = newHistory) }
        viewModelScope.launch {
            storage.saveHistory(newHistory)
            val result = firestoreRepository.saveDraft(currentUserId, entry)
            result.onFailure { err ->
                _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
            }
        }
        emitMessage(strings.toastDraftSaved)
    }

    fun reuseDraft(entry: DraftEntry) {
        val strings = stringsFor(_uiState.value.language)
        val restoredMedia = entry.cachedMediaPath?.let { path ->
            val file = File(path)
            val kind = entry.mediaKind
            val name = entry.mediaFileName
            if (file.exists() && kind != null && !name.isNullOrBlank()) {
                PickedMedia(
                    cachedFilePath = path,
                    fileName = name,
                    mimeType = entry.mediaMimeType ?: "video/mp4",
                    kind = kind,
                    sizeBytes = entry.mediaSizeBytes ?: file.length(),
                    durationMs = entry.mediaDurationMs,
                )
            } else {
                null
            }
        }

        _uiState.update { state ->
            state.copy(
                currentTab = MainTab.CREATE,
                selectedPresetId = entry.presetId,
                masterCaption = entry.masterCaption,
                selectedPlatformIds = entry.selectedPlatformIds.ifEmpty { state.selectedPlatformIds },
                tailoredCaptions = entry.tailoredCaptions,
                pickedMedia = restoredMedia,
                aiUiState = if (entry.tailoredCaptions.isNotEmpty()) {
                    AiUiState.Success(usedSmartTemplates = false)
                } else {
                    AiUiState.Idle
                },
            )
        }
        scheduleActiveDraftSave()
        if (entry.mediaFileName != null && restoredMedia == null) {
            emitMessage(strings.mediaMissingOnReuse)
        } else {
            emitMessage(strings.toastDraftLoaded)
        }
    }

    fun deleteHistoryEntry(id: String) {
        val updated = _uiState.value.history.filterNot { it.id == id }
        _uiState.update { it.copy(history = updated) }
        viewModelScope.launch {
            storage.saveHistory(updated)
            val result = firestoreRepository.deleteDraft(currentUserId, id)
            result.onFailure { err ->
                _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
            }
        }
    }

    fun saveUpdatedPresets(updated: List<BrandPresetConfig>) {
        val strings = stringsFor(_uiState.value.language)
        _uiState.update { it.copy(presets = updated) }
        viewModelScope.launch {
            storage.savePresets(updated)
            val result = firestoreRepository.savePresets(currentUserId, updated)
            result.onFailure { err ->
                _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
            }
        }
        emitMessage(strings.toastPresetsSaved)
    }

    fun resetDefaultPresets() {
        val defaults = DefaultBrandPresets.defaults()
        saveUpdatedPresets(defaults)
    }

    private fun buildCurrentDraftEntry(
        isPublishedLog: Boolean,
        donePlatformIds: Set<String>,
    ): DraftEntry {
        val state = _uiState.value
        return DraftEntry(
            id = UUID.randomUUID().toString(),
            timestampMs = System.currentTimeMillis(),
            presetId = state.selectedPresetId,
            masterCaption = state.masterCaption,
            selectedPlatformIds = state.selectedPlatformIds,
            tailoredCaptions = state.tailoredCaptions,
            donePlatformIds = donePlatformIds,
            mediaFileName = state.pickedMedia?.fileName,
            mediaKind = state.pickedMedia?.kind,
            mediaSizeBytes = state.pickedMedia?.sizeBytes,
            mediaDurationMs = state.pickedMedia?.durationMs,
            cachedMediaPath = state.pickedMedia?.cachedFilePath,
            mediaMimeType = state.pickedMedia?.mimeType,
            isPublishedLog = isPublishedLog,
        )
    }

    private fun scheduleActiveDraftSave() {
        draftSaveJob?.cancel()
        draftSaveJob = viewModelScope.launch {
            delay(350L)
            storage.saveActiveDraft(
                buildCurrentDraftEntry(isPublishedLog = false, donePlatformIds = emptySet()),
            )
        }
    }

    private fun emitMessage(text: String) {
        _events.tryEmit(UiFeedbackEvent.ShowMessage(text))
    }
}
