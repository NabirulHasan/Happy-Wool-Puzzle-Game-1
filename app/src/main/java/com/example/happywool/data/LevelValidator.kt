package com.example.happywool.data

import com.example.happywool.model.LevelData
import com.example.happywool.model.PathCommand
import com.example.happywool.model.RegionPathDefinition
import kotlin.math.abs

sealed class LevelValidationResult {
    data object Valid : LevelValidationResult()
    data class Invalid(val reason: String) : LevelValidationResult()
}

object LevelValidator {

    fun validate(level: LevelData): LevelValidationResult {
        if (level.id <= 0) return LevelValidationResult.Invalid("Invalid level id: ${level.id}")
        if (level.regions.isEmpty()) return LevelValidationResult.Invalid("Level ${level.id} has no regions")
        if (level.yarnItems.isEmpty()) return LevelValidationResult.Invalid("Level ${level.id} has no yarn items")

        val regionIds = level.regions.map { it.id }
        if (regionIds.size != regionIds.distinct().size) {
            return LevelValidationResult.Invalid("Duplicate region IDs in level ${level.id}")
        }

        val yarnIds = level.yarnItems.map { it.id }
        if (yarnIds.size != yarnIds.distinct().size) {
            return LevelValidationResult.Invalid("Duplicate yarn IDs in level ${level.id}")
        }

        val totalWeight = level.regions.sumOf { it.progressWeight.toDouble() }.toFloat()
        if (abs(totalWeight - 100f) >= 0.01f) {
            return LevelValidationResult.Invalid("Region weights sum to $totalWeight, expected 100")
        }

        if (level.yarnItems.size % 3 != 0) {
            return LevelValidationResult.Invalid("Yarn count ${level.yarnItems.size} not divisible by 3")
        }

        val countsByColor = level.yarnItems.groupingBy { it.color }.eachCount()
        countsByColor.forEach { (color, count) ->
            if (count % 3 != 0) {
                return LevelValidationResult.Invalid("Color $color has count $count, not a multiple of 3")
            }
        }

        val totalTriples = level.yarnItems.size / 3
        if (totalTriples != level.regions.size) {
            return LevelValidationResult.Invalid("Triple count ($totalTriples) must equal region count (${level.regions.size})")
        }

        val badShelf = level.yarnItems.firstOrNull { it.shelfIndex !in 0..3 || it.slotIndex < 0 }
        if (badShelf != null) {
            return LevelValidationResult.Invalid("Invalid shelf position for yarn ${badShelf.id}")
        }

        val availableColors = countsByColor.keys
        if (level.recommendedSequence.any { it !in availableColors }) {
            return LevelValidationResult.Invalid("Recommended sequence contains unavailable color")
        }

        level.regions.forEach { region ->
            if (!isPathValid(region.pathDefinition)) {
                return LevelValidationResult.Invalid("Invalid path definition for region ${region.name}")
            }
        }

        return LevelValidationResult.Valid
    }

    private fun isPathValid(def: RegionPathDefinition): Boolean = when (def) {
        is RegionPathDefinition.Circle -> def.radius > 0f
        is RegionPathDefinition.Oval -> def.right > def.left && def.bottom > def.top
        is RegionPathDefinition.Polygon -> def.points.size >= 3
        is RegionPathDefinition.CustomPath -> def.commands.any { it is PathCommand.MoveTo } && def.commands.size >= 3
        is RegionPathDefinition.MultiShape -> def.shapes.isNotEmpty() && def.shapes.all(::isPathValid)
    }
}
