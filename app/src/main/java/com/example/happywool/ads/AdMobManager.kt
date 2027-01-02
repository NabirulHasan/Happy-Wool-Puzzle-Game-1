package com.example.happywool.ads

import android.app.Activity
import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.happywool.data.RewardAdProvider
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.lang.ref.WeakReference

/**
 * Manages Google AdMob Native Advanced, Interstitial, and Rewarded Ads.
 *
 * Uses your real AdMob App ID (in AndroidManifest.xml) and real Native Advanced
 * Ad Unit ID below. Add your real Interstitial and Rewarded Ad Unit IDs once created
 * in the AdMob console to enable those formats too.
 */
class AdMobManager(private val appContext: Context) : RewardAdProvider {

    companion object {
        private const val TAG = "AdMobManager"
        const val NATIVE_AD_UNIT_ID = "ca-app-pub-9157284595257239/4125278224"
        // Leave blank until separate real Interstitial / Rewarded ad units are created in AdMob.
        const val INTERSTITIAL_AD_UNIT_ID = ""
        const val REWARDED_AD_UNIT_ID = ""

        private val _isSdkReady = MutableStateFlow(false)
        val isSdkReady: StateFlow<Boolean> = _isSdkReady.asStateFlow()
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
                    _isSdkReady.value = true
                    preloadInterstitial()
                    preloadRewarded()
                }
            }.onFailure { err ->
                Log.w(TAG, "MobileAds init skipped: ${err.message}")
            }
        }
    }

    fun preloadInterstitial() {
        if (INTERSTITIAL_AD_UNIT_ID.isBlank()) return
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
        if (REWARDED_AD_UNIT_ID.isBlank()) return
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
        if (INTERSTITIAL_AD_UNIT_ID.isBlank() || activity == null || activity.isFinishing || ad == null) {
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
        if (REWARDED_AD_UNIT_ID.isBlank() || activity == null || activity.isFinishing || ad == null) {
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
 * Displays a policy-compliant Google AdMob Native Advanced ad styled in Happy Wool's
 * cozy warm cream card theme using the real Native Advanced ad unit ID.
 * Collapses cleanly when no ad is loaded yet (new AdMob units may take up to an hour to fill).
 */
@Composable
fun AdMobNativeAdView(
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current) return
    val context = LocalContext.current
    val sdkReady by AdMobManager.isSdkReady.collectAsStateWithLifecycle()
    var loadedAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(context, sdkReady) {
        if (!sdkReady) {
            return@DisposableEffect onDispose {}
        }
        var disposed = false
        val adLoader = runCatching {
            AdLoader.Builder(context, AdMobManager.NATIVE_AD_UNIT_ID)
                .forNativeAd { nativeAd ->
                    if (disposed) {
                        nativeAd.destroy()
                        return@forNativeAd
                    }
                    loadedAd?.destroy()
                    loadedAd = nativeAd
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(
                            "AdMobManager",
                            "Native ad failed (code=${error.code}, domain=${error.domain}): ${error.message}"
                        )
                    }
                })
                .withNativeAdOptions(
                    NativeAdOptions.Builder()
                        .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                        .build()
                )
                .build()
        }.getOrNull()

        runCatching { adLoader?.loadAd(AdRequest.Builder().build()) }

        onDispose {
            disposed = true
            loadedAd?.destroy()
            loadedAd = null
        }
    }

    val currentAd = loadedAd ?: return
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CreamCard.copy(alpha = 0.96f))
            .border(1.2.dp, CreamCardBorder, shape)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("admob_native_ad")
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx -> createCozyNativeAdView(ctx) },
            update = { adView -> bindNativeAd(adView, currentAd) }
        )
    }
}

private fun dpToPx(context: Context, dp: Int): Int =
    TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp.toFloat(),
        context.resources.displayMetrics
    ).toInt()

private fun createCozyNativeAdView(context: Context): NativeAdView {
    val adView = NativeAdView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val iconView = ImageView(context).apply {
        id = View.generateViewId()
        scaleType = ImageView.ScaleType.CENTER_CROP
        val size = dpToPx(context, 42)
        layoutParams = LinearLayout.LayoutParams(size, size).apply {
            marginEnd = dpToPx(context, 8)
        }
    }

    val textCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginEnd = dpToPx(context, 8)
        }
    }

    val headlineRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val adBadge = TextView(context).apply {
        text = "Ad"
        textSize = 9.5f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(AndroidColor.parseColor("#3D2C1E"))
        background = GradientDrawable().apply {
            cornerRadius = dpToPx(context, 4).toFloat()
            setColor(AndroidColor.parseColor("#F5C443"))
        }
        setPadding(dpToPx(context, 4), dpToPx(context, 1), dpToPx(context, 4), dpToPx(context, 1))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            marginEnd = dpToPx(context, 5)
        }
    }

    val headlineView = TextView(context).apply {
        id = View.generateViewId()
        textSize = 12.5f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(AndroidColor.parseColor("#3A2E25"))
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val bodyView = TextView(context).apply {
        id = View.generateViewId()
        textSize = 10.5f
        setTextColor(AndroidColor.parseColor("#7A6756"))
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val ctaButton = Button(context).apply {
        id = View.generateViewId()
        textSize = 11f
        isAllCaps = false
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(AndroidColor.parseColor("#FFFDF7"))
        background = GradientDrawable().apply {
            cornerRadius = dpToPx(context, 10).toFloat()
            setColor(AndroidColor.parseColor("#7EA16B"))
        }
        minWidth = 0
        minimumWidth = 0
        minHeight = dpToPx(context, 34)
        minimumHeight = dpToPx(context, 34)
        setPadding(dpToPx(context, 10), dpToPx(context, 4), dpToPx(context, 10), dpToPx(context, 4))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    headlineRow.addView(adBadge)
    headlineRow.addView(headlineView)
    textCol.addView(headlineRow)
    textCol.addView(bodyView)

    row.addView(iconView)
    row.addView(textCol)
    row.addView(ctaButton)
    adView.addView(row)

    adView.iconView = iconView
    adView.headlineView = headlineView
    adView.bodyView = bodyView
    adView.callToActionView = ctaButton
    return adView
}

private fun bindNativeAd(adView: NativeAdView, nativeAd: NativeAd) {
    (adView.headlineView as? TextView)?.text = nativeAd.headline

    val bodyText = nativeAd.body ?: nativeAd.advertiser
    val bodyView = adView.bodyView as? TextView
    if (bodyText.isNullOrBlank()) {
        bodyView?.visibility = View.GONE
    } else {
        bodyView?.text = bodyText
        bodyView?.visibility = View.VISIBLE
    }

    val iconView = adView.iconView as? ImageView
    val iconDrawable = nativeAd.icon?.drawable
    if (iconDrawable == null) {
        iconView?.visibility = View.GONE
    } else {
        iconView?.setImageDrawable(iconDrawable)
        iconView?.visibility = View.VISIBLE
    }

    val ctaView = adView.callToActionView as? Button
    if (nativeAd.callToAction.isNullOrBlank()) {
        ctaView?.visibility = View.GONE
    } else {
        ctaView?.text = nativeAd.callToAction
        ctaView?.visibility = View.VISIBLE
    }

    adView.setNativeAd(nativeAd)
}
