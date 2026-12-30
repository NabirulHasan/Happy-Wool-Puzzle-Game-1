package com.example.happywool.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.happywool.audio.GameAudioManager
import com.example.happywool.data.DailyPuzzleProvider
import com.example.happywool.data.GamePreferences
import com.example.happywool.data.LevelRepository
import com.example.happywool.data.OfflineRewardAdProvider
import com.example.happywool.data.RewardAdProvider
import com.example.happywool.model.ActiveThreadAnimation
import com.example.happywool.model.AppScreen
import com.example.happywool.model.FailReason
import com.example.happywool.model.GamePhase
import com.example.happywool.model.GameState
import com.example.happywool.model.LevelData
import com.example.happywool.model.MatchBurstEvent
import com.example.happywool.model.SavedArtwork
import com.example.happywool.model.TutorialStep
import com.example.happywool.model.UndoSnapshot
import com.example.happywool.model.YarnItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val levelRepository: LevelRepository,
    private val preferences: GamePreferences,
    private val audioManager: GameAudioManager,
    private val rewardAdProvider: RewardAdProvider = OfflineRewardAdProvider(),
    private val onShowInterstitialAd: (onComplete: () -> Unit) -> Unit = { it() },
    private val matchEngine: MatchEngine = MatchEngine(LevelRepository.MAX_STORAGE_CAPACITY),
    private val artworkEngine: ArtworkEngine = ArtworkEngine(),
    private val rewardEngine: RewardEngine = RewardEngine()
) : ViewModel() {

    companion object {
        const val UNDO_COST = 60
        const val HINT_COST = 90
        const val SHUFFLE_COST = 80
        const val COMBO_WINDOW_MS = 6500L
        const val COMBO_BONUS_PER_MULT = 25
    }

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    val allLevels: List<LevelData> = levelRepository.getAllLevels()

    private val undoStack = ArrayDeque<UndoSnapshot>()
    private var feedbackJob: Job? = null
    private var threadJob: Job? = null
    private var timerJob: Job? = null
    private var comboJob: Job? = null
    private var comboExpiresAtMs: Long = 0L
    private var dailyCountdownJob: Job? = null
    private var eventSeq: Long = 1L
    private var lastTapTimestamp: Long = 0L
    private var isProcessingTap: Boolean = false
    @Volatile
    private var failInputGuardUntilMs: Long = 0L

    init {
        initializeApp()
    }

    private fun initializeApp() {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val saved = preferences.loadSnapshot()
            audioManager.soundEnabled = saved.settings.soundEnabled
            audioManager.spoolClickSoundEnabled = saved.settings.spoolClickSoundEnabled
            audioManager.musicEnabled = saved.settings.musicEnabled
            audioManager.hapticsEnabled = saved.settings.hapticsEnabled
            if (saved.settings.musicEnabled) {
                audioManager.startMusicLoop()
            }

            val today = DailyPuzzleProvider.currentEpochDay()
            val dailyPattern = DailyPuzzleProvider.buildDailyPuzzle(today)
            val dailyDone = (saved.lastDailyCompletedEpochDay == today)
            val initialStreak = if (saved.lastDailyCompletedEpochDay == today || saved.lastDailyCompletedEpochDay == today - 1) {
                saved.dailyStreak
            } else {
                0
            }
            val initialLevelId = saved.highestUnlockedLevel.coerceIn(1, levelRepository.totalLevels())
            _state.update {
                it.copy(
                    coins = saved.coins,
                    yarnBits = saved.yarnBits,
                    highestUnlockedLevel = saved.highestUnlockedLevel,
                    completedLevels = saved.completedLevels,
                    savedArtworks = saved.savedArtworks,
                    tutorialCompleted = saved.tutorialCompleted,
                    settings = saved.settings,
                    lastDailyCompletedEpochDay = saved.lastDailyCompletedEpochDay,
                    dailyCompletedToday = dailyDone,
                    dailyStreak = initialStreak,
                    dailyPatternName = dailyPattern.name,
                    dailyResetMillis = DailyPuzzleProvider.millisUntilNextReset(),
                    isInitialized = true
                )
            }
            startDailyCountdownLoop()
            loadLevelInternal(levelId = initialLevelId, startAsTutorialIfNeeded = true)

            val elapsed = System.currentTimeMillis() - startTime
            val remaining = (950L - elapsed).coerceAtLeast(0L)
            if (remaining > 0L) delay(remaining)

            _state.update { it.copy(screen = AppScreen.HOME) }
        }
    }

    fun openHome() {
        timerJob?.cancel()
        comboJob?.cancel()
        comboExpiresAtMs = 0L
        audioManager.playScreenTransition()
        refreshDailyStatus()
        _state.update {
            it.copy(
                screen = AppScreen.HOME,
                isDailyMode = false,
                failReason = null,
                comboStreak = 0,
                comboMultiplier = 1,
                comboRemainingFraction = 0f,
                comboBannerText = null,
                showLevelsDialog = false,
                showCollectionDialog = false,
                showSettingsDialog = false,
                showExitDialog = false
            )
        }
    }

    fun playDailyPuzzle() {
        val today = DailyPuzzleProvider.currentEpochDay()
        val dailyLevel = DailyPuzzleProvider.buildDailyPuzzle(today)
        audioManager.playButtonClick()
        refreshDailyStatus()
        loadCustomLevelInternal(dailyLevel, isDaily = true)
        _state.update { it.copy(screen = AppScreen.GAME, showLevelsDialog = false) }
    }

    private fun refreshDailyStatus() {
        val today = DailyPuzzleProvider.currentEpochDay()
        val dailyPattern = DailyPuzzleProvider.buildDailyPuzzle(today)
        _state.update { s ->
            val doneToday = (s.lastDailyCompletedEpochDay == today)
            val validStreak = if (doneToday || s.lastDailyCompletedEpochDay == today - 1) s.dailyStreak else 0
            s.copy(
                dailyPatternName = dailyPattern.name,
                dailyCompletedToday = doneToday,
                dailyStreak = validStreak,
                dailyResetMillis = DailyPuzzleProvider.millisUntilNextReset()
            )
        }
    }

    fun openGallery() {
        audioManager.playScreenTransition()
        _state.update {
            it.copy(
                screen = AppScreen.GALLERY,
                showSettingsDialog = false,
                showLevelsDialog = false,
                showCollectionDialog = false
            )
        }
    }

    fun playCurrentOrNextLevel() {
        val current = _state.value
        val targetId = current.highestUnlockedLevel.coerceIn(1, levelRepository.totalLevels())
        audioManager.playButtonClick()
        loadLevelInternal(
            levelId = targetId,
            startAsTutorialIfNeeded = (targetId == 1 && !current.tutorialCompleted)
        )
        _state.update { it.copy(screen = AppScreen.GAME, showLevelsDialog = false) }
    }

    fun selectLevel(levelId: Int) {
        val current = _state.value
        if (levelId > current.highestUnlockedLevel) {
            audioManager.playError()
            showTemporaryFeedback("Complete Lv${levelId - 1} to unlock!")
            return
        }
        audioManager.playButtonClick()
        loadLevelInternal(levelId = levelId, startAsTutorialIfNeeded = (levelId == 1 && !current.tutorialCompleted))
        _state.update { it.copy(screen = AppScreen.GAME, showLevelsDialog = false) }
    }

    fun replayCurrentLevel() {
        val s = _state.value
        val now = System.currentTimeMillis()
        // Ignore frantic taps that spill over right as the full-slot fail dialog appears
        if (s.phase == GamePhase.FAILED && now < failInputGuardUntilMs) return
        failInputGuardUntilMs = 0L
        audioManager.playRestart()
        if (s.isDailyMode) {
            val today = DailyPuzzleProvider.currentEpochDay()
            loadCustomLevelInternal(DailyPuzzleProvider.buildDailyPuzzle(today), isDaily = true)
        } else {
            val levelId = s.currentLevel?.id ?: 1
            loadLevelInternal(levelId = levelId, startAsTutorialIfNeeded = false)
        }
        _state.update { it.copy(screen = AppScreen.GAME) }
    }

    fun replayLevelById(levelId: Int) {
        audioManager.playRestart()
        _state.update { it.copy(showCollectionDialog = false, showSettingsDialog = false, showLevelsDialog = false) }
        loadLevelInternal(levelId = levelId, startAsTutorialIfNeeded = false)
        _state.update { it.copy(screen = AppScreen.GAME) }
    }

    fun nextLevel() {
        val current = _state.value
        if (current.isDailyMode) {
            openHome()
            return
        }
        val currentId = current.currentLevel?.id ?: 1
        val nextId = currentId + 1
        if (nextId > levelRepository.totalLevels()) {
            replayCurrentLevel()
            return
        }
        val cost = LevelRepository.NEXT_LEVEL_COIN_COST
        if (cost > 0 && current.coins < cost) {
            audioManager.playError()
            showTemporaryFeedback("Need $cost coins")
            return
        }
        if (cost > 0) {
            val newCoins = (current.coins - cost).coerceAtLeast(0)
            _state.update { it.copy(coins = newCoins) }
            persistProgressSnapshot()
        }
        audioManager.playButtonClick()
        val goNext = {
            loadLevelInternal(levelId = nextId, startAsTutorialIfNeeded = false)
            _state.update { it.copy(screen = AppScreen.GAME) }
        }
        // Show an AdMob interstitial gently every 3rd completed level transition
        if (current.completedLevels.isNotEmpty() && current.completedLevels.size % 3 == 0) {
            onShowInterstitialAd(goNext)
        } else {
            goNext()
        }
    }

    fun useUndo() {
        val current = _state.value
        val now = System.currentTimeMillis()
        if (current.phase == GamePhase.COMPLETED || current.phase == GamePhase.RESULT) return
        if (current.phase == GamePhase.FAILED && now < failInputGuardUntilMs) return
        if (undoStack.isEmpty()) {
            audioManager.playError()
            showTemporaryFeedback("Nothing to undo yet")
            return
        }
        if (current.coins < UNDO_COST) {
            audioManager.playError()
            showTemporaryFeedback("Need $UNDO_COST coins")
            return
        }
        threadJob?.cancel()
        feedbackJob?.cancel()
        comboJob?.cancel()
        comboExpiresAtMs = 0L
        failInputGuardUntilMs = 0L
        val snap = undoStack.removeLast()
        val newCoins = (current.coins - UNDO_COST).coerceAtLeast(0)
        audioManager.playUndo()
        _state.update {
            it.copy(
                shelfItems = snap.shelfItems,
                storageItems = snap.storageItems,
                regionStates = snap.regionStates,
                progressPercent = snap.progressPercent,
                activeSpoolColor = snap.activeSpoolColor,
                activeThread = null,
                yarnBits = snap.yarnBits,
                levelYarnBitsEarned = snap.levelYarnBitsEarned,
                coins = newCoins,
                highlightedYarnIds = emptySet(),
                feedbackBanner = null,
                canUndo = undoStack.isNotEmpty(),
                phase = GamePhase.PLAYING,
                failReason = null,
                comboStreak = 0,
                comboMultiplier = 1,
                comboRemainingFraction = 0f,
                comboBannerText = null
            )
        }
        if ((_state.value.currentLevel?.timeLimitSeconds ?: 0) > 0 && _state.value.remainingSeconds > 0) {
            startTimerLoop()
        }
        persistProgressSnapshot()
    }

    fun useHint() {
        val current = _state.value
        if (current.phase != GamePhase.PLAYING &&
            current.phase != GamePhase.TUTORIAL &&
            current.phase != GamePhase.FILLING_ARTWORK
        ) return
        if (System.currentTimeMillis() < failInputGuardUntilMs) return
        if (current.coins < HINT_COST) {
            audioManager.playError()
            showTemporaryFeedback("Need $HINT_COST coins")
            return
        }
        // Prefer completing a color already sitting in storage, otherwise highlight any available triple
        val preferredColor = current.storageItems
            .groupingBy { it.color }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .firstOrNull { entry -> current.shelfItems.any { it.color == entry.key } }
            ?.key
            ?: current.shelfItems.firstOrNull()?.color
            ?: return

        val highlightIds = current.shelfItems
            .filter { it.color == preferredColor }
            .take(3)
            .map { it.id }
            .toSet()

        if (highlightIds.isEmpty()) return
        val newCoins = (current.coins - HINT_COST).coerceAtLeast(0)
        // Reveal mystery wrapping on hinted spools
        val revealedShelf = current.shelfItems.map { item ->
            if (item.id in highlightIds && item.isMystery) item.copy(isMystery = false) else item
        }
        audioManager.playHint()
        _state.update {
            it.copy(
                shelfItems = revealedShelf,
                coins = newCoins,
                highlightedYarnIds = highlightIds
            )
        }
        showTemporaryFeedback("Try matching the glowing spools!")
        persistProgressSnapshot()
    }

    fun useShuffle() {
        val current = _state.value
        if (current.phase != GamePhase.PLAYING &&
            current.phase != GamePhase.TUTORIAL &&
            current.phase != GamePhase.FILLING_ARTWORK
        ) return
        if (System.currentTimeMillis() < failInputGuardUntilMs) return
        if (current.shelfItems.size < 2) {
            audioManager.playError()
            return
        }
        if (current.coins < SHUFFLE_COST) {
            audioManager.playError()
            showTemporaryFeedback("Need $SHUFFLE_COST coins")
            return
        }
        val shuffledColors = current.shelfItems.map { it.color }.shuffled()
        val updatedShelf = current.shelfItems.mapIndexed { idx, item ->
            item.copy(color = shuffledColors[idx])
        }
        val newCoins = (current.coins - SHUFFLE_COST).coerceAtLeast(0)
        audioManager.playShuffle()
        _state.update {
            it.copy(
                shelfItems = updatedShelf,
                coins = newCoins,
                highlightedYarnIds = emptySet()
            )
        }
        showTemporaryFeedback("Spools shuffled!")
        persistProgressSnapshot()
    }

    fun claimTripleBonus() {
        val current = _state.value
        val level = current.currentLevel ?: return
        if (current.bonusClaimedForRun) return

        rewardAdProvider.showRewardAd(
            onReward = {
                val extra = rewardEngine.extraBonusCoins(level, multiplier = 3)
                val newCoins = current.coins + extra
                val newLevelCoins = current.levelCoinsEarned + extra
                val updatedArtworks = current.savedArtworks.toMutableMap()
                updatedArtworks[level.id]?.let { existing ->
                    updatedArtworks[level.id] = existing.copy(coinsEarned = maxOf(existing.coinsEarned, newLevelCoins))
                }
                _state.update {
                    it.copy(
                        coins = newCoins,
                        levelCoinsEarned = newLevelCoins,
                        bonusClaimedForRun = true,
                        savedArtworks = updatedArtworks
                    )
                }
                audioManager.playCoinReward()
                showTemporaryFeedback("+$extra Bonus Coins!")
                persistProgressSnapshot()
            },
            onUnavailable = {
                audioManager.playError()
                showTemporaryFeedback("Ad is loading, please try again shortly!")
            }
        )
    }

    private fun loadLevelInternal(levelId: Int, startAsTutorialIfNeeded: Boolean) {
        threadJob?.cancel()
        timerJob?.cancel()
        undoStack.clear()
        val result = levelRepository.getValidatedLevel(levelId)
        val level = result.getOrElse { err ->
            _state.update {
                it.copy(
                    phase = GamePhase.PLAYING,
                    validationError = err.message ?: "Level failed validation"
                )
            }
            return
        }
        loadCustomLevelInternal(level = level, isDaily = false, startAsTutorialIfNeeded = startAsTutorialIfNeeded)
    }

    private fun loadCustomLevelInternal(
        level: LevelData,
        isDaily: Boolean,
        startAsTutorialIfNeeded: Boolean = false
    ) {
        threadJob?.cancel()
        timerJob?.cancel()
        feedbackJob?.cancel()
        comboJob?.cancel()
        comboExpiresAtMs = 0L
        failInputGuardUntilMs = 0L
        undoStack.clear()
        val initialShelf = level.yarnItems.map { YarnItem.fromData(it) }
        val initialRegions = artworkEngine.initializeRegions(level)
        val shouldShowTutorial = !isDaily && startAsTutorialIfNeeded && level.id == 1 && !_state.value.tutorialCompleted

        _state.update {
            it.copy(
                currentLevel = level,
                isDailyMode = isDaily,
                shelfItems = initialShelf,
                storageItems = emptyList(),
                regionStates = initialRegions,
                progressPercent = 0f,
                activeSpoolColor = null,
                activeThread = null,
                highlightedYarnIds = emptySet(),
                canUndo = false,
                movesUsed = 0,
                levelYarnBitsEarned = 0,
                levelCoinsEarned = 0,
                dailyBonusBitsEarned = 0,
                bonusClaimedForRun = false,
                phase = if (shouldShowTutorial) GamePhase.TUTORIAL else GamePhase.PLAYING,
                tutorialStep = if (shouldShowTutorial) TutorialStep.TARGET_COLOR else TutorialStep.DONE,
                feedbackBanner = null,
                validationError = null,
                isAllLevelsComplete = false,
                showExitDialog = false,
                remainingSeconds = level.timeLimitSeconds,
                failReason = null,
                comboStreak = 0,
                comboMultiplier = 1,
                comboRemainingFraction = 0f,
                comboBonusCoins = 0,
                comboBannerText = null
            )
        }
        if (level.timeLimitSeconds > 0) {
            startTimerLoop()
        }
    }

    fun onYarnTapped(item: YarnItem) {
        val now = System.currentTimeMillis()
        if (isProcessingTap || now - lastTapTimestamp < 90L || now < failInputGuardUntilMs) return
        val current = _state.value
        val level = current.currentLevel ?: return

        if (current.phase != GamePhase.PLAYING &&
            current.phase != GamePhase.TUTORIAL &&
            current.phase != GamePhase.FILLING_ARTWORK
        ) {
            return
        }

        lastTapTimestamp = now
        isProcessingTap = true
        try {
            when (val res = matchEngine.selectShelfItem(item.id, current.shelfItems, current.storageItems, current.maxStorageCapacity)) {
                is MatchResult.InvalidMove -> audioManager.playError()
                is MatchResult.StorageFull -> {
                    _state.update { it.copy(storageShakeToken = ++eventSeq) }
                    failLevel(FailReason.OUT_OF_SLOTS)
                }
                is MatchResult.Stored -> {
                    pushUndoSnapshot(current)
                    val nextTut = when (current.tutorialStep) {
                        TutorialStep.TARGET_COLOR,
                        TutorialStep.MATCH_YARN -> TutorialStep.STORAGE_RAIL
                        TutorialStep.STORAGE_RAIL -> TutorialStep.COMPLETE_PICTURE
                        else -> current.tutorialStep
                    }
                    val deadlocked = matchEngine.isDeadlocked(
                        shelfItems = res.updatedShelf,
                        storageItems = res.updatedStorage,
                        capacity = current.maxStorageCapacity
                    )
                    if (deadlocked) {
                        // Cancel any running thread/timer/feedback jobs immediately and open Reset dialog in one atomic update
                        threadJob?.cancel()
                        timerJob?.cancel()
                        feedbackJob?.cancel()
                        comboJob?.cancel()
                        comboExpiresAtMs = 0L
                        failInputGuardUntilMs = now + 600L
                        audioManager.playLevelFail()
                        _state.update {
                            it.copy(
                                shelfItems = res.updatedShelf,
                                storageItems = res.updatedStorage,
                                lastTappedShelfIndex = item.shelfIndex,
                                highlightedYarnIds = emptySet(),
                                activeThread = null,
                                feedbackBanner = null,
                                canUndo = undoStack.isNotEmpty(),
                                movesUsed = it.movesUsed + 1,
                                tutorialStep = TutorialStep.DONE,
                                phase = GamePhase.FAILED,
                                failReason = FailReason.OUT_OF_SLOTS,
                                storageShakeToken = ++eventSeq,
                                comboStreak = 0,
                                comboMultiplier = 1,
                                comboRemainingFraction = 0f,
                                comboBannerText = null
                            )
                        }
                    } else {
                        audioManager.playSlotFill(
                            slotIndex = res.updatedStorage.lastIndex.coerceAtLeast(0),
                            capacity = current.maxStorageCapacity
                        )
                        if (item.isMystery) {
                            audioManager.playMysteryReveal()
                        }
                        _state.update {
                            it.copy(
                                shelfItems = res.updatedShelf,
                                storageItems = res.updatedStorage,
                                lastTappedShelfIndex = item.shelfIndex,
                                highlightedYarnIds = it.highlightedYarnIds - item.id,
                                canUndo = undoStack.isNotEmpty(),
                                movesUsed = it.movesUsed + 1,
                                tutorialStep = nextTut,
                                phase = if (nextTut == TutorialStep.DONE) GamePhase.PLAYING else it.phase
                            )
                        }
                    }
                }
                is MatchResult.TripleMatched -> {
                    pushUndoSnapshot(current)
                    handleTripleMatch(level, res)
                }
            }
        } finally {
            isProcessingTap = false
        }
    }

    private fun pushUndoSnapshot(s: GameState) {
        if (undoStack.size >= 12) undoStack.removeFirst()
        undoStack.addLast(
            UndoSnapshot(
                shelfItems = s.shelfItems,
                storageItems = s.storageItems,
                regionStates = s.regionStates,
                progressPercent = s.progressPercent,
                activeSpoolColor = s.activeSpoolColor,
                yarnBits = s.yarnBits,
                levelYarnBitsEarned = s.levelYarnBitsEarned
            )
        )
    }

    private fun handleTripleMatch(level: LevelData, match: MatchResult.TripleMatched) {
        val current = _state.value
        val now = System.currentTimeMillis()
        val nextStreak = if (now <= comboExpiresAtMs && current.comboStreak > 0) current.comboStreak + 1 else 1
        val multiplier = nextStreak.coerceIn(1, 5)
        val bonusCoins = if (nextStreak >= 2) COMBO_BONUS_PER_MULT * multiplier else 0
        val comboText = when {
            nextStreak >= 5 -> "${multiplier}× Wool Fever! +$bonusCoins"
            nextStreak == 4 -> "${multiplier}× Master Weave! +$bonusCoins"
            nextStreak == 3 -> "${multiplier}× Golden Stitch! +$bonusCoins"
            nextStreak == 2 -> "${multiplier}× Cozy Streak! +$bonusCoins"
            else -> null
        }

        audioManager.playMatch(stepIndex = current.levelYarnBitsEarned + (multiplier - 1))
        audioManager.playThreadSnip()
        audioManager.playHeartPop()
        if (nextStreak >= 2) {
            audioManager.playComboBonus(multiplier)
        }

        val artOutcome = artworkEngine.applyYarnColor(match.color, current.regionStates)
        val filledDef = artOutcome.filledRegion?.let { filled ->
            level.regions.firstOrNull { it.id == filled.regionId }
        }

        val newYarnBits = current.yarnBits + 1
        val newLevelBits = current.levelYarnBitsEarned + 1
        val newCoins = current.coins + bonusCoins
        val newLevelCoins = current.levelCoinsEarned + bonusCoins
        val newComboBonusTotal = current.comboBonusCoins + bonusCoins
        val animId = ++eventSeq

        val threadAnim = filledDef?.let {
            ActiveThreadAnimation(
                id = animId,
                color = match.color,
                targetRegionId = it.id,
                targetNormalized = it.pathDefinition.targetPoint
            )
        }

        val nextTutStep = when (current.tutorialStep) {
            TutorialStep.TARGET_COLOR,
            TutorialStep.MATCH_YARN -> TutorialStep.STORAGE_RAIL
            TutorialStep.STORAGE_RAIL -> TutorialStep.COMPLETE_PICTURE
            else -> current.tutorialStep
        }

        // Unwrap one mystery spool on the shelf whenever a triple is cleared
        val mysteryToReveal = match.updatedShelf.firstOrNull { it.isMystery && !it.isRemoved }?.id
        val shelfAfterReveal = if (mysteryToReveal != null) {
            audioManager.playMysteryReveal()
            match.updatedShelf.map { item ->
                if (item.id == mysteryToReveal) item.copy(isMystery = false) else item
            }
        } else {
            match.updatedShelf
        }

        _state.update {
            it.copy(
                shelfItems = shelfAfterReveal,
                storageItems = match.updatedStorage,
                regionStates = artOutcome.updatedRegions,
                progressPercent = artOutcome.progressPercent,
                coins = newCoins,
                levelCoinsEarned = newLevelCoins,
                yarnBits = newYarnBits,
                levelYarnBitsEarned = newLevelBits,
                activeSpoolColor = match.color,
                activeSpoolSpinToken = animId,
                activeThread = threadAnim,
                lastMatchBurst = MatchBurstEvent(animId, match.color),
                highlightedYarnIds = emptySet(),
                canUndo = undoStack.isNotEmpty(),
                movesUsed = it.movesUsed + 1,
                tutorialStep = if (artOutcome.isComplete) TutorialStep.DONE else nextTutStep,
                phase = if (artOutcome.isComplete) GamePhase.COMPLETED else GamePhase.FILLING_ARTWORK,
                comboStreak = nextStreak,
                comboMultiplier = multiplier,
                comboRemainingFraction = if (artOutcome.isComplete) 0f else 1f,
                comboBonusCoins = newComboBonusTotal,
                comboBannerText = comboText,
                comboBurstToken = if (nextStreak >= 2) animId else it.comboBurstToken
            )
        }

        if (artOutcome.isComplete) {
            comboJob?.cancel()
            comboExpiresAtMs = 0L
        } else {
            startComboDecayLoop(now)
        }
        if (bonusCoins > 0) {
            persistProgressSnapshot()
        }

        threadJob?.cancel()
        threadJob = viewModelScope.launch {
            delay(170L)
            if (_state.value.phase == GamePhase.FAILED) return@launch
            audioManager.playWoolStitch()
            delay(650L)
            if (_state.value.phase == GamePhase.FAILED) return@launch
            audioManager.playFillComplete()
            _state.update { stateNow ->
                if (stateNow.activeThread?.id == animId) {
                    stateNow.copy(activeThread = null)
                } else stateNow
            }
            if (artOutcome.isComplete) {
                finalizeLevelVictory(level, newLevelBits)
            } else {
                _state.update { stateNow ->
                    if (stateNow.phase == GamePhase.FILLING_ARTWORK) {
                        val returnToTut = stateNow.tutorialStep != TutorialStep.DONE && !stateNow.tutorialCompleted
                        stateNow.copy(phase = if (returnToTut) GamePhase.TUTORIAL else GamePhase.PLAYING)
                    } else stateNow
                }
            }
        }
    }

    private fun finalizeLevelVictory(level: LevelData, bitsEarned: Int) {
        timerJob?.cancel()
        comboJob?.cancel()
        comboExpiresAtMs = 0L
        val current = _state.value

        if (current.isDailyMode) {
            val today = DailyPuzzleProvider.currentEpochDay()
            val alreadyClaimedToday = (current.lastDailyCompletedEpochDay == today)
            val bonusBits = if (alreadyClaimedToday) 0 else DailyPuzzleProvider.DAILY_BONUS_YARN_BITS
            val coinReward = if (alreadyClaimedToday) 0 else DailyPuzzleProvider.DAILY_COIN_REWARD
            val newCoins = current.coins + coinReward
            val totalRunCoins = coinReward + current.comboBonusCoins
            val newBits = current.yarnBits + bonusBits
            val newStreak = when {
                alreadyClaimedToday -> current.dailyStreak
                current.lastDailyCompletedEpochDay == today - 1 -> current.dailyStreak + 1
                else -> 1
            }

            audioManager.playVictory()
            if (bonusBits > 0 || coinReward > 0) {
                audioManager.playCoinReward()
            }
            _state.update {
                it.copy(
                    coins = newCoins,
                    yarnBits = newBits,
                    levelCoinsEarned = totalRunCoins,
                    levelYarnBitsEarned = bitsEarned + bonusBits,
                    dailyBonusBitsEarned = bonusBits,
                    dailyCompletedToday = true,
                    dailyStreak = newStreak,
                    lastDailyCompletedEpochDay = today,
                    dailyResetMillis = DailyPuzzleProvider.millisUntilNextReset(),
                    phase = GamePhase.RESULT,
                    isAllLevelsComplete = false,
                    comboRemainingFraction = 0f,
                    comboBannerText = null
                )
            }
            viewModelScope.launch {
                preferences.saveDailyCompletion(
                    coins = newCoins,
                    yarnBits = newBits,
                    completedEpochDay = today,
                    streak = newStreak
                )
            }
            return
        }

        val coinReward = rewardEngine.baseCoinReward(level)
        val totalRunCoins = coinReward + current.comboBonusCoins
        val newCoins = current.coins + coinReward
        val newCompleted = current.completedLevels + level.id
        val newHighest = maxOf(
            current.highestUnlockedLevel,
            (level.id + 1).coerceAtMost(levelRepository.totalLevels())
        )
        val regionColorMap = current.regionStates
            .mapNotNull { rs -> rs.assignedColor?.let { rs.regionId to it } }
            .toMap()

        val savedArtwork = SavedArtwork(
            levelId = level.id,
            regionColors = regionColorMap,
            completionTime = System.currentTimeMillis(),
            yarnBitsEarned = bitsEarned,
            coinsEarned = totalRunCoins
        )
        val updatedArtworks = current.savedArtworks + (level.id to savedArtwork)
        val markTutorialDone = current.tutorialCompleted || level.id == 1

        audioManager.playVictory()
        _state.update {
            it.copy(
                coins = newCoins,
                levelCoinsEarned = totalRunCoins,
                completedLevels = newCompleted,
                highestUnlockedLevel = newHighest,
                savedArtworks = updatedArtworks,
                tutorialCompleted = markTutorialDone,
                tutorialStep = TutorialStep.DONE,
                phase = GamePhase.RESULT,
                isAllLevelsComplete = (level.id == levelRepository.totalLevels()),
                comboRemainingFraction = 0f,
                comboBannerText = null
            )
        }

        viewModelScope.launch {
            preferences.saveGameProgress(
                coins = newCoins,
                yarnBits = _state.value.yarnBits,
                highestUnlockedLevel = newHighest,
                completedLevels = newCompleted,
                savedArtworks = updatedArtworks
            )
            if (markTutorialDone) {
                preferences.setTutorialCompleted(true)
            }
        }
    }

    fun advanceTutorialStep() {
        val current = _state.value
        val next = when (current.tutorialStep) {
            TutorialStep.TARGET_COLOR -> TutorialStep.MATCH_YARN
            TutorialStep.MATCH_YARN -> TutorialStep.STORAGE_RAIL
            TutorialStep.STORAGE_RAIL -> TutorialStep.COMPLETE_PICTURE
            TutorialStep.COMPLETE_PICTURE -> TutorialStep.DONE
            TutorialStep.DONE -> TutorialStep.DONE
        }
        audioManager.playTap()
        _state.update {
            it.copy(
                tutorialStep = next,
                phase = if (next == TutorialStep.DONE) GamePhase.PLAYING else GamePhase.TUTORIAL
            )
        }
    }

    fun skipTutorial() {
        audioManager.playTap()
        _state.update {
            it.copy(
                tutorialStep = TutorialStep.DONE,
                tutorialCompleted = true,
                phase = GamePhase.PLAYING
            )
        }
        viewModelScope.launch {
            preferences.setTutorialCompleted(true)
        }
    }

    fun replayTutorial() {
        audioManager.playRestart()
        _state.update {
            it.copy(
                showSettingsDialog = false,
                tutorialCompleted = false
            )
        }
        loadLevelInternal(levelId = 1, startAsTutorialIfNeeded = true)
        _state.update { it.copy(screen = AppScreen.GAME) }
    }

    fun toggleSound(enabled: Boolean) {
        audioManager.soundEnabled = enabled
        val next = _state.value.settings.copy(soundEnabled = enabled)
        _state.update { it.copy(settings = next) }
        audioManager.playToggle(enabled)
        viewModelScope.launch { preferences.saveSettings(next) }
    }

    fun toggleSpoolClickSound(enabled: Boolean) {
        audioManager.spoolClickSoundEnabled = enabled
        val next = _state.value.settings.copy(spoolClickSoundEnabled = enabled)
        _state.update { it.copy(settings = next) }
        if (enabled) audioManager.playSpoolPreviewClack() else audioManager.playToggle(false)
        viewModelScope.launch { preferences.saveSettings(next) }
    }

    fun toggleMusic(enabled: Boolean) {
        audioManager.musicEnabled = enabled
        if (enabled) {
            audioManager.startMusicLoop()
        } else {
            audioManager.stopMusic()
        }
        val next = _state.value.settings.copy(musicEnabled = enabled)
        _state.update { it.copy(settings = next) }
        audioManager.playToggle(enabled)
        viewModelScope.launch { preferences.saveSettings(next) }
    }

    fun toggleHaptics(enabled: Boolean) {
        audioManager.hapticsEnabled = enabled
        val next = _state.value.settings.copy(hapticsEnabled = enabled)
        _state.update { it.copy(settings = next) }
        audioManager.playToggle(enabled)
        viewModelScope.launch { preferences.saveSettings(next) }
    }

    fun setSettingsDialogVisible(visible: Boolean) {
        audioManager.playTap()
        _state.update { it.copy(showSettingsDialog = visible) }
    }

    fun setLevelsDialogVisible(visible: Boolean) {
        audioManager.playTap()
        _state.update { it.copy(showLevelsDialog = visible) }
    }

    fun setCollectionDialogVisible(visible: Boolean) {
        audioManager.playTap()
        _state.update { it.copy(showCollectionDialog = visible) }
    }

    fun setExitDialogVisible(visible: Boolean) {
        _state.update { it.copy(showExitDialog = visible) }
    }

    fun handleBackPress(): Boolean {
        val current = _state.value
        return when {
            current.showSettingsDialog -> {
                _state.update { it.copy(showSettingsDialog = false) }
                true
            }
            current.showLevelsDialog -> {
                _state.update { it.copy(showLevelsDialog = false) }
                true
            }
            current.showCollectionDialog -> {
                _state.update { it.copy(showCollectionDialog = false) }
                true
            }
            current.showExitDialog -> {
                _state.update { it.copy(showExitDialog = false) }
                true
            }
            current.screen == AppScreen.GALLERY -> {
                openHome()
                true
            }
            current.phase == GamePhase.TUTORIAL -> {
                skipTutorial()
                true
            }
            current.phase == GamePhase.RESULT -> {
                openHome()
                true
            }
            current.screen == AppScreen.GAME -> {
                openHome()
                true
            }
            else -> false
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _state.value
                val shouldTick = s.screen == AppScreen.GAME &&
                    (s.phase == GamePhase.PLAYING || s.phase == GamePhase.FILLING_ARTWORK) &&
                    !s.showSettingsDialog &&
                    !s.showLevelsDialog &&
                    !s.showCollectionDialog &&
                    !s.showExitDialog &&
                    (s.currentLevel?.timeLimitSeconds ?: 0) > 0
                if (!shouldTick) continue
                val nextSec = (s.remainingSeconds - 1).coerceAtLeast(0)
                _state.update { it.copy(remainingSeconds = nextSec) }
                if (nextSec in 1..10) {
                    audioManager.playTimerTick()
                }
                if (nextSec == 0) {
                    failLevel(FailReason.TIME_UP)
                    break
                }
            }
        }
    }

    private fun startComboDecayLoop(startMs: Long) {
        comboJob?.cancel()
        comboExpiresAtMs = startMs + COMBO_WINDOW_MS
        comboJob = viewModelScope.launch {
            val tickMs = 80L
            while (true) {
                delay(tickMs)
                val s = _state.value
                val isActiveScreen = s.screen == AppScreen.GAME &&
                    (s.phase == GamePhase.PLAYING || s.phase == GamePhase.TUTORIAL || s.phase == GamePhase.FILLING_ARTWORK) &&
                    !s.showSettingsDialog &&
                    !s.showLevelsDialog &&
                    !s.showCollectionDialog &&
                    !s.showExitDialog
                if (!isActiveScreen) {
                    comboExpiresAtMs += tickMs
                    continue
                }
                val remaining = (comboExpiresAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
                if (remaining == 0L) {
                    _state.update {
                        it.copy(
                            comboStreak = 0,
                            comboMultiplier = 1,
                            comboRemainingFraction = 0f,
                            comboBannerText = null
                        )
                    }
                    break
                } else {
                    val frac = (remaining.toFloat() / COMBO_WINDOW_MS.toFloat()).coerceIn(0f, 1f)
                    _state.update { it.copy(comboRemainingFraction = frac) }
                }
            }
        }
    }

    private fun failLevel(reason: FailReason) {
        threadJob?.cancel()
        timerJob?.cancel()
        feedbackJob?.cancel()
        comboJob?.cancel()
        comboExpiresAtMs = 0L
        failInputGuardUntilMs = System.currentTimeMillis() + 600L
        audioManager.playLevelFail()
        _state.update {
            it.copy(
                phase = GamePhase.FAILED,
                failReason = reason,
                activeThread = null,
                highlightedYarnIds = emptySet(),
                feedbackBanner = null,
                comboStreak = 0,
                comboMultiplier = 1,
                comboRemainingFraction = 0f,
                comboBannerText = null
            )
        }
    }

    private fun startDailyCountdownLoop() {
        dailyCountdownJob?.cancel()
        dailyCountdownJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val today = DailyPuzzleProvider.currentEpochDay()
                val s = _state.value
                val resetMs = DailyPuzzleProvider.millisUntilNextReset()
                val doneToday = (s.lastDailyCompletedEpochDay == today)
                val patternName = if (doneToday != s.dailyCompletedToday || s.dailyPatternName.isEmpty()) {
                    DailyPuzzleProvider.buildDailyPuzzle(today).name
                } else {
                    s.dailyPatternName
                }
                _state.update {
                    it.copy(
                        dailyResetMillis = resetMs,
                        dailyCompletedToday = doneToday,
                        dailyPatternName = patternName
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        comboJob?.cancel()
        dailyCountdownJob?.cancel()
        audioManager.stopMusic()
    }

    private fun showTemporaryFeedback(message: String) {
        feedbackJob?.cancel()
        _state.update { it.copy(feedbackBanner = message) }
        feedbackJob = viewModelScope.launch {
            delay(1800L)
            _state.update { if (it.feedbackBanner == message) it.copy(feedbackBanner = null) else it }
        }
    }

    private fun persistProgressSnapshot() {
        val s = _state.value
        viewModelScope.launch {
            preferences.saveGameProgress(
                coins = s.coins,
                yarnBits = s.yarnBits,
                highestUnlockedLevel = s.highestUnlockedLevel,
                completedLevels = s.completedLevels,
                savedArtworks = s.savedArtworks
            )
        }
    }

    class Factory(
        private val levelRepository: LevelRepository,
        private val preferences: GamePreferences,
        private val audioManager: GameAudioManager,
        private val rewardAdProvider: RewardAdProvider = OfflineRewardAdProvider(),
        private val onShowInterstitialAd: (onComplete: () -> Unit) -> Unit = { it() }
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(
                levelRepository = levelRepository,
                preferences = preferences,
                audioManager = audioManager,
                rewardAdProvider = rewardAdProvider,
                onShowInterstitialAd = onShowInterstitialAd
            ) as T
        }
    }
}
