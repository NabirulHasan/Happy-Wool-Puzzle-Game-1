package com.example.happywool.game

import com.example.happywool.model.ArtworkRegionState
import com.example.happywool.model.LevelData
import com.example.happywool.model.YarnColor

data class ArtworkApplyOutcome(
    val updatedRegions: List<ArtworkRegionState>,
    val filledRegion: ArtworkRegionState?,
    val progressPercent: Float,
    val isComplete: Boolean
)

class ArtworkEngine {

    fun initializeRegions(level: LevelData): List<ArtworkRegionState> {
        return level.regions.map { region ->
            ArtworkRegionState(
                regionId = region.id,
                name = region.name,
                progressWeight = region.progressWeight,
                assignedColor = null,
                animationProgress = 0f,
                completed = false,
                isBackground = region.isBackground
            )
        }
    }

    fun calculateProgress(regions: List<ArtworkRegionState>): Float {
        return regions
            .filter { it.completed }
            .sumOf { it.progressWeight.toDouble() }
            .toFloat()
            .coerceIn(0f, 100f)
    }

    fun applyYarnColor(
        color: YarnColor,
        currentRegions: List<ArtworkRegionState>
    ): ArtworkApplyOutcome {
        val targetIndex = currentRegions.indexOfFirst { !it.completed }
        if (targetIndex == -1) {
            val progress = calculateProgress(currentRegions)
            return ArtworkApplyOutcome(
                updatedRegions = currentRegions,
                filledRegion = null,
                progressPercent = progress,
                isComplete = progress >= 99.99f
            )
        }

        val updatedRegion = currentRegions[targetIndex].copy(
            assignedColor = color,
            completed = true,
            animationProgress = 1f
        )
        val updatedList = currentRegions.toMutableList().apply {
            this[targetIndex] = updatedRegion
        }
        val progress = calculateProgress(updatedList)
        val allComplete = updatedList.all { it.completed } && progress >= 99.99f
        return ArtworkApplyOutcome(
            updatedRegions = updatedList,
            filledRegion = updatedRegion,
            progressPercent = if (allComplete) 100f else progress,
            isComplete = allComplete
        )
    }
}
