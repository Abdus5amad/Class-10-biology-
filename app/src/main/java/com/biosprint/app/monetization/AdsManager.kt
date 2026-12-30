package com.biosprint.app.monetization

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Centralized Google Mobile Ads manager.
 *
 * - Uses official Google AdMob TEST ad unit IDs during development.
 * - Strictly checks [ProEntitlementState.isPro] AND [ConsentManager.canRequestAds] before
 *   initializing, loading, or showing any advertisement.
 * - Prevents tight retry loops using a cooldown timer.
 * - Prevents duplicate rewarded-ad grants via [RewardedAdGate].
 * - Zero interaction with the 100% Offline Science Tutor.
 */
object AdsManager {

    private const val TAG = "SciSprintAds"
    private const val LOAD_COOLDOWN_MS = 30_000L

    @Volatile
    private var initialized = false

    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded = false
    private var lastRewardedFailureMs = 0L
    private val rewardGate = RewardedAdGate()

    private val _rewardedReady = MutableStateFlow(false)
    val rewardedReady: StateFlow<Boolean> = _rewardedReady.asStateFlow()

    fun initializeIfAllowed(
        context: Context,
        entitlement: ProEntitlementState,
        canRequestAds: Boolean
    ) {
        if (!entitlement.shouldShowAds(canRequestAds)) {
            clearCachedAds()
            return
        }
        if (initialized) return
        initialized = true
        runCatching {
            MobileAds.initialize(context.applicationContext) {
                Log.d(TAG, "AdMob initialized (TEST mode)")
            }
        }.onFailure { err ->
            initialized = false
            Log.w(TAG, "AdMob init failed: ${err.javaClass.simpleName}")
        }
    }

    fun preloadRewardedIfAllowed(
        context: Context,
        entitlement: ProEntitlementState,
        canRequestAds: Boolean
    ) {
        if (!entitlement.shouldShowAds(canRequestAds)) {
            clearCachedAds()
            return
        }
        if (rewardedAd != null || isLoadingRewarded) return
        val now = System.currentTimeMillis()
        if (now - lastRewardedFailureMs < LOAD_COOLDOWN_MS) return

        initializeIfAllowed(context, entitlement, canRequestAds)
        isLoadingRewarded = true
        val request = AdRequest.Builder().build()
        RewardedAd.load(
            context.applicationContext,
            SciSprintBillingConfig.TEST_REWARDED_AD_UNIT_ID,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoadingRewarded = false
                    rewardedAd = ad
                    _rewardedReady.value = true
                    Log.d(TAG, "Test rewarded ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingRewarded = false
                    rewardedAd = null
                    _rewardedReady.value = false
                    lastRewardedFailureMs = System.currentTimeMillis()
                    Log.w(TAG, "Rewarded ad failed: code=${error.code}")
                }
            }
        )
    }

    /**
     * Shows an optional rewarded ad ONLY for Free users.
     * Reward is granted strictly inside the SDK's verified callback and never duplicated.
     */
    fun showRewardedAd(
        activity: Activity,
        entitlement: ProEntitlementState,
        canRequestAds: Boolean,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        if (entitlement.isPro) {
            onUnavailable("Pro users never need to watch ads.")
            return
        }
        if (!canRequestAds) {
            onUnavailable("Ad consent is required before showing rewarded ads.")
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            preloadRewardedIfAllowed(activity, entitlement, canRequestAds)
            onUnavailable("Ad is not ready yet. Please try again in a moment.")
            return
        }
        val sessionId = UUID.randomUUID().toString()
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _rewardedReady.value = false
                preloadRewardedIfAllowed(activity, entitlement, canRequestAds)
            }

            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                rewardedAd = null
                _rewardedReady.value = false
                onUnavailable("Ad failed to display (${error.code}).")
            }
        }
        ad.show(activity) {
            // Verified SDK reward callback — grant at most once per session
            rewardGate.grantOnce(sessionId, callbackConfirmed = true, onGrant = onRewardEarned)
        }
    }

    fun clearCachedAds() {
        rewardedAd = null
        isLoadingRewarded = false
        _rewardedReady.value = false
    }
}

/**
 * Non-intrusive anchored banner slot.
 * Renders NOTHING (0dp, zero ad requests) whenever the user is Pro or consent isn't ready.
 * Never place on Notes Reader, active Mock Tests, active OMR Exams, or Offline Science Tutor.
 */
@Composable
fun AdMobBannerSlot(
    entitlement: ProEntitlementState,
    canRequestAds: Boolean,
    modifier: Modifier = Modifier
) {
    if (!entitlement.shouldShowAds(canRequestAds)) return

    val context = LocalContext.current
    val adView = remember(context) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = SciSprintBillingConfig.TEST_BANNER_AD_UNIT_ID
            adListener = object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w("SciSprintAds", "Banner failed: code=${error.code}")
                }
            }
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(factory = { adView })
    }
}
