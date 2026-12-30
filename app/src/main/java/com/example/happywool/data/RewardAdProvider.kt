package com.example.happywool.data

interface RewardAdProvider {
    fun showRewardAd(onReward: () -> Unit)
    fun showRewardAd(onReward: () -> Unit, onUnavailable: () -> Unit) = showRewardAd(onReward)
}

class OfflineRewardAdProvider : RewardAdProvider {
    override fun showRewardAd(onReward: () -> Unit) {
        onReward()
    }
}
