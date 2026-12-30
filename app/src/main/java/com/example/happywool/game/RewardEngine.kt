package com.example.happywool.game

import com.example.happywool.model.LevelData

class RewardEngine {
    fun baseCoinReward(level: LevelData): Int = level.coinReward

    fun extraBonusCoins(level: LevelData, multiplier: Int = 3): Int {
        // Player already receives 1x on victory; claiming x3 adds the remaining (multiplier - 1)x
        return level.coinReward * (multiplier - 1).coerceAtLeast(0)
    }
}
