package com.example.pokedex.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.PokedexDatabase
import com.example.pokedex.data.PokemonEntity
import com.example.pokedex.data.getCanonicalId
import com.example.pokedex.tts.OfflineTTS
import com.example.pokedex.tts.VoiceProfile
import com.example.pokedex.tts.VoiceItem
import com.example.pokedex.tts.ScanFlowPreset
import com.example.pokedex.tts.PokemonSoundPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import com.example.pokedex.camera.PokemonFormDetector
import com.example.pokedex.camera.TFLiteClassifier
import com.example.pokedex.data.PokemonNameMatcher
import com.example.pokedex.data.PokemonRegion
import com.example.pokedex.data.RegionMapEntry
import com.example.pokedex.data.PokemonGameGuideRepository
import com.example.pokedex.data.GuideQueryResult
import com.example.pokedex.fold.ActiveCoverBackend
import com.example.pokedex.fold.DualScreenSupportState
import com.example.pokedex.fold.FoldPosture
import com.example.pokedex.fold.FoldableDecisionHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive

sealed class PokedexState {
    object Idle : PokedexState()
    object LoadingModel : PokedexState()
    object Scanning : PokedexState()
    data class WhosThat(
        val capturedImage: Bitmap,
        val pokemon: PokemonEntity? = null,
        val isShiny: Boolean = false
    ) : PokedexState()
    data class Reveal(val pokemon: PokemonEntity, val capturedImage: Bitmap, val isShiny: Boolean = false) : PokedexState()
    data class Result(val pokemon: PokemonEntity, val isShiny: Boolean = false) : PokedexState()
    data class Error(val message: String) : PokedexState()
}

private const val WHOS_THAT_FANFARE_DELAY_MS = 3500L // ~3.5s: comfortable human processing time for silhouette & fanfare
private const val REVEAL_HOLD_DELAY_MS = 2200L       // ~2.2s: time to read reveal title & hear announcement

class PokedexViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle? = null
) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("pokedex_prefs", Context.MODE_PRIVATE)
    private val pokemonDao = PokedexDatabase.getDatabase(application).pokemonDao()
    private val tts = OfflineTTS(application)
    private val classifier = TFLiteClassifier(application)
    private val nameMatcher = PokemonNameMatcher()

    private val historyStack = mutableListOf<PokemonEntity>()
    
    private val _uiState = MutableStateFlow<PokedexState>(PokedexState.Idle)
    val uiState: StateFlow<PokedexState> = _uiState.asStateFlow()

    private val _pokemonList = MutableStateFlow<List<PokemonEntity>>(emptyList())
    val pokemonList: StateFlow<List<PokemonEntity>> = _pokemonList.asStateFlow()

    private val _voiceProfile = MutableStateFlow(
        VoiceProfile.fromId(prefs.getString("voice_profile", VoiceProfile.ORIGINAL_90S_MALE.id) ?: VoiceProfile.ORIGINAL_90S_MALE.id)
    )
    val voiceProfile: StateFlow<VoiceProfile> = _voiceProfile.asStateFlow()

    private val _customVoiceName = MutableStateFlow(prefs.getString("custom_voice_name", null))
    val customVoiceName: StateFlow<String?> = _customVoiceName.asStateFlow()

    private val _dspEnabled = MutableStateFlow(prefs.getBoolean("dsp_enabled", true))
    val dspEnabled: StateFlow<Boolean> = _dspEnabled.asStateFlow()

    // Old builds stored profile defaults (pitch 0.90/1.18, speed 1.0) as if they were user choices.
    // Those legacy values are reset once; afterwards a saved value is always the user's own.
    private val voicePrefsMigrated = prefs.getBoolean("voice_prefs_migrated", false)
    private val savedPitch = prefs.getFloat("voice_pitch", -1f)
    private val initialPitch = if (savedPitch <= 0f || (!voicePrefsMigrated && (savedPitch == 0.90f || savedPitch == 1.18f))) _voiceProfile.value.defaultPitch else savedPitch
    private val _voicePitch = MutableStateFlow(initialPitch)
    val voicePitch: StateFlow<Float> = _voicePitch.asStateFlow()

    private val savedSpeed = prefs.getFloat("voice_speed", -1f)
    private val initialSpeed = if (savedSpeed <= 0f || (!voicePrefsMigrated && savedSpeed == 1.0f)) _voiceProfile.value.defaultSpeed else savedSpeed
    init {
        if (!voicePrefsMigrated) prefs.edit().putBoolean("voice_prefs_migrated", true).apply()
    }
    private val _voiceSpeed = MutableStateFlow(initialSpeed)
    val voiceSpeed: StateFlow<Float> = _voiceSpeed.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<VoiceItem>>(emptyList())
    val availableVoices: StateFlow<List<VoiceItem>> = _availableVoices.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _scanStatusText = MutableStateFlow("SCANNING...")
    val scanStatusText: StateFlow<String> = _scanStatusText.asStateFlow()

    private val _scanStreak = MutableStateFlow(0)
    val scanStreak: StateFlow<Int> = _scanStreak.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    private val _scannerTelemetry = MutableStateFlow("")
    val scannerTelemetry: StateFlow<String> = _scannerTelemetry.asStateFlow()

    private val _candidatePokemon = MutableStateFlow<PokemonEntity?>(null)
    val candidatePokemon: StateFlow<PokemonEntity?> = _candidatePokemon.asStateFlow()

    private val _candidateForms = MutableStateFlow<List<PokemonEntity>>(emptyList())
    val candidateForms: StateFlow<List<PokemonEntity>> = _candidateForms.asStateFlow()

    private val _isCandidateShiny = MutableStateFlow(false)
    val isCandidateShiny: StateFlow<Boolean> = _isCandidateShiny.asStateFlow()

    private val _detectedFormReason = MutableStateFlow<String?>(null)
    val detectedFormReason: StateFlow<String?> = _detectedFormReason.asStateFlow()

    fun selectCandidateForm(formEntity: PokemonEntity) {
        _candidatePokemon.value = formEntity
        _scanStatusText.value = "ACQUIRING: ${PokemonFormDetector.formatFormDisplayName(formEntity.name).uppercase()}..."
    }

    fun toggleCandidateShiny() {
        _isCandidateShiny.value = !_isCandidateShiny.value
    }

    private val _selectedRegion = MutableStateFlow<PokemonRegion?>(null)
    val selectedRegion: StateFlow<PokemonRegion?> = _selectedRegion.asStateFlow()

    private val _selectedMapEntryId = MutableStateFlow<String>("all")
    val selectedMapEntryId: StateFlow<String> = _selectedMapEntryId.asStateFlow()

    fun selectRegion(region: PokemonRegion?) {
        _selectedRegion.value = region
        if (region == null) {
            _selectedMapEntryId.value = "all"
            setPreferredGameEdition("Default", syncRegionFilter = false)
        } else {
            val matchingEntry = com.example.pokedex.data.ALL_REGION_MAP_ENTRIES.firstOrNull { it.region == region }
            if (matchingEntry != null) {
                _selectedMapEntryId.value = matchingEntry.id
            }
            val defaultEdition = com.example.pokedex.data.PokemonMapHabitatRepository.getDefaultCartridgeIdForRegion(region.displayName)
            setPreferredGameEdition(defaultEdition, syncRegionFilter = false)
        }
        prefs.edit()
            .putString("last_selected_region", region?.name)
            .putString("last_selected_map_entry_id", _selectedMapEntryId.value)
            .apply()
        savedStateHandle?.set("last_selected_region", region?.name)
        savedStateHandle?.set("last_selected_map_entry_id", _selectedMapEntryId.value)
    }

    fun selectMapEntry(entry: RegionMapEntry) {
        _selectedMapEntryId.value = entry.id
        _selectedRegion.value = entry.region
        if (!entry.preferredEditionId.isNullOrBlank()) {
            setPreferredGameEdition(entry.preferredEditionId, syncRegionFilter = false)
        } else {
            setPreferredGameEdition("Default", syncRegionFilter = false)
        }
        prefs.edit()
            .putString("last_selected_region", entry.region?.name)
            .putString("last_selected_map_entry_id", entry.id)
            .apply()
        savedStateHandle?.set("last_selected_region", entry.region?.name)
        savedStateHandle?.set("last_selected_map_entry_id", entry.id)
    }

    fun saveListScrollPosition(index: Int, offset: Int) {
        prefs.edit()
            .putInt("last_list_index", index)
            .putInt("last_list_offset", offset)
            .apply()
    }

    fun getSavedListIndex(): Int = prefs.getInt("last_list_index", 0)
    fun getSavedListOffset(): Int = prefs.getInt("last_list_offset", 0)

    private val _scanFlowPreset = MutableStateFlow(
        ScanFlowPreset.fromId(prefs.getString("scan_flow_preset", ScanFlowPreset.NOSTALGIC.id) ?: ScanFlowPreset.NOSTALGIC.id)
    )
    val scanFlowPreset: StateFlow<ScanFlowPreset> = _scanFlowPreset.asStateFlow()

    private val _playFanfare = MutableStateFlow(prefs.getBoolean("scan_play_fanfare", true))
    val playFanfare: StateFlow<Boolean> = _playFanfare.asStateFlow()

    private val _playVoiceReveal = MutableStateFlow(prefs.getBoolean("scan_voice_reveal", true))
    val playVoiceReveal: StateFlow<Boolean> = _playVoiceReveal.asStateFlow()

    private val _playCryOnReveal = MutableStateFlow(prefs.getBoolean("scan_cry_on_reveal", false))
    val playCryOnReveal: StateFlow<Boolean> = _playCryOnReveal.asStateFlow()

    private val _autoPlayCryEntry = MutableStateFlow(prefs.getBoolean("scan_auto_cry_entry", false))
    val autoPlayCryEntry: StateFlow<Boolean> = _autoPlayCryEntry.asStateFlow()

    private val _autoReadDexEntry = MutableStateFlow(prefs.getBoolean("auto_read_dex_entry", true))
    val autoReadDexEntry: StateFlow<Boolean> = _autoReadDexEntry.asStateFlow()

    // --- FOLDABLE POSTURE, COVER-WHILE-OPEN OPT-IN & DISPLAY PROBE ---
    private val _isFoldableDevice = MutableStateFlow(false)
    val isFoldableDevice: StateFlow<Boolean> = _isFoldableDevice.asStateFlow()

    // Master opt-in for all Foldable/Cover UI & split features (strictly OFF by default on all devices)
    private val _foldModeEnabled = MutableStateFlow(prefs.getBoolean("fold_mode_enabled", false))
    val foldModeEnabled: StateFlow<Boolean> = _foldModeEnabled.asStateFlow()

    private val _coverDualScreenOptIn = MutableStateFlow(prefs.getBoolean("cover_dual_screen_opt_in", false))
    val coverDualScreenOptIn: StateFlow<Boolean> = _coverDualScreenOptIn.asStateFlow()

    private val _innerSplitEnabled = MutableStateFlow(prefs.getBoolean("inner_split_enabled", false))
    val innerSplitEnabled: StateFlow<Boolean> = _innerSplitEnabled.asStateFlow()

    private val _foldPosture = MutableStateFlow(FoldPosture.COMPACT_CLOSED)
    val foldPosture: StateFlow<FoldPosture> = _foldPosture.asStateFlow()

    private val _dualScreenStatus = MutableStateFlow(DualScreenSupportState.UNSUPPORTED)
    val dualScreenStatus: StateFlow<DualScreenSupportState> = _dualScreenStatus.asStateFlow()

    private val _rearDisplayStatus = MutableStateFlow(DualScreenSupportState.UNSUPPORTED)
    val rearDisplayStatus: StateFlow<DualScreenSupportState> = _rearDisplayStatus.asStateFlow()

    private val _hasPresentationCandidate = MutableStateFlow(false)
    val hasPresentationCandidate: StateFlow<Boolean> = _hasPresentationCandidate.asStateFlow()

    private val _activeCoverBackend = MutableStateFlow(ActiveCoverBackend.NONE)
    val activeCoverBackend: StateFlow<ActiveCoverBackend> = _activeCoverBackend.asStateFlow()

    private val _hingeAngleDeg = MutableStateFlow<Float?>(null)
    val hingeAngleDeg: StateFlow<Float?> = _hingeAngleDeg.asStateFlow()

    private val _coverStatusMessage = MutableStateFlow<String?>(null)
    val coverStatusMessage: StateFlow<String?> = _coverStatusMessage.asStateFlow()

    private val _displayProbeReport = MutableStateFlow("Press 'RUN FOLD & DISPLAY PROBE' to inspect WindowArea & DisplayManager capabilities.")
    val displayProbeReport: StateFlow<String> = _displayProbeReport.asStateFlow()

    private var coverSessionLastInteractionMs: Long = 0L
    private var coverTimeoutJob: Job? = null

    /** Closes the cover session; set by MainActivity. Lets the monitor start for restored sessions too. */
    var onCoverSessionTimedOut: (() -> Unit)? = null

    fun setFoldModeEnabled(enabled: Boolean) {
        _foldModeEnabled.value = enabled
        prefs.edit().putBoolean("fold_mode_enabled", enabled).apply()
        if (!enabled && _innerSplitEnabled.value) {
            setInnerSplitEnabled(false)
        }
    }

    fun setCoverDualScreenOptIn(enabled: Boolean) {
        _coverDualScreenOptIn.value = enabled
        prefs.edit().putBoolean("cover_dual_screen_opt_in", enabled).apply()
    }

    fun setInnerSplitEnabled(enabled: Boolean) {
        _innerSplitEnabled.value = enabled
        prefs.edit().putBoolean("inner_split_enabled", enabled).apply()
    }

    fun updateFoldableHardwareState(
        isFoldableDevice: Boolean,
        posture: FoldPosture,
        dualScreenStatus: DualScreenSupportState,
        rearDisplayStatus: DualScreenSupportState,
        hasPresentationCandidate: Boolean,
        activeBackend: ActiveCoverBackend,
        hingeAngleDeg: Float?,
        statusMessage: String?
    ) {
        _isFoldableDevice.value = isFoldableDevice
        _foldPosture.value = posture
        _dualScreenStatus.value = dualScreenStatus
        _rearDisplayStatus.value = rearDisplayStatus
        _hasPresentationCandidate.value = hasPresentationCandidate
        _activeCoverBackend.value = activeBackend
        _hingeAngleDeg.value = hingeAngleDeg
        _coverStatusMessage.value = statusMessage

        if (activeBackend != ActiveCoverBackend.NONE) {
            if (coverSessionLastInteractionMs <= 0L) {
                coverSessionLastInteractionMs = System.currentTimeMillis()
            }
            // Sessions restored at launch never go through the toggle buttons, so start the
            // idle monitor here whenever a backend is live and none is running.
            val handler = onCoverSessionTimedOut
            if (handler != null && coverTimeoutJob?.isActive != true) {
                startCoverTimeoutMonitor(handler)
            }
        } else {
            coverSessionLastInteractionMs = 0L
            coverTimeoutJob?.cancel()
            coverTimeoutJob = null
        }
    }

    fun startCoverTimeoutMonitor(onTimedOut: () -> Unit) {
        coverSessionLastInteractionMs = System.currentTimeMillis()
        coverTimeoutJob?.cancel()
        coverTimeoutJob = viewModelScope.launch {
            // The backend is set asynchronously after startCoverSession() returns, so it is
            // still NONE when this monitor starts. updateFoldableHardwareState() resets the
            // interaction time to 0 and cancels this job when the session really ends.
            while (isActive) {
                delay(15_000L)
                if (coverSessionLastInteractionMs <= 0L) break
                if (FoldableDecisionHelper.isSessionTimedOut(
                        lastInteractionMs = coverSessionLastInteractionMs,
                        nowMs = System.currentTimeMillis()
                    )
                ) {
                    onTimedOut()
                    break
                }
            }
        }
    }

    fun touchCoverSessionActivity() {
        if (_activeCoverBackend.value != ActiveCoverBackend.NONE) {
            coverSessionLastInteractionMs = System.currentTimeMillis()
        }
    }

    fun updateDisplayProbeReport(report: String) {
        _displayProbeReport.value = report
    }

    // --- TRAINER TUTORIAL ONBOARDING & HELP ---
    private val _showTutorial = MutableStateFlow(!prefs.getBoolean("has_seen_tutorial", false))
    val showTutorial: StateFlow<Boolean> = _showTutorial.asStateFlow()

    private val _tutorialStepIndex = MutableStateFlow(0)
    val tutorialStepIndex: StateFlow<Int> = _tutorialStepIndex.asStateFlow()

    private val _hasCompletedFirstTutorialStep = MutableStateFlow(prefs.getBoolean("has_seen_tutorial", false))
    val hasCompletedFirstTutorialStep: StateFlow<Boolean> = _hasCompletedFirstTutorialStep.asStateFlow()

    fun openTutorial() {
        tts.stop()
        PokemonSoundPlayer.stop()
        _isSpeaking.value = false
        _tutorialStepIndex.value = 0
        _hasCompletedFirstTutorialStep.value = false
        _showTutorial.value = true
        scanningJob?.cancel()
    }

    fun onTutorialStepChanged(stepIndex: Int) {
        _tutorialStepIndex.value = stepIndex
        if (stepIndex >= 1) {
            _hasCompletedFirstTutorialStep.value = true
        } else {
            tts.stop()
            PokemonSoundPlayer.stop()
            _isSpeaking.value = false
        }
    }

    fun dismissTutorial() {
        _showTutorial.value = false
        _hasCompletedFirstTutorialStep.value = true
        prefs.edit().putBoolean("has_seen_tutorial", true).apply()
    }

    fun testTutorialVoice() {
        if (_showTutorial.value && !_hasCompletedFirstTutorialStep.value) return
        tts.stop()
        _isSpeaking.value = false
        tts.speak("Greetings, Pokémon Trainer. I am Dexter, your AI Pokédex field companion. All audio and optical scanning systems are operational.")
    }

    // --- ULTIMATE POKÉMON GAME GUIDE & QUEST NAVIGATOR ---
    private val _isGuideModalOpen = MutableStateFlow(false)
    val isGuideModalOpen: StateFlow<Boolean> = _isGuideModalOpen.asStateFlow()

    private val _guideQuery = MutableStateFlow("")
    val guideQuery: StateFlow<String> = _guideQuery.asStateFlow()

    private val _guideResult = MutableStateFlow<GuideQueryResult?>(null)
    val guideResult: StateFlow<GuideQueryResult?> = _guideResult.asStateFlow()

    private val _isGuideSearching = MutableStateFlow(false)
    val isGuideSearching: StateFlow<Boolean> = _isGuideSearching.asStateFlow()

    fun getEffectiveGameEdition(): String {
        val pref = _preferredGameEdition.value
        if (pref.isNotBlank() && !pref.equals("Default", ignoreCase = true)) {
            return pref
        }
        val mapId = _selectedMapEntryId.value
        if (!mapId.isNullOrBlank()) {
            val entry = com.example.pokedex.data.ALL_REGION_MAP_ENTRIES.firstOrNull { it.id == mapId }
            val editionId = entry?.preferredEditionId
            if (!editionId.isNullOrBlank() && !editionId.equals("Default", ignoreCase = true)) {
                return editionId
            }
        }
        return "Emerald"
    }

    fun openGuideModal() {
        _isGuideModalOpen.value = true
        scanningJob?.cancel()
        val ed = getEffectiveGameEdition()
        if (_guideResult.value == null) {
            searchGuide(
                query = if (_guideQuery.value.isNotBlank()) _guideQuery.value else "help",
                editionId = ed
            )
        }
    }

    fun closeGuideModal() {
        _isGuideModalOpen.value = false
    }

    private var guideSearchJob: Job? = null

    fun updateGuideQuery(q: String) {
        _guideQuery.value = q
        guideSearchJob?.cancel()
        if (q.isBlank()) {
            guideQueryJob?.cancel()
            _isGuideSearching.value = false
            _guideResult.value = null
            return
        }
        guideSearchJob = viewModelScope.launch {
            delay(300)
            searchGuide(q)
        }
    }

    fun selectGuideTopic(topicName: String, cartridgeId: String? = null) {
        _guideQuery.value = topicName
        val ed = cartridgeId ?: getEffectiveGameEdition()
        searchGuide(topicName, ed)
    }

    fun searchGuide(query: String? = null, editionId: String? = null) {
        val rawQ = query ?: _guideQuery.value
        val ed = editionId ?: getEffectiveGameEdition()
        val q = if (rawQ.isBlank()) "help" else rawQ

        _isGuideSearching.value = true
        guideQueryJob?.cancel()
        guideQueryJob = viewModelScope.launch {
            // Guide index is ~0.9 MB of JSON: parse/query off the UI thread.
            try {
                val offlineResult = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    PokemonGameGuideRepository.queryGuide(q, ed, getApplication())
                }
                _guideResult.value = offlineResult
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("PokedexViewModel", "Guide query failed for '$q'", e)
                _guideResult.value = null
            } finally {
                // A cancelled search was replaced by a newer one that owns the flag.
                if (guideQueryJob === coroutineContext[Job]) _isGuideSearching.value = false
            }
        }
    }

    private var guideQueryJob: Job? = null

    fun readGuideAdvice(result: GuideQueryResult) {
        speakCustomText(result.spokenAdvice)
    }

    private val _preferredGameEdition = MutableStateFlow(prefs.getString("preferred_game_edition", "Default") ?: "Default")
    val preferredGameEdition: StateFlow<String> = _preferredGameEdition.asStateFlow()

    fun setPreferredGameEdition(edition: String, syncRegionFilter: Boolean = true) {
        val canonicalEdition = if (edition.equals("Paldea", ignoreCase = true)) "Scarlet" else edition
        _preferredGameEdition.value = canonicalEdition
        prefs.edit().putString("preferred_game_edition", canonicalEdition).apply()
        if (syncRegionFilter) {
            val mapEntry = com.example.pokedex.data.getRegionMapEntryForEdition(canonicalEdition)
            _selectedRegion.value = mapEntry.region
            _selectedMapEntryId.value = mapEntry.id
            prefs.edit()
                .putString("last_selected_region", mapEntry.region?.name)
                .putString("last_selected_map_entry_id", mapEntry.id)
                .apply()
            savedStateHandle?.set("last_selected_region", mapEntry.region?.name)
            savedStateHandle?.set("last_selected_map_entry_id", mapEntry.id)
        }
        if (_isGuideModalOpen.value) {
            val q = if (_guideQuery.value.isBlank()) "help" else _guideQuery.value
            searchGuide(q, canonicalEdition)
        }
    }

    fun getEffectiveFlavorText(pokemon: PokemonEntity, cartridgeId: String? = null): String {
        val targetCartridge = cartridgeId ?: _preferredGameEdition.value
        return com.example.pokedex.data.PokemonMapHabitatRepository.resolvePokedexEntryForCartridge(
            pokemon,
            targetCartridge
        ).text
    }

    fun setScanFlowPreset(preset: ScanFlowPreset) {
        _scanFlowPreset.value = preset
        prefs.edit().putString("scan_flow_preset", preset.id).apply()
        if (preset != ScanFlowPreset.CUSTOM) {
            setPlayFanfare(preset.defaultFanfare)
            setPlayVoiceReveal(preset.defaultVoiceReveal)
            setPlayCryOnReveal(preset.defaultCryOnReveal)
            setAutoPlayCryEntry(preset.defaultAutoCryEntry)
        }
    }

    fun setAutoReadDexEntry(enabled: Boolean) {
        _autoReadDexEntry.value = enabled
        prefs.edit().putBoolean("auto_read_dex_entry", enabled).apply()
    }

    fun setPlayFanfare(enabled: Boolean) {
        _playFanfare.value = enabled
        prefs.edit().putBoolean("scan_play_fanfare", enabled).apply()
    }

    fun setPlayVoiceReveal(enabled: Boolean) {
        _playVoiceReveal.value = enabled
        prefs.edit().putBoolean("scan_voice_reveal", enabled).apply()
    }

    fun setPlayCryOnReveal(enabled: Boolean) {
        _playCryOnReveal.value = enabled
        prefs.edit().putBoolean("scan_cry_on_reveal", enabled).apply()
    }

    fun setAutoPlayCryEntry(enabled: Boolean) {
        _autoPlayCryEntry.value = enabled
        prefs.edit().putBoolean("scan_auto_cry_entry", enabled).apply()
    }

    fun playPokemonCry(pokemonId: Int) {
        viewModelScope.launch {
            PokemonSoundPlayer.playPokemonCry(getApplication(), pokemonId)
        }
    }

    private val combiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")

    private fun normalizeSearchString(text: String): String {
        return java.text.Normalizer.normalize(text.lowercase().trim(), java.text.Normalizer.Form.NFD)
            .replace(combiningMarksRegex, "")
            .replace(".", "")
            .replace("'", "")
            .replace("’", "")
            .replace("-", " ")
            .replace("♀", " f")
            .replace("♂", " m")
    }

    val filteredPokemonList: StateFlow<List<PokemonEntity>> = kotlinx.coroutines.flow.combine(
        _pokemonList,
        _searchQuery,
        _selectedRegion
    ) { list, query, region ->
        val nationalList = list.filter { it.id <= 1025 }
        var result = nationalList

        // 1. Regional filter from Chip / Settings Game Edition
        if (region != null) {
            result = result.filter { region.matches(it) }
        }

        // 2. Search query filter
        if (query.isNotBlank()) {
            val rawQ = query.trim().lowercase()
            val q = when (rawQ) {
                "mudberry", "mudbery", "mule", "donkey" -> "mudbray"
                "draft horse", "mudhorse" -> "mudsdale"
                else -> rawQ
            }
            val normQ = normalizeSearchString(q)
            val numId = rawQ.removePrefix("#").trimStart('0').toIntOrNull()

            val queryRegion = PokemonRegion.fromQuery(q)
            val isDirectPokemonMatch = nationalList.any {
                val nName = normalizeSearchString(it.name)
                nName == normQ || nName.contains(normQ) || (numId != null && it.id == numId)
            }

            if (queryRegion != null && region == null && !isDirectPokemonMatch) {
                result = result.filter { queryRegion.matches(it) }
            } else {
                val matchesQuery: (PokemonEntity) -> Boolean = { pokemon ->
                    val normName = normalizeSearchString(pokemon.name)
                    val normType = normalizeSearchString(pokemon.type)
                    val normForms = normalizeSearchString(pokemon.forms)
                    val normFlavor = if (normQ.length >= 4) normalizeSearchString(pokemon.flavorText) else ""

                    (numId != null && pokemon.id == numId) ||
                    pokemon.id.toString() == rawQ.removePrefix("#") ||
                    normName.contains(normQ) ||
                    normType.contains(normQ) ||
                    normForms.contains(normQ) ||
                    (normFlavor.isNotEmpty() && normFlavor.contains(normQ))
                }
                val regionalMatches = result.filter(matchesQuery)
                result = if (regionalMatches.isNotEmpty() || region == null) {
                    regionalMatches
                } else {
                    // Fallback to National Dex if the user explicitly searches a Pokémon name/number not in the current region filter
                    nationalList.filter(matchesQuery)
                }
            }
        }
        result
    }.flowOn(kotlinx.coroutines.Dispatchers.Default).stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), 
        emptyList()
    )

    init {
        // 1. Persistent State Restoration: Search Query, Region & Map Entry synchronized with Settings Game Version
        val savedSearch = savedStateHandle?.get<String>("last_search_query")
            ?: prefs.getString("last_search_query", "") ?: ""
        if (savedSearch.isNotBlank()) {
            _searchQuery.value = savedSearch
        }

        val preferredEd = _preferredGameEdition.value
        val savedRegionName = savedStateHandle?.get<String>("last_selected_region")
            ?: prefs.getString("last_selected_region", null)
        val savedEntryId = savedStateHandle?.get<String>("last_selected_map_entry_id")
            ?: prefs.getString("last_selected_map_entry_id", "all") ?: "all"

        if (!preferredEd.equals("Default", ignoreCase = true) && preferredEd.isNotBlank()) {
            val editionEntry = com.example.pokedex.data.getRegionMapEntryForEdition(preferredEd)
            // Keep Costumes if user explicitly picked Costumes (which also uses GO edition), otherwise sync to the Settings game version
            if (savedEntryId == "costumes" && preferredEd.equals("GO", ignoreCase = true)) {
                _selectedRegion.value = PokemonRegion.COSTUMES
                _selectedMapEntryId.value = "costumes"
            } else {
                _selectedRegion.value = editionEntry.region
                _selectedMapEntryId.value = editionEntry.id
                prefs.edit()
                    .putString("last_selected_region", editionEntry.region?.name)
                    .putString("last_selected_map_entry_id", editionEntry.id)
                    .apply()
            }
        } else {
            if (savedRegionName != null) {
                _selectedRegion.value = runCatching { PokemonRegion.valueOf(savedRegionName) }.getOrNull()
            }
            _selectedMapEntryId.value = savedEntryId
        }

        // 2. Persistent State Restoration: Active Pokemon Result Card
        val savedActiveState = savedStateHandle?.get<String>("last_active_state")
            ?: prefs.getString("last_active_state", "IDLE")
        val savedPokemonId = savedStateHandle?.get<Int>("last_viewed_pokemon_id")
            ?: prefs.getInt("last_viewed_pokemon_id", -1)
        val savedIsShiny = savedStateHandle?.get<Boolean>("last_viewed_is_shiny")
            ?: prefs.getBoolean("last_viewed_is_shiny", false)

        if (savedActiveState == "RESULT" && savedPokemonId > 0) {
            viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                var restored = pokemonDao.getPokemonById(savedPokemonId)
                if (restored == null) {
                    delay(350)
                    restored = pokemonDao.getPokemonById(savedPokemonId)
                }
                if (restored != null && _uiState.value is PokedexState.Idle) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        selectPokemon(
                            pokemon = restored,
                            isShiny = savedIsShiny,
                            autoSpeak = false, // Do not auto-play voice narration on cold restore
                            recordHistory = false
                        )
                    }
                }
            }
        }

        tts.onSpeakingStateChanged = { speaking ->
            _isSpeaking.value = speaking
        }

        tts.onVoicesLoaded = { voices ->
            _availableVoices.value = voices
        }

        syncTtsSettings()

        // Warm the large JSON caches in the background so the habitat map and guide never parse them on the UI thread.
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                com.example.pokedex.data.PokemonMapHabitatRepository.preload(getApplication())
                PokemonGameGuideRepository.preload(getApplication())
            } catch (e: Exception) {
                android.util.Log.w("PokedexViewModel", "JSON preload failed: ${e.message}")
            }
        }

        val assetVersion = prefs.getInt("pokemon_data_asset_version", 0)
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val sampleBulbasaur = pokemonDao.getPokemonById(1)
            val hasGoLore = sampleBulbasaur?.pokedexEntries?.contains("\"GO\"") == true
            if (assetVersion < PokedexDatabase.ASSET_DATA_VERSION || !hasGoLore) {
                // syncAssetData stamps the version pref itself, and only when it succeeds.
                PokedexDatabase.syncAssetData(getApplication(), pokemonDao)
            }
        }
        
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            pokemonDao.getAllPokemon().collect {
                _pokemonList.value = it
            }
        }
    }

    private fun syncTtsSettings() {
        tts.configure(
            profile = _voiceProfile.value,
            customVoice = _customVoiceName.value,
            dsp = _dspEnabled.value,
            pitch = _voicePitch.value,
            speed = _voiceSpeed.value
        )
    }

    fun setVoiceProfile(profile: VoiceProfile) {
        _voiceProfile.value = profile
        _dspEnabled.value = profile.defaultDsp
        _voicePitch.value = profile.defaultPitch
        _voiceSpeed.value = profile.defaultSpeed
        prefs.edit()
            .putString("voice_profile", profile.id)
            .putBoolean("dsp_enabled", profile.defaultDsp)
            .putFloat("voice_pitch", profile.defaultPitch)
            .putFloat("voice_speed", profile.defaultSpeed)
            .apply()
        syncTtsSettings()
    }

    fun setCustomVoiceName(voiceName: String?) {
        _customVoiceName.value = voiceName
        prefs.edit().putString("custom_voice_name", voiceName).apply()
        syncTtsSettings()
    }

    fun setDspEnabled(enabled: Boolean) {
        _dspEnabled.value = enabled
        prefs.edit().putBoolean("dsp_enabled", enabled).apply()
        syncTtsSettings()
    }

    fun setVoicePitch(pitch: Float) {
        _voicePitch.value = pitch
        prefs.edit().putFloat("voice_pitch", pitch).apply()
        syncTtsSettings()
    }

    fun setVoiceSpeed(speed: Float) {
        _voiceSpeed.value = speed
        prefs.edit().putFloat("voice_speed", speed).apply()
        syncTtsSettings()
    }

    fun testVoice() {
        tts.stop()
        _isSpeaking.value = false
        tts.speak("Dexter, Pokédex entry. All systems operational.")
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        prefs.edit().putString("last_search_query", query).apply()
        savedStateHandle?.set("last_search_query", query)
    }

    suspend fun getPreEvolution(name: String): PokemonEntity? {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            pokemonDao.getPreEvolution(name)
        }
    }

    suspend fun getFullEvolutionChain(pokemon: PokemonEntity): List<PokemonEntity> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            // 1. Walk up to the root (base form)
            var root = pokemon
            val visitedPre = mutableSetOf(pokemon.id)
            while (true) {
                val pre = pokemonDao.getPreEvolution(root.name) ?: break
                if (pre.id in visitedPre) break
                visitedPre.add(pre.id)
                root = pre
            }

            // 2. Walk down from root to build the full chain
            val chain = mutableListOf<PokemonEntity>()
            chain.add(root)
            var current = root
            val visitedNext = mutableSetOf(root.id)
            while (current.evolvesTo.isNotBlank()) {
                val nextNames = current.evolvesTo.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
                if (nextNames.isEmpty()) break

                // If one of the next evolutions is the target pokemon or leads to it, pick that path
                val chosenName = if (nextNames.contains(pokemon.name.lowercase())) {
                    pokemon.name.lowercase()
                } else {
                    var foundName = nextNames.first()
                    for (candidate in nextNames) {
                        val candPokemon = pokemonDao.getPokemonByName(candidate)
                        if (candPokemon != null && candPokemon.evolvesTo.lowercase().contains(pokemon.name.lowercase())) {
                            foundName = candidate
                            break
                        }
                    }
                    foundName
                }

                val nextPokemon = pokemonDao.getPokemonByName(chosenName) ?: break
                if (nextPokemon.id in visitedNext) break
                visitedNext.add(nextPokemon.id)
                chain.add(nextPokemon)
                current = nextPokemon
            }
            chain
        }
    }

    fun selectPokemonByName(name: String, evolvedFrom: String? = null) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val pokemon = pokemonDao.getPokemonByName(name)
            if (pokemon != null) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    selectPokemon(pokemon, evolvedFrom)
                }
            }
        }
    }

    fun selectPokemon(
        pokemon: PokemonEntity,
        evolvedFrom: String? = null,
        isBackNavigation: Boolean = false,
        isShiny: Boolean = false,
        autoSpeak: Boolean = true,
        recordHistory: Boolean = true
    ) {
        touchCoverSessionActivity()
        consensusJob?.cancel()
        consensusJob = null
        scanningJob?.cancel()
        if (!isBackNavigation && recordHistory) {
            val currentState = _uiState.value
            if (currentState is PokedexState.Result) {
                historyStack.add(currentState.pokemon)
            }
        }

        tts.stop()
        PokemonSoundPlayer.stop()
        _isSpeaking.value = false
        _uiState.value = PokedexState.Result(pokemon, isShiny = isShiny)

        // Clear search query so the list shows the scanned / selected Pokemon
        if (_searchQuery.value.isNotEmpty()) {
            _searchQuery.value = ""
            prefs.edit().putString("last_search_query", "").apply()
            savedStateHandle?.set("last_search_query", "")
        }

        // Ensure the active region filter includes the selected Pokemon
        val curRegion = _selectedRegion.value
        // Forms (id > 1025) have no debut region of their own and would default to Kanto,
        // so test the region against the form's base species instead.
        val regionProbe = if (pokemon.id > 1025) {
            val all = _pokemonList.value
            val baseId = pokemon.getCanonicalId(all)
            all.firstOrNull { it.id == baseId } ?: pokemon
        } else pokemon
        if (curRegion != null && !curRegion.matches(pokemon) && !curRegion.matches(regionProbe)) {
            val matchingRegion = com.example.pokedex.data.PokemonRegion.values().firstOrNull {
                it != com.example.pokedex.data.PokemonRegion.POKEMON_GO &&
                it != com.example.pokedex.data.PokemonRegion.COSTUMES &&
                it.matches(regionProbe)
            }
            selectRegion(matchingRegion)
        }

        // Persist active view state
        prefs.edit()
            .putString("last_active_state", "RESULT")
            .putInt("last_viewed_pokemon_id", pokemon.id)
            .putBoolean("last_viewed_is_shiny", isShiny)
            .apply()
        savedStateHandle?.set("last_active_state", "RESULT")
        savedStateHandle?.set("last_viewed_pokemon_id", pokemon.id)
        savedStateHandle?.set("last_viewed_is_shiny", isShiny)

        val baseFormName = PokemonFormDetector.formatFormDisplayName(pokemon.name)
        val capitalizedName = if (isShiny) "Shiny $baseFormName" else baseFormName

        val capitalizedEvo = evolvedFrom?.replace("-", " ")
            ?.split(" ")
            ?.joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

        val evoText = if (capitalizedEvo != null) {
            "${capitalizedName}, the evolved form of ${capitalizedEvo}. "
        } else {
            "${capitalizedName}. "
        }

        val typeText = "It is a ${pokemon.type.replace("/", " and ")} type Pokemon. "
        val rawFlavor = getEffectiveFlavorText(pokemon)
        val cleanedFlavor = rawFlavor.replace("\n", " ").replace("\u000c", " ").replace("\\f", " ").replace(Regex("\\s+"), " ").trim()

        val canAutoSpeak = autoSpeak && !_showTutorial.value && _hasCompletedFirstTutorialStep.value

        if (canAutoSpeak && _autoReadDexEntry.value) {
            tts.speak("${evoText}${typeText}${cleanedFlavor}")
        }

        if (canAutoSpeak && _autoPlayCryEntry.value) {
            playPokemonCry(pokemon.id)
        }
    }

    fun readFlavorText(pokemon: PokemonEntity, flavorText: String, isShiny: Boolean = false) {
        if (_showTutorial.value && !_hasCompletedFirstTutorialStep.value) return
        tts.stop()
        _isSpeaking.value = false
        val baseFormName = PokemonFormDetector.formatFormDisplayName(pokemon.name)
        val capitalizedName = if (isShiny) "Shiny $baseFormName" else baseFormName



        val typeText = "It is a ${pokemon.type.replace("/", " and ")} type Pokemon. "
        val cleaned = flavorText
            .replace("[", "")
            .replace("]", ":")
            .replace("\n", " ")
            .replace("\u000c", " ")
            .replace("\\f", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        tts.speak("${capitalizedName}. ${typeText}${cleaned}")
    }

    fun speakCustomText(text: String) {
        if (_showTutorial.value && !_hasCompletedFirstTutorialStep.value) return
        tts.stop()
        _isSpeaking.value = false
        tts.speak(text)
    }

    fun selectPokemonById(id: Int) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val pokemon = pokemonDao.getPokemonById(id)
            if (pokemon != null) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    selectPokemon(pokemon)
                }
            }
        }
    }

    fun goBack() {
        if (historyStack.isNotEmpty()) {
            val previousPokemon = historyStack.removeAt(historyStack.size - 1)
            selectPokemon(previousPokemon, isBackNavigation = true)
        } else {
            resetState()
        }
    }

    fun selectPreviousPokemon() {
        val current = (_uiState.value as? PokedexState.Result)?.pokemon ?: return
        val canonicalId = current.getCanonicalId(_pokemonList.value)
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val prev = pokemonDao.getPreviousPokemon(canonicalId) ?: pokemonDao.getLastPokemon()
            if (prev != null) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                selectPokemon(prev, isBackNavigation = false)
            }
        }
    }

    fun selectNextPokemon() {
        val current = (_uiState.value as? PokedexState.Result)?.pokemon ?: return
        val canonicalId = current.getCanonicalId(_pokemonList.value)
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val next = pokemonDao.getNextPokemon(canonicalId) ?: pokemonDao.getFirstPokemon()
            if (next != null) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                selectPokemon(next, isBackNavigation = false)
            }
        }
    }

    private data class FrameResult(
        val topIndex: Int,
        val topVal: Float,
        val secondIndex: Int,
        val secondVal: Float,
        val probabilities: FloatArray,
        val bitmap: Bitmap
    )

    private val rollingFrames = ArrayDeque<FrameResult>()
    private val MAX_ROLLING_FRAMES = 12
    val GLARE_ATTRACTORS = setOf("volbeat", "illumise")
    private var scanningJob: Job? = null
    private var consensusJob: Job? = null
    private var scanSettlingUntil = 0L
    // Shared between the camera thread, IO analysis jobs and the main thread.
    private val isAnalyzing = java.util.concurrent.atomic.AtomicBoolean(false)
    @Volatile private var lockStreakCandidate = -1
    @Volatile private var lockStreakFrames = 0
    @Volatile private var sharpestBitmap: Bitmap? = null
    @Volatile private var highestStreakConfidence = 0f

    fun startScanning() {
        touchCoverSessionActivity()
        consensusJob?.cancel()
        consensusJob = null
        scanningJob?.cancel()
        tts.stop()
        PokemonSoundPlayer.stop()
        _isSpeaking.value = false
        _uiState.value = PokedexState.Scanning
        _scanStatusText.value = "FOCUSING..."
        synchronized(rollingFrames) {
            rollingFrames.clear()
        }
        lockStreakCandidate = -1
        lockStreakFrames = 0
        _scanStreak.value = 0
        _scanProgress.value = 0f
        _scannerTelemetry.value = ""
        _candidateForms.value = emptyList()
        _isCandidateShiny.value = false
        _detectedFormReason.value = null
        sharpestBitmap = null
        highestStreakConfidence = 0f
        // Quick 400ms settle for camera auto-focus/exposure
        scanSettlingUntil = System.currentTimeMillis() + 800L

        scanningJob = viewModelScope.launch {
            delay(60_000) // 60-second inactivity timeout
            if (_uiState.value is PokedexState.Scanning) {
                tts.stop()
                _isSpeaking.value = false
                tts.speak("No Pokemon detected.")
                _uiState.value = PokedexState.Error("NO POKEMON DETECTED")
                delay(2500)
                _uiState.value = PokedexState.Idle
            }
        }
    }

    private var lastFrameLogMs = 0L

    private fun logScannerTelemetry(msg: String) {
        try {
            val app = getApplication<android.app.Application>()
            val logFile = java.io.File(app.filesDir, "scanner_telemetry.log")
            if (logFile.length() > 2_000_000) {
                val backup = java.io.File(app.filesDir, "scanner_telemetry.old.log")
                logFile.renameTo(backup)
            }
            val ts = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", java.util.Locale.US).format(java.util.Date())
            logFile.appendText("$ts $msg\n")
        } catch (_: Exception) {}
    }

    fun preloadPokemonSprite(pokemon: PokemonEntity, isShiny: Boolean = false) {
        try {
            val spriteUri = if (pokemon.id in 1..151 && !isShiny) {
                "file:///android_asset/sprites/${pokemon.id}.png"
            } else if (isShiny && !pokemon.shinySpriteUrl.isNullOrEmpty()) {
                pokemon.shinySpriteUrl
            } else {
                pokemon.spriteUrl
            }
            val request = coil.request.ImageRequest.Builder(getApplication())
                .data(spriteUri)
                .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                .build()
            coil.Coil.imageLoader(getApplication()).enqueue(request)
        } catch (_: Exception) {}
    }

    private fun lockConsensus(pokemon: PokemonEntity, bitmap: Bitmap?, isShiny: Boolean = _isCandidateShiny.value) {
        consensusJob?.cancel()
        consensusJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            if (_uiState.value !is PokedexState.Scanning) return@launch

            android.util.Log.d("PokedexViewModel", "Consensus LOCKED on: ${pokemon.name}!")
            logScannerTelemetry("Consensus LOCKED: ${pokemon.name} (#${pokemon.id})")
            val formTitle = PokemonFormDetector.formatFormDisplayName(pokemon.name)
            val displayTitle = if (isShiny) "✨ SHINY ${formTitle.uppercase()}" else formTitle.uppercase()
            _scanStatusText.value = "LOCKED: $displayTitle!"
            scanningJob?.cancel()
            val finalBitmap = bitmap ?: sharpestBitmap

            synchronized(rollingFrames) { rollingFrames.clear() }
            lockStreakCandidate = -1
            lockStreakFrames = 0
            _scanStreak.value = 0
            _scanProgress.value = 0f
            _candidatePokemon.value = pokemon
            tts.stop()
            _isSpeaking.value = false

            preloadPokemonSprite(pokemon, isShiny)

            if (_playFanfare.value && finalBitmap != null) {
                _uiState.value = PokedexState.WhosThat(finalBitmap, pokemon = pokemon, isShiny = isShiny)
                PokemonSoundPlayer.playWhosThatPokemon(getApplication())
                delay(WHOS_THAT_FANFARE_DELAY_MS)
            }

            if (!isActive) return@launch

            if (_playCryOnReveal.value) {
                PokemonSoundPlayer.playPokemonCry(getApplication(), pokemon.id)
            }

            if (_playVoiceReveal.value && finalBitmap != null) {
                _uiState.value = PokedexState.Reveal(pokemon, finalBitmap, isShiny = isShiny)
                val announcement = if (isShiny) "It's a Shiny $formTitle!" else "It's $formTitle!"
                tts.speak(announcement)
                delay(REVEAL_HOLD_DELAY_MS)
            }

            if (!isActive) return@launch

            selectPokemon(pokemon, isShiny = isShiny)
        }
    }

    fun triggerManualLock() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val labels = classifier.getLabels()
            val candidateId = lockStreakCandidate
            val candidateLabel = if (candidateId != -1) labels.getOrNull(candidateId) else null
            val rawCandName = candidateLabel?.let { nameMatcher.extractName(it) }
            var pokemon = _candidatePokemon.value
                ?: rawCandName?.let { pokemonDao.getPokemonByName(it) }

            // Fallback: If lockStreakCandidate was -1, get the highest candidate from rolling frames
            if (pokemon == null) {
                val snapshot = synchronized(rollingFrames) { rollingFrames.toList() }
                if (snapshot.isNotEmpty()) {
                    val lastFrame = snapshot.last()
                    val fallbackLabel = labels.getOrNull(lastFrame.topIndex)
                    val fallbackName = fallbackLabel?.let { nameMatcher.extractName(it) }
                    pokemon = fallbackName?.let { pokemonDao.getPokemonByName(it) }
                }
            }

            if (pokemon != null && _uiState.value is PokedexState.Scanning) {
                logScannerTelemetry("Manual tap-to-lock triggered on: ${pokemon.name}")
                lockConsensus(pokemon, sharpestBitmap, isShiny = _isCandidateShiny.value)
            } else {
                logScannerTelemetry("Manual tap-to-lock: No candidate available")
            }
        }
    }

    fun onImageAnalyzed(bitmap: Bitmap) {
        if (_uiState.value !is PokedexState.Scanning) {
            synchronized(rollingFrames) { rollingFrames.clear() }
            lockStreakCandidate = -1
            lockStreakFrames = 0
            _scanProgress.value = 0f
            _scannerTelemetry.value = ""
        _candidateForms.value = emptyList()
        _isCandidateShiny.value = false
        _detectedFormReason.value = null
            return
        }
        
        // A gallery photo is being analyzed: live camera frames must not lock or cancel it.
        if (activeGalleryRunId != 0) return

        // Skip frames during the quick initial settling period
        if (System.currentTimeMillis() < scanSettlingUntil) {
            _scanStatusText.value = "FOCUSING..."
            return
        }

        if (!isAnalyzing.compareAndSet(false, true)) return

        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val labels = classifier.getLabels()
                val probs = classifier.getProbabilities(bitmap)

                // Find top 2 indices for this frame
                var top1Idx = 0
                var top1Val = -1f
                var top2Idx = 0
                var top2Val = -1f

                for (i in probs.indices) {
                    val p = probs[i]
                    if (p > top1Val) {
                        top2Val = top1Val
                        top2Idx = top1Idx
                        top1Val = p
                        top1Idx = i
                    } else if (p > top2Val) {
                        top2Val = p
                        top2Idx = i
                    }
                }

                val rawTop1Label = labels.getOrNull(top1Idx)
                val rawTop1Name = rawTop1Label?.let { nameMatcher.extractName(it)?.lowercase() }
                if (rawTop1Name in GLARE_ATTRACTORS && top1Val < 0.60f) {
                    // Specular Glare Attenuation Filter: Suppress glare false-positive in raw distribution
                    probs[top1Idx] *= 0.25f

                    // Re-calculate top 1 & top 2 for this frame
                    top1Idx = 0
                    top1Val = -1f
                    top2Idx = 0
                    top2Val = -1f
                    for (i in probs.indices) {
                        val p = probs[i]
                        if (p > top1Val) {
                            top2Val = top1Val
                            top2Idx = top1Idx
                            top1Val = p
                            top1Idx = i
                        } else if (p > top2Val) {
                            top2Val = p
                            top2Idx = i
                        }
                    }
                }

                val frameResult = FrameResult(
                    topIndex = top1Idx,
                    topVal = top1Val,
                    secondIndex = top2Idx,
                    secondVal = top2Val,
                    probabilities = probs,
                    bitmap = bitmap
                )

                val framesSnapshot: List<FrameResult>
                synchronized(rollingFrames) {
                    rollingFrames.addLast(frameResult)
                    if (rollingFrames.size > MAX_ROLLING_FRAMES) {
                        rollingFrames.removeFirst()
                    }
                    framesSnapshot = rollingFrames.toList()
                }

                if (framesSnapshot.isEmpty()) return@launch

                // 1. Recency-Decayed Multi-Frame Softmax Fusion with Outlier Soft-Clipping
                val fusedProbs = FloatArray(labels.size)
                var totalWeight = 0f
                val nFrames = framesSnapshot.size

                for (i in framesSnapshot.indices) {
                    val f = framesSnapshot[i]
                    // Soft-clip raw frame confidence at 0.60f so one glitched frame cannot hijack the window
                    val clippedConf = minOf(f.topVal, 0.75f).coerceAtLeast(0.02f)
                    // Exponential recency decay: newest frame has weight 1.0, oldest in 8-frame buffer ~0.32
                    val recencyWeight = Math.pow(0.85, (nFrames - 1 - i).toDouble()).toFloat()
                    val weight = clippedConf * recencyWeight
                    totalWeight += weight
                    for (j in f.probabilities.indices) {
                        fusedProbs[j] += f.probabilities[j] * weight
                    }
                }

                if (totalWeight > 0f) {
                    for (i in fusedProbs.indices) {
                        fusedProbs[i] /= totalWeight
                    }
                }

                val negIdx = TFLiteClassifier.findNegativeIndex(labels)

                // Find best Pokémon candidates across multi-frame fused window (excluding `no_pokemon`)
                val gate = TFLiteClassifier.evaluateDetectionGate(
                    probs = fusedProbs,
                    labels = labels,
                    minConfidence = 0.16f,
                    strongConfidenceBypass = 0.40f,
                    minMargin = 0.03f,
                    minRatio = 1.25f,
                    maxNoPokemonProb = 0.28f,
                    maxNoPokemonRatio = 0.85f
                )

                var fusedTop1Idx = gate.bestPokemonIndex.coerceAtLeast(0)
                var fusedTop1Val = gate.bestPokemonProb
                var fusedTop2Idx = 0
                var fusedTop2Val = -1f
                for (i in fusedProbs.indices) {
                    if (i == fusedTop1Idx || i == negIdx || TFLiteClassifier.isNegativeLabel(labels.getOrNull(i))) continue
                    val p = fusedProbs[i]
                    if (p > fusedTop2Val) {
                        fusedTop2Val = p
                        fusedTop2Idx = i
                    }
                }
                fusedTop2Val = fusedTop2Val.coerceAtLeast(0f)

                val fusedTop1Label = labels.getOrNull(fusedTop1Idx) ?: "UNKNOWN"
                val fusedTop2Label = labels.getOrNull(fusedTop2Idx) ?: "UNKNOWN"
                val top1DisplayName = nameMatcher.extractName(fusedTop1Label)?.uppercase() ?: "POKEMON"
                val top2DisplayName = nameMatcher.extractName(fusedTop2Label)?.uppercase() ?: "--"

                // 2. Multi-Tier Background & Ambient Clutter Rejection
                val MIN_ACQUISITION_CONFIDENCE = 0.16f
                val leadMargin = fusedTop1Val - fusedTop2Val
                val leadRatio = if (fusedTop2Val > 0f) fusedTop1Val / fusedTop2Val else 10f
                val isRecognizedTarget = gate.isPokemon

                if (!isRecognizedTarget) {
                    // Non-Pokémon object, grass, or scenery: decay streak and surface NO POKÉMON FOUND
                    lockStreakFrames = maxOf(0, lockStreakFrames - 2)
                    if (lockStreakFrames == 0) {
                        lockStreakCandidate = -1
                        highestStreakConfidence = 0f
                        _candidatePokemon.value = null
                        _scanProgress.value = 0f
                        _scanStreak.value = 0
                        _scanStatusText.value = if (gate.rejectionReason == "NEGATIVE_CLASS" || fusedTop1Val >= 0.05f) {
                            "NO POKÉMON FOUND"
                        } else {
                            "SEARCHING FOR POKÉMON..."
                        }
                    } else {
                        _scanStreak.value = lockStreakFrames
                        _scanProgress.value = (lockStreakFrames.toFloat() / 20f).coerceIn(0f, 1f)
                    }
                    val rejectionTelemetry = if (gate.rejectionReason == "NEGATIVE_CLASS") {
                        "NO POKÉMON FOUND (${(gate.noPokemonProb * 100).toInt()}% bg)"
                    } else if (fusedTop1Val >= 0.05f) {
                        "NO POKÉMON FOUND • #1: $top1DisplayName (${(fusedTop1Val * 100).toInt()}%)"
                    } else {
                        "SEARCHING... (NO TARGET DETECTED)"
                    }
                    _scannerTelemetry.value = rejectionTelemetry
                    if (gate.noPokemonProb >= 0.20f || fusedTop1Val >= 0.10f) {
                        logScannerTelemetry("Frame REJECT (${gate.rejectionReason}): bg=${"%.3f".format(gate.noPokemonProb)}, top1=$fusedTop1Label(${"%.3f".format(fusedTop1Val)})")
                    }
                    return@launch
                }

                // 3. Responsive Candidate Selection & Usurpation (Eliminates the 1.35x Sticky Lockout Trap)
                val activeCand = lockStreakCandidate
                val effectiveLeaderIdx: Int
                val effectiveLeaderVal: Float

                if (activeCand != -1 && lockStreakFrames > 0) {
                    val activeVal = fusedProbs.getOrElse(activeCand) { 0f }
                    if (fusedTop1Idx == activeCand) {
                        effectiveLeaderIdx = activeCand
                        effectiveLeaderVal = fusedTop1Val
                    } else if (activeVal < MIN_ACQUISITION_CONFIDENCE || activeVal < 0.08f) {
                        // Active candidate collapsed: immediately switch to new leader!
                        effectiveLeaderIdx = fusedTop1Idx
                        effectiveLeaderVal = fusedTop1Val
                    } else if (fusedTop1Val >= activeVal + 0.03f) {
                        // Challenger has a clean lead (+3% margin): switch candidate responsively
                        effectiveLeaderIdx = fusedTop1Idx
                        effectiveLeaderVal = fusedTop1Val
                    } else {
                        // Minor statistical tie/jitter: preserve active candidate for stability
                        effectiveLeaderIdx = activeCand
                        effectiveLeaderVal = activeVal
                    }
                } else {
                    effectiveLeaderIdx = fusedTop1Idx
                    effectiveLeaderVal = fusedTop1Val
                }

                val effectiveLabel = labels.getOrNull(effectiveLeaderIdx) ?: "UNKNOWN"
                val rawCandName = nameMatcher.extractName(effectiveLabel)
                val candName = rawCandName?.uppercase() ?: "POKEMON"

                // 3B. Resilient Candidate Selection & Soft Streak Decay
                if (effectiveLeaderIdx == lockStreakCandidate) {
                    lockStreakFrames++
                    if (effectiveLeaderVal > highestStreakConfidence) {
                        highestStreakConfidence = effectiveLeaderVal
                        sharpestBitmap = bitmap
                    }
                } else if (lockStreakFrames >= 5) {
                    // Soft decay: a momentary single-frame glare/jitter only decays the streak by 3
                    // rather than wiping out accumulated progress!
                    lockStreakFrames = maxOf(1, lockStreakFrames - 3)
                } else {
                    // Incumbent is exhausted or had low momentum: switch to new candidate
                    lockStreakCandidate = effectiveLeaderIdx
                    lockStreakFrames = 1
                    highestStreakConfidence = effectiveLeaderVal
                    sharpestBitmap = bitmap
                }

                // 4. Graduated Multi-Tier Auto-Locking (Human-Crafted Temporal Runway)
                // Tier 1: Ultra-High Confidence (>= 75%) -> Lock in 16 frames (~1.1s)
                // Tier 2: High Confidence (>= 50%) -> Lock in 22 frames (~1.5s)
                // Tier 3: Moderate Confidence (>= 35%) & Lead Ratio >= 1.40x -> Lock in 28 frames (~1.9s)
                // Tier 4: Borderline / Complex (< 35%) -> Advisory Mode (999 frames), NEVER auto-locks
                val currentLeadRatio = fusedTop1Val / maxOf(fusedTop2Val, 0.01f)
                val currentMargin = fusedTop1Val - fusedTop2Val
                val effectiveTargetConf = maxOf(effectiveLeaderVal, highestStreakConfidence * 0.88f)
                val isGlareAttractor = rawCandName?.lowercase() in GLARE_ATTRACTORS
                val targetLockFrames = when {
                    isGlareAttractor && effectiveTargetConf < 0.60f -> 999 // Strictly forbid auto-locking glare
                    effectiveTargetConf >= 0.70f -> 14 // ~1.2s - lets CameraX auto-exposure and reticle settle
                    effectiveTargetConf >= 0.50f -> 18 // ~1.5s - gives user authentic "LOCKING IN 3.. 2.. 1.." countdown
                    effectiveTargetConf >= 0.30f -> 22 // ~1.8s
                    effectiveTargetConf >= 0.22f && currentLeadRatio >= 1.45f -> 25 // ~2.1s
                    effectiveTargetConf >= 0.20f && currentLeadRatio >= 1.80f -> 28 // ~2.4s
                    else -> 999 // Advisory mode: never auto-locks on weak/grass guesses
                }

                val maxDisplayFrames = if (targetLockFrames <= 30) targetLockFrames else 999
                val progressPct = if (targetLockFrames <= 30) (lockStreakFrames.toFloat() / targetLockFrames.toFloat()).coerceIn(0f, 1f) else 0f
                _scanProgress.value = progressPct
                _scanStreak.value = lockStreakFrames

                if (lockStreakFrames > 0 && rawCandName != null) {
                    val currentCand = _candidatePokemon.value
                    val currentCanonicalName = currentCand?.let { 
                        val baseId = it.getCanonicalId(_pokemonList.value)
                        _pokemonList.value.firstOrNull { b -> b.id == baseId }?.name ?: it.name
                    }

                    if (currentCand == null || !currentCanonicalName.equals(rawCandName, ignoreCase = true)) {
                        val baseEntity = pokemonDao.getPokemonByName(rawCandName)
                        if (baseEntity != null) {
                            val formList = if (baseEntity.forms.isNotBlank()) {
                                val names = baseEntity.forms.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                pokemonDao.getPokemonByNames(names)
                            } else {
                                emptyList()
                            }
                            _candidateForms.value = formList

                            val sampleBitmap = sharpestBitmap ?: bitmap
                            val disambiguation = PokemonFormDetector.disambiguate(
                                bitmap = sampleBitmap,
                                basePokemon = baseEntity,
                                availableForms = formList
                            )
                            _isCandidateShiny.value = disambiguation.isShiny
                            _detectedFormReason.value = disambiguation.reason

                            val resolvedEntity = if (disambiguation.resolvedFormName.equals(baseEntity.name, ignoreCase = true)) {
                                baseEntity
                            } else {
                                formList.firstOrNull { it.name.equals(disambiguation.resolvedFormName, ignoreCase = true) } ?: baseEntity
                            }
                            _candidatePokemon.value = resolvedEntity
                            preloadPokemonSprite(resolvedEntity, _isCandidateShiny.value)
                        }
                    } else {
                        // Periodic re-evaluation as clearer / sharper / better-exposed frames arrive
                        if (lockStreakFrames % 3 == 0) {
                            val baseEntity = pokemonDao.getPokemonByName(rawCandName)
                            if (baseEntity != null) {
                                val forms = _candidateForms.value
                                val sampleBitmap = sharpestBitmap ?: bitmap
                                val disambiguation = PokemonFormDetector.disambiguate(
                                    bitmap = sampleBitmap,
                                    basePokemon = baseEntity,
                                    availableForms = forms
                                )
                                _isCandidateShiny.value = disambiguation.isShiny
                                _detectedFormReason.value = disambiguation.reason
                                val resolvedEntity = if (disambiguation.resolvedFormName.equals(baseEntity.name, ignoreCase = true)) {
                                    baseEntity
                                } else {
                                    forms.firstOrNull { it.name.equals(disambiguation.resolvedFormName, ignoreCase = true) } ?: baseEntity
                                }
                                _candidatePokemon.value = resolvedEntity
                                preloadPokemonSprite(resolvedEntity, _isCandidateShiny.value)
                            }
                        }
                    }
                } else if (lockStreakFrames == 0) {
                    _candidatePokemon.value = null
                    _candidateForms.value = emptyList()
                    _isCandidateShiny.value = false
                    _detectedFormReason.value = null
                }

                val candidateEntity = _candidatePokemon.value
                val activeFormTitle = if (candidateEntity != null) PokemonFormDetector.formatFormDisplayName(candidateEntity.name).uppercase() else candName
                val displayCandTitle = if (_isCandidateShiny.value) "✨ SHINY $activeFormTitle" else activeFormTitle

                when {
                    lockStreakFrames == 0 -> _scanStatusText.value = "SEARCHING FOR POKÉMON..."
                    targetLockFrames == 999 -> _scanStatusText.value = "ACQUIRING: $displayCandTitle (TAP LOCK)"
                    progressPct < 0.25f -> _scanStatusText.value = "ACQUIRING: $displayCandTitle..."
                    progressPct < 0.50f -> _scanStatusText.value = "LOCKING IN 3..."
                    progressPct < 0.75f -> _scanStatusText.value = "LOCKING IN 2..."
                    progressPct < 1.0f -> _scanStatusText.value = "LOCKING IN 1..."
                    else -> _scanStatusText.value = "LOCKED: $displayCandTitle!"
                }

                val telemetryStr = "#1: $top1DisplayName (${(fusedTop1Val * 100).toInt()}%) | #2: $top2DisplayName (${(fusedTop2Val * 100).toInt()}%)"
                _scannerTelemetry.value = telemetryStr

                val logLine = "Frame: lead=$displayCandTitle(${"%.4f".format(effectiveLeaderVal)}), top1=$fusedTop1Label(${"%.4f".format(fusedTop1Val)}), top2=$fusedTop2Label(${"%.4f".format(fusedTop2Val)}), streak=$lockStreakFrames/$targetLockFrames"
                val nowMs = android.os.SystemClock.elapsedRealtime()
                if (nowMs - lastFrameLogMs >= 1000L) {
                    lastFrameLogMs = nowMs
                    android.util.Log.d("PokedexViewModel", logLine)
                    logScannerTelemetry(logLine)
                }

                // 5. Consensus Locked: Reached targetLockFrames AND meets minimum confidence
                val minConfidenceForLock = if (currentLeadRatio >= 2.00f) 0.20f else if (currentLeadRatio >= 1.50f) 0.24f else 0.28f
                if (lockStreakFrames >= targetLockFrames && targetLockFrames <= 30 && highestStreakConfidence >= minConfidenceForLock && effectiveLeaderVal >= minConfidenceForLock) {
                    if (rawCandName?.lowercase() in GLARE_ATTRACTORS && highestStreakConfidence < 0.60f) {
                        return@launch
                    }
                    val resolvedPokemon = _candidatePokemon.value ?: rawCandName?.let { pokemonDao.getPokemonByName(it) }
                    if (resolvedPokemon != null && _uiState.value is PokedexState.Scanning) {
                        lockConsensus(resolvedPokemon, sharpestBitmap ?: bitmap, isShiny = _isCandidateShiny.value)
                        return@launch
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("PokedexViewModel", "Error in onImageAnalyzed", e)
            } finally {
                isAnalyzing.set(false)
            }
        }
    }

    // Non-zero while a gallery analysis owns the Scanning state; see onImageAnalyzed().
    @Volatile private var activeGalleryRunId = 0
    private var galleryRunCounter = 0

    fun analyzeGalleryImage(rawBitmap: Bitmap) {
        scanningJob?.cancel()
        tts.stop()
        _isSpeaking.value = false
        val galleryRunId = ++galleryRunCounter
        activeGalleryRunId = galleryRunId

        _uiState.value = PokedexState.Scanning
        _scanStatusText.value = "ANALYZING IMAGE..."

        consensusJob?.cancel()
        consensusJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // 1. Standard 100% 1:1 Center Crop for display & primary inference (off the UI thread)
                val minDim = minOf(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
                val cropX = (rawBitmap.width - minDim) / 2
                val cropY = (rawBitmap.height - minDim) / 2
                val bitmap = Bitmap.createBitmap(rawBitmap, cropX, cropY, minDim, minDim)

                val labels = classifier.getLabels()
                val crops = mutableListOf<Bitmap>(bitmap)

                // 2. Tighter 75% & 50% Center Crops (catches small 16-bit/voxel followers, screenshots, cards)
                val inner75 = (minDim * 0.75f).toInt().coerceAtLeast(32)
                if (inner75 < minDim) {
                    val ix = (rawBitmap.width - inner75) / 2
                    val iy = (rawBitmap.height - inner75) / 2
                    crops.add(Bitmap.createBitmap(rawBitmap, ix, iy, inner75, inner75))
                }
                val inner50 = (minDim * 0.50f).toInt().coerceAtLeast(32)
                if (inner50 < inner75) {
                    val ix = (rawBitmap.width - inner50) / 2
                    val iy = (rawBitmap.height - inner50) / 2
                    crops.add(Bitmap.createBitmap(rawBitmap, ix, iy, inner50, inner50))
                }

                // 3. Full-Image Square Letterbox Fit (preserves full silhouette on tall/wide photos)
                if (rawBitmap.width != rawBitmap.height) {
                    val maxDim = maxOf(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
                    val fitted = Bitmap.createBitmap(maxDim, maxDim, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(fitted)
                    canvas.drawColor(android.graphics.Color.rgb(245, 245, 245))
                    val left = (maxDim - rawBitmap.width) / 2f
                    val top = (maxDim - rawBitmap.height) / 2f
                    canvas.drawBitmap(rawBitmap, left, top, null)
                    crops.add(fitted)
                }

                // Evaluate per-crop distributions; ignore grass-dominated outer crops if a tight crop spots a Pokémon
                val perCropResults = mutableListOf<Pair<FloatArray, TFLiteClassifier.Companion.DetectionGateResult>>()
                for (cropBmp in crops) {
                    val cropProbs = classifier.getProbabilities(cropBmp)
                    val rawGate = TFLiteClassifier.evaluateDetectionGate(
                        probs = cropProbs,
                        labels = labels,
                        minConfidence = 0.16f,
                        strongConfidenceBypass = 0.36f,
                        minMargin = 0.025f,
                        minRatio = 1.25f,
                        maxNoPokemonProb = 0.35f,
                        maxNoPokemonRatio = 0.90f
                    )
                    val topSpIdx = rawGate.bestPokemonIndex
                    if (topSpIdx in cropProbs.indices) {
                        val rawSpName = labels.getOrNull(topSpIdx)?.let { nameMatcher.extractName(it)?.lowercase() }
                        if (rawSpName in GLARE_ATTRACTORS && cropProbs[topSpIdx] < 0.60f) {
                            cropProbs[topSpIdx] *= 0.25f
                        }
                    }
                    val postGate = TFLiteClassifier.evaluateDetectionGate(
                        probs = cropProbs,
                        labels = labels,
                        minConfidence = 0.16f,
                        strongConfidenceBypass = 0.36f,
                        minMargin = 0.025f,
                        minRatio = 1.25f,
                        maxNoPokemonProb = 0.35f,
                        maxNoPokemonRatio = 0.90f
                    )
                    perCropResults.add(cropProbs to postGate)
                }

                val validCrops = perCropResults.filter { (_, g) -> g.isPokemon }
                val activeCrops = if (validCrops.isNotEmpty()) validCrops else perCropResults

                val fusedProbs = FloatArray(labels.size)
                var totalWeight = 0f
                for ((cropProbs, gate) in activeCrops) {
                    val w = if (gate.isPokemon) gate.bestPokemonProb.coerceAtLeast(0.10f) else 0.10f
                    totalWeight += w
                    for (i in cropProbs.indices) {
                        fusedProbs[i] += cropProbs[i] * w
                    }
                }
                if (totalWeight > 0f) {
                    for (i in fusedProbs.indices) {
                        fusedProbs[i] /= totalWeight
                    }
                }

                val finalGate = TFLiteClassifier.evaluateDetectionGate(
                    probs = fusedProbs,
                    labels = labels,
                    minConfidence = 0.20f,
                    strongConfidenceBypass = 0.40f,
                    minMargin = 0.03f,
                    minRatio = 1.25f,
                    maxNoPokemonProb = 0.32f,
                    maxNoPokemonRatio = 0.85f
                )

                val negIdx = TFLiteClassifier.findNegativeIndex(labels)
                val topCandidates = fusedProbs.withIndex()
                    .filter { it.index != negIdx && !TFLiteClassifier.isNegativeLabel(labels.getOrNull(it.index)) }
                    .sortedByDescending { it.value }
                    .take(5)
                var logStr = "Gallery Multi-Crop Top 3: "
                for (p in topCandidates.take(3)) {
                    logStr += "${labels.getOrNull(p.index)} (${"%.4f".format(p.value)}), "
                }
                logStr += "| bg=${"%.3f".format(finalGate.noPokemonProb)} validCrops=${validCrops.size}/${perCropResults.size}"
                android.util.Log.d("PokedexViewModel", logStr)
                logScannerTelemetry(logStr)

                if (!finalGate.isPokemon && validCrops.none { (_, g) -> g.bestPokemonProb >= 0.30f }) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        _scanStatusText.value = "NO POKÉMON FOUND"
                        tts.stop()
                        _isSpeaking.value = false
                        tts.speak("No Pokémon found.")
                        _uiState.value = PokedexState.Error("NO POKÉMON FOUND")
                    }
                    return@launch
                }

                var basePokemon: PokemonEntity? = null
                for (cand in topCandidates) {
                    val label = labels.getOrNull(cand.index) ?: continue
                    val extracted = nameMatcher.extractName(label) ?: label.lowercase().trim()
                    basePokemon = pokemonDao.getPokemonByName(extracted)
                        ?: pokemonDao.getPokemonByName(label.lowercase().trim())
                        ?: pokemonDao.getPokemonByName(extracted.substringBefore("-"))
                    if (basePokemon != null) break
                }

                if (basePokemon != null) {
                    val formList = if (basePokemon.forms.isNotBlank()) {
                        val names = basePokemon.forms.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        pokemonDao.getPokemonByNames(names)
                    } else {
                        emptyList()
                    }
                    val disambiguation = PokemonFormDetector.disambiguate(bitmap, basePokemon, formList)
                    val pokemon = if (disambiguation.resolvedFormName.equals(basePokemon.name, ignoreCase = true)) {
                        basePokemon
                    } else {
                        formList.firstOrNull { it.name.equals(disambiguation.resolvedFormName, ignoreCase = true) } ?: basePokemon
                    }
                    val isShiny = disambiguation.isShiny
                    val formTitle = PokemonFormDetector.formatFormDisplayName(pokemon.name)

                    // Audio players, TTS and selection must run on the main thread.
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        tts.stop()
                        _isSpeaking.value = false

                        preloadPokemonSprite(pokemon, isShiny)

                        if (_playFanfare.value) {
                            _uiState.value = PokedexState.WhosThat(bitmap, pokemon = pokemon, isShiny = isShiny)
                            PokemonSoundPlayer.playWhosThatPokemon(getApplication())
                            delay(WHOS_THAT_FANFARE_DELAY_MS)
                        }

                        if (!isActive) return@withContext

                        if (_playCryOnReveal.value) {
                            PokemonSoundPlayer.playPokemonCry(getApplication(), pokemon.id)
                        }

                        if (_playVoiceReveal.value) {
                            _uiState.value = PokedexState.Reveal(pokemon, bitmap, isShiny = isShiny)
                            val announcement = if (isShiny) "It's a Shiny $formTitle!" else "It's $formTitle!"
                            tts.speak(announcement)
                            delay(REVEAL_HOLD_DELAY_MS)
                        }

                        if (!isActive) return@withContext

                        selectPokemon(pokemon, isShiny = isShiny)
                    }
                    return@launch
                }

                _scanStatusText.value = "NO POKÉMON FOUND"
                _uiState.value = PokedexState.Error("NO POKÉMON FOUND")
            } catch (e: Exception) {
                android.util.Log.e("PokedexViewModel", "Error analyzing gallery image", e)
                if (isActive) {
                    _scanStatusText.value = "NO POKÉMON FOUND"
                    _uiState.value = PokedexState.Error("NO POKÉMON FOUND")
                }
            } finally {
                if (activeGalleryRunId == galleryRunId) activeGalleryRunId = 0
            }
        }
    }

    fun resetState() {
        activeGalleryRunId = 0
        consensusJob?.cancel()
        consensusJob = null
        scanningJob?.cancel()
        scanningJob = null

        tts.stop()
        PokemonSoundPlayer.stop()
        _isSpeaking.value = false

        historyStack.clear()
        synchronized(rollingFrames) { rollingFrames.clear() }

        lockStreakCandidate = -1
        lockStreakFrames = 0
        highestStreakConfidence = 0f
        sharpestBitmap = null
        // isAnalyzing is cleared by the in-flight analysis job's finally block; forcing it here allowed two concurrent analyses.

        _scanStreak.value = 0
        _scanProgress.value = 0f
        _candidatePokemon.value = null
        _scanStatusText.value = "SEARCHING FOR POKÉMON..."
        _scannerTelemetry.value = ""
        _candidateForms.value = emptyList()
        _isCandidateShiny.value = false
        _detectedFormReason.value = null

        _uiState.value = PokedexState.Idle
        prefs.edit()
            .putString("last_active_state", "IDLE")
            .putInt("last_viewed_pokemon_id", -1)
            .apply()
        savedStateHandle?.set("last_active_state", "IDLE")
        savedStateHandle?.set("last_viewed_pokemon_id", -1)
    }

    override fun onCleared() {
        super.onCleared()
        consensusJob?.cancel()
        scanningJob?.cancel()
        tts.shutdown()
        PokemonSoundPlayer.stop()
        _isSpeaking.value = false
        classifier.release()
    }
}