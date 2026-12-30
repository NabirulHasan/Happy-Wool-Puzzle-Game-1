package com.example.happywool.model

import androidx.compose.runtime.Immutable

enum class AppScreen {
    SPLASH,
    HOME,
    GAME,
    GALLERY
}

enum class GamePhase {
    LOADING,
    TUTORIAL,
    PLAYING,
    MATCHING,
    FILLING_ARTWORK,
    COMPLETED,
    RESULT,
    FAILED
}

enum class FailReason {
    OUT_OF_SLOTS,
    TIME_UP
}

enum class TutorialStep {
    TARGET_COLOR,
    MATCH_YARN,
    STORAGE_RAIL,
    COMPLETE_PICTURE,
    DONE
}

@Immutable
data class UserSettings(
    val soundEnabled: Boolean = true,
    val spoolClickSoundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

@Immutable
data class ActiveThreadAnimation(
    val id: Long,
    val color: YarnColor,
    val targetRegionId: Int,
    val targetNormalized: NormalizedPoint
)

@Immutable
data class MatchBurstEvent(
    val id: Long,
    val color: YarnColor
)

@Immutable
data class UndoSnapshot(
    val shelfItems: List<YarnItem>,
    val storageItems: List<YarnItem>,
    val regionStates: List<ArtworkRegionState>,
    val progressPercent: Float,
    val activeSpoolColor: YarnColor?,
    val yarnBits: Int,
    val levelYarnBitsEarned: Int
)

@Immutable
data class GameState(
    val screen: AppScreen = AppScreen.SPLASH,
    val phase: GamePhase = GamePhase.LOADING,
    val currentLevel: LevelData? = null,
    val shelfItems: List<YarnItem> = emptyList(),
    val storageItems: List<YarnItem> = emptyList(),
    val regionStates: List<ArtworkRegionState> = emptyList(),
    val progressPercent: Float = 0f,
    val activeSpoolColor: YarnColor? = null,
    val activeSpoolSpinToken: Long = 0L,
    val activeThread: ActiveThreadAnimation? = null,
    val lastMatchBurst: MatchBurstEvent? = null,
    val highlightedYarnIds: Set<Int> = emptySet(),
    val canUndo: Boolean = false,
    val movesUsed: Int = 0,
    val coins: Int = 0,
    val yarnBits: Int = 0,
    val levelYarnBitsEarned: Int = 0,
    val levelCoinsEarned: Int = 0,
    val bonusClaimedForRun: Boolean = false,
    val highestUnlockedLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val savedArtworks: Map<Int, SavedArtwork> = emptyMap(),
    val tutorialCompleted: Boolean = false,
    val tutorialStep: TutorialStep = TutorialStep.DONE,
    val settings: UserSettings = UserSettings(),
    val storageShakeToken: Long = 0L,
    val feedbackBanner: String? = null,
    val showSettingsDialog: Boolean = false,
    val showLevelsDialog: Boolean = false,
    val showCollectionDialog: Boolean = false,
    val showExitDialog: Boolean = false,
    val isInitialized: Boolean = false,
    val validationError: String? = null,
    val isAllLevelsComplete: Boolean = false,
    val lastTappedShelfIndex: Int? = null,
    val remainingSeconds: Int = 0,
    val failReason: FailReason? = null,
    val isDailyMode: Boolean = false,
    val dailyPatternName: String = "",
    val dailyCompletedToday: Boolean = false,
    val dailyStreak: Int = 0,
    val dailyBonusBitsEarned: Int = 0,
    val dailyResetMillis: Long = 0L,
    val lastDailyCompletedEpochDay: Long = -1L,
    val comboStreak: Int = 0,
    val comboMultiplier: Int = 1,
    val comboRemainingFraction: Float = 0f,
    val comboBonusCoins: Int = 0,
    val comboBannerText: String? = null,
    val comboBurstToken: Long = 0L
) {
    val maxStorageCapacity: Int get() = currentLevel?.storageCapacity ?: 5
    val nextIncompleteRegion: ArtworkRegionState?
        get() = regionStates.firstOrNull { !it.completed }
    val remainingSpools: Int get() = shelfItems.count { !it.isRemoved } + storageItems.count { !it.isRemoved }
}
