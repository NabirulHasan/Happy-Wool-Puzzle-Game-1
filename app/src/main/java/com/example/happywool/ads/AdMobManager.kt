package com.example.happywool.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.happywool.data.RewardAdProvider
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.lang.ref.WeakReference

/**
 * Manages Google AdMob Banner, Interstitial, and Rewarded Ads using Google's official
 * public test Ad Unit IDs so ads load safely during development and testing.
 *
 * Replace the unit IDs below with your real AdMob console unit IDs before Play Store release.
 */
class AdMobManager(private val appContext: Context) : RewardAdProvider {

    companion object {
        private const val TAG = "AdMobManager"
        const val BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
        const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
        const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }

    private var activityRef: WeakReference<Activity>? = null
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isInitialized: Boolean = false

    fun attachActivity(activity: Activity) {
        activityRef = WeakReference(activity)
        if (!isInitialized) {
            isInitialized = true
            runCatching {
                MobileAds.initialize(appContext) {
                    preloadInterstitial()
                    preloadRewarded()
                }
            }.onFailure { err ->
                Log.w(TAG, "MobileAds init skipped: ${err.message}")
            }
        }
    }

    fun preloadInterstitial() {
        runCatching {
            InterstitialAd.load(
                appContext,
                INTERSTITIAL_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        Log.d(TAG, "Interstitial failed to load: ${error.message}")
                    }
                }
            )
        }
    }

    fun preloadRewarded() {
        runCatching {
            RewardedAd.load(
                appContext,
                REWARDED_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        Log.d(TAG, "Rewarded failed to load: ${error.message}")
                    }
                }
            )
        }
    }

    /**
     * Shows a preloaded Interstitial Ad when transitioning between completed levels.
     * Always invokes [onComplete] so gameplay flow is never blocked.
     */
    fun showInterstitialIfReady(onComplete: () -> Unit) {
        val activity = activityRef?.get()
        val ad = interstitialAd
        if (activity == null || activity.isFinishing || ad == null) {
            preloadInterstitial()
            onComplete()
            return
        }
        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadInterstitial()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                preloadInterstitial()
                onComplete()
            }
        }
        runCatching { ad.show(activity) }.onFailure {
            preloadInterstitial()
            onComplete()
        }
    }

    override fun showRewardAd(onReward: () -> Unit) {
        showRewardAd(onReward = onReward, onUnavailable = {})
    }

    override fun showRewardAd(onReward: () -> Unit, onUnavailable: () -> Unit) {
        val activity = activityRef?.get()
        val ad = rewardedAd
        if (activity == null || activity.isFinishing || ad == null) {
            preloadRewarded()
            onUnavailable()
            return
        }
        rewardedAd = null
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadRewarded()
                if (earned) onReward()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                preloadRewarded()
                onUnavailable()
            }
        }
        runCatching {
            ad.show(activity) {
                earned = true
            }
        }.onFailure {
            preloadRewarded()
            onUnavailable()
        }
    }
}

/**
 * Unobtrusive Google AdMob banner slot styled neatly inside the cozy craft theme.
 * Safely skipped in Compose previews.
 */
@Composable
fun AdMobBannerView(
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current) return
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val adView = remember(context) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = AdMobManager.BANNER_AD_UNIT_ID
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            runCatching { loadAd(AdRequest.Builder().build()) }
        }
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { adView.destroy() }
        }
    }

    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(CreamCard.copy(alpha = 0.85f))
            .border(1.dp, CreamCardBorder.copy(alpha = 0.6f), shape)
            .testTag("admob_banner"),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(factory = { adView })
    }
}
