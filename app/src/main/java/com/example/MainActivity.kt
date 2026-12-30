package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.happywool.ads.AdMobManager
import com.example.happywool.audio.GameAudioManager
import com.example.happywool.data.GamePreferences
import com.example.happywool.data.LevelRepository
import com.example.happywool.game.GameViewModel
import com.example.happywool.ui.HappyWoolApp
import com.example.ui.theme.HappyWoolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val levelRepository = LevelRepository()
        val preferences = GamePreferences(applicationContext)
        val audioManager = GameAudioManager(applicationContext)
        val adMobManager = AdMobManager(applicationContext).also {
            it.attachActivity(this)
        }

        setContent {
            HappyWoolTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.Factory(
                        levelRepository = levelRepository,
                        preferences = preferences,
                        audioManager = audioManager,
                        rewardAdProvider = adMobManager,
                        onShowInterstitialAd = { onComplete ->
                            adMobManager.showInterstitialIfReady(onComplete)
                        }
                    )
                )
                HappyWoolApp(
                    viewModel = gameViewModel,
                    onExitApp = { finish() }
                )
            }
        }
    }
}
