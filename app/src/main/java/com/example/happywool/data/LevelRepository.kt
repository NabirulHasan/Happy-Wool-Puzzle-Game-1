package com.example.happywool.data

import com.example.happywool.model.LevelData

class LevelRepository {

    companion object {
        // Configurable next-level coin fee (0 = free to advance for offline MVP)
        const val NEXT_LEVEL_COIN_COST = 0
        const val MAX_STORAGE_CAPACITY = 6
    }

    private val levels: List<LevelData> = LevelDefinitions.allLevels

    fun getAllLevels(): List<LevelData> = levels

    fun getLevel(id: Int): LevelData? = levels.firstOrNull { it.id == id }

    fun getValidatedLevel(id: Int): Result<LevelData> {
        val level = getLevel(id)
            ?: return Result.failure(IllegalArgumentException("Level $id not found"))
        return when (val check = LevelValidator.validate(level)) {
            is LevelValidationResult.Valid -> Result.success(level)
            is LevelValidationResult.Invalid -> Result.failure(IllegalStateException(check.reason))
        }
    }

    fun totalLevels(): Int = levels.size
}
