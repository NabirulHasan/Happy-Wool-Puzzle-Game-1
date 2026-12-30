package com.example.happywool.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.happywool.game.GameViewModel
import com.example.happywool.model.AppScreen

@Composable
fun HappyWoolApp(
    viewModel: GameViewModel,
    onExitApp: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BackHandler(enabled = state.screen != AppScreen.HOME && state.screen != AppScreen.SPLASH) {
        viewModel.handleBackPress()
    }

    Crossfade(
        targetState = state.screen,
        animationSpec = tween(durationMillis = 320),
        label = "screen_transition"
    ) { currentScreen ->
        when (currentScreen) {
            AppScreen.SPLASH -> SplashScreen()
            AppScreen.HOME -> {
                HomeScreen(
                    state = state,
                    totalLevels = viewModel.allLevels.size,
                    onPlayClick = viewModel::playCurrentOrNextLevel,
                    onPlayDaily = viewModel::playDailyPuzzle,
                    onOpenLevels = { viewModel.setLevelsDialogVisible(true) },
                    onOpenGallery = viewModel::openGallery,
                    onToggleSound = { viewModel.toggleSound(!state.settings.soundEnabled) },
                    onOpenSettings = { viewModel.setSettingsDialogVisible(true) }
                )
                if (state.showSettingsDialog) {
                    SettingsDialog(
                        settings = state.settings,
                        onToggleSound = viewModel::toggleSound,
                        onToggleSpoolSound = viewModel::toggleSpoolClickSound,
                        onToggleMusic = viewModel::toggleMusic,
                        onToggleHaptics = viewModel::toggleHaptics,
                        onReplayTutorial = viewModel::replayTutorial,
                        onOpenGallery = viewModel::openGallery,
                        onDismiss = { viewModel.setSettingsDialogVisible(false) }
                    )
                }
                if (state.showLevelsDialog) {
                    LevelsDialog(
                        levels = viewModel.allLevels,
                        highestUnlockedLevel = state.highestUnlockedLevel,
                        completedLevels = state.completedLevels,
                        onSelectLevel = viewModel::selectLevel,
                        onDismiss = { viewModel.setLevelsDialogVisible(false) }
                    )
                }
            }
            AppScreen.GALLERY -> GalleryScreen(
                levels = viewModel.allLevels,
                savedArtworks = state.savedArtworks,
                highestUnlockedLevel = state.highestUnlockedLevel,
                onBackHome = viewModel::openHome,
                onSelectLevel = viewModel::selectLevel
            )
            AppScreen.GAME -> GameScreen(
                state = state,
                levels = viewModel.allLevels,
                onYarnClick = viewModel::onYarnTapped,
                onBackHome = viewModel::openHome,
                onSelectLevel = viewModel::selectLevel,
                onNextLevel = viewModel::nextLevel,
                onReplayLevel = viewModel::replayCurrentLevel,
                onReplayLevelById = viewModel::replayLevelById,
                onClaimTripleBonus = viewModel::claimTripleBonus,
                onUseUndo = viewModel::useUndo,
                onUseHint = viewModel::useHint,
                onUseShuffle = viewModel::useShuffle,
                onAdvanceTutorial = viewModel::advanceTutorialStep,
                onSkipTutorial = viewModel::skipTutorial,
                onReplayTutorial = viewModel::replayTutorial,
                onOpenSettings = { viewModel.setSettingsDialogVisible(true) },
                onCloseSettings = { viewModel.setSettingsDialogVisible(false) },
                onOpenGallery = viewModel::openGallery,
                onCloseGallery = { viewModel.setCollectionDialogVisible(false) },
                onToggleSound = viewModel::toggleSound,
                onToggleSpoolSound = viewModel::toggleSpoolClickSound,
                onToggleMusic = viewModel::toggleMusic,
                onToggleHaptics = viewModel::toggleHaptics,
                onStayInLevel = { viewModel.setExitDialogVisible(false) },
                onConfirmExit = {
                    viewModel.setExitDialogVisible(false)
                    onExitApp()
                }
            )
        }
    }
}
