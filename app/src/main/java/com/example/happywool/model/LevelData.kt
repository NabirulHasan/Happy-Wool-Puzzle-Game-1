package com.example.happywool.model

import androidx.compose.runtime.Immutable

@Immutable
data class LevelData(
    val id: Int,
    val name: String,
    val difficultyLabel: String,
    val regions: List<ArtworkRegion>,
    val yarnItems: List<YarnItemData>,
    val recommendedSequence: List<YarnColor>,
    val coinReward: Int,
    val storageCapacity: Int = 5,
    val timeLimitSeconds: Int = 0
)

@Immutable
data class SavedArtwork(
    val levelId: Int,
    val regionColors: Map<Int, YarnColor>,
    val completionTime: Long,
    val yarnBitsEarned: Int,
    val coinsEarned: Int
)
