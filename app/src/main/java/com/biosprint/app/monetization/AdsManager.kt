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
import com.google.android.gms.ads.AdError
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
 * - Strictly gates ALL init/load/show calls on [ProEntitlementState.isPro] == false AND consent.
 * - Waits for [MobileAds.initialize] completion before issuing [RewardedAd.load].
 * - Prevents duplicate requests, exposes loading/error state for Retry UI, and logs lifecycle events.
 * - Prevents duplicate rewarded-ad grants via [RewardedAdGate].
 * - Grants rewards ONLY inside the official SDK reward callback (never on early dismissal).
 * - Zero interaction with the 100% Offline Science Tutor.
 */
object AdsManager {

    private const val TAG = "SciSprintAds"
    private const val LOAD_COOLDOWN_MS = 15_000L

    @Volatile
    private var sdkInitialized = false
    @Volatile
    private var isInitializing = false
    private val pendingInitCallbacks = mutableListOf<() -> Unit>()

    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded = false
    private var lastRewardedFailureMs = 0L
    private val rewardGate = RewardedAdGate()

    private val _rewardedReady = MutableStateFlow(false)
    val rewardedReady: StateFlow<Boolean> = _rewardedReady.asStateFlow()

    private val _rewardedLoading = MutableStateFlow(false)
    val rewardedLoading: StateFlow<Boolean> = _rewardedLoading.asStateFlow()

    private val _rewardedError = MutableStateFlow<String?>(null)
    val rewardedError: StateFlow<String?> = _rewardedError.asStateFlow()

    fun initializeIfAllowed(
        context: Context,
        entitlement: ProEntitlementState,
        canRequestAds: Boolean,
        onReady: (() -> Unit)? = null
    ) {
        if (!entitlement.shouldShowAds(canRequestAds)) {
            Log.d(TAG, "initializeIfAllowed skipped (isPro=${entitlement.isPro}, canRequestAds=$canRequestAds)")
            clearCachedAds()
            return
        }
        if (sdkInitialized) {
            onReady?.invoke()
            return
        }
        if (onReady != null) {
            synchronized(pendingInitCallbacks) { pendingInitCallbacks.add(onReady) }
        }
        if (isInitializing) return
        isInitializing = true
        Log.d(TAG, "Initializing Google Mobile Ads SDK (testAds=${SciSprintBillingConfig.isUsingOfficialTestAds})")

        runCatching {
            MobileAds.initialize(context.applicationContext) { status ->
                sdkInitialized = true
                isInitializing = false
                Log.d(TAG, "AdMob initialized successfully: adapters=${status.adapterStatusMap.size}")
                val callbacks = synchronized(pendingInitCallbacks) {
                    val copy = pendingInitCallbacks.toList()
                    pendingInitCallbacks.clear()
                    copy
                }
                callbacks.forEach { it.invoke() }
            }
        }.onFailure { err ->
            sdkInitialized = false
            isInitializing = false
            synchronized(pendingInitCallbacks) { pendingInitCallbacks.clear() }
            Log.w(TAG, "AdMob init failed: ${err.javaClass.simpleName}: ${err.message}")
            _rewardedError.value = "Ad service unavailable on this device."
        }
    }

    fun preloadRewardedIfAllowed(
        context: Context,
        entitlement: ProEntitlementState,
        canRequestAds: Boolean,
        forceRetry: Boolean = false
    ) {
        if (!entitlement.shouldShowAds(canRequestAds)) {
            Log.d(TAG, "preloadRewarded skipped (isPro=${entitlement.isPro}, canRequestAds=$canRequestAds)")
            clearCachedAds()
            return
        }
        if (rewardedAd != null) {
            _rewardedReady.value = true
            _rewardedLoading.value = false
            _rewardedError.value = null
            return
        }
        if (isLoadingRewarded) {
            Log.d(TAG, "preloadRewarded skipped: already loading")
            return
        }
        val now = System.currentTimeMillis()
        if (!forceRetry && lastRewardedFailureMs > 0L && now - lastRewardedFailureMs < LOAD_COOLDOWN_MS) {
            Log.d(TAG, "preloadRewarded skipped: cooling down (${(LOAD_COOLDOWN_MS - (now - lastRewardedFailureMs)) / 1000}s left)")
            return
        }

        _rewardedLoading.value = true
        _rewardedError.value = null
        isLoadingRewarded = true

        initializeIfAllowed(context, entitlement, canRequestAds) {
            Log.d(TAG, "Loading rewarded ad unit=${SciSprintBillingConfig.TEST_REWARDED_AD_UNIT_ID}")
            val request = AdRequest.Builder().build()
            runCatching {
                RewardedAd.load(
                    context.applicationContext,
                    SciSprintBillingConfig.TEST_REWARDED_AD_UNIT_ID,
                    request,
                    object : RewardedAdLoadCallback() {
                        override fun onAdLoaded(ad: RewardedAd) {
                            isLoadingRewarded = false
                            rewardedAd = ad
                            _rewardedReady.value = true
                            _rewardedLoading.value = false
                            _rewardedError.value = null
                            Log.d(TAG, "Rewarded ad loaded successfully")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            isLoadingRewarded = false
                            rewardedAd = null
                            _rewardedReady.value = false
                            _rewardedLoading.value = false
                            lastRewardedFailureMs = System.currentTimeMillis()
                            val msg = "Ad unavailable (code ${error.code}). Check internet & tap Retry."
                            _rewardedError.value = msg
                            Log.w(TAG, "Rewarded ad failed: code=${error.code} domain=${error.domain} msg=${error.message}")
                        }
                    }
                )
            }.onFailure { err ->
                isLoadingRewarded = false
                rewardedAd = null
                _rewardedReady.value = false
                _rewardedLoading.value = false
                lastRewardedFailureMs = System.currentTimeMillis()
                _rewardedError.value = "Could not load ad right now. Tap Retry."
                Log.w(TAG, "RewardedAd.load threw: ${err.javaClass.simpleName}: ${err.message}")
            }
        }
    }

    /**
     * Shows an optional rewarded ad ONLY for Free users.
     * Grants reward strictly inside the SDK's verified callback (never on early dismissal).
     */
    fun showRewardedAd(
        activity: Activity,
        entitlement: ProEntitlementState,
        canRequestAds: Boolean,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        if (entitlement.isPro) {
            Log.d(TAG, "showRewardedAd blocked: user is Pro")
            onUnavailable("Pro users never need to watch ads.")
            return
        }
        if (!canRequestAds) {
            Log.w(TAG, "showRewardedAd blocked: canRequestAds=false")
            onUnavailable("Ad consent is required before showing rewarded ads.")
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            Log.d(TAG, "showRewardedAd: ad not ready yet; triggering preload (forceRetry=true)")
            preloadRewardedIfAllowed(activity, entitlement, canRequestAds, forceRetry = true)
            onUnavailable("Loading free hint ad... Please tap again in a few seconds.")
            return
        }

        val sessionId = UUID.randomUUID().toString()
        var earnedInSession = false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded ad shown (session=$sessionId)")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded ad dismissed (session=$sessionId, earned=$earnedInSession)")
                rewardedAd = null
                _rewardedReady.value = false
                preloadRewardedIfAllowed(activity, entitlement, canRequestAds, forceRetry = false)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Log.w(TAG, "Rewarded ad failed to show: code=${error.code} msg=${error.message}")
                rewardedAd = null
                _rewardedReady.value = false
                _rewardedError.value = "Ad failed to display. Tap Retry."
                onUnavailable("Ad failed to display (${error.code}). Tap Retry.")
            }
        }

        Log.d(TAG, "Calling ad.show() (session=$sessionId)")
        ad.show(activity) { rewardItem ->
            earnedInSession = true
            Log.d(TAG, "Verified SDK reward callback fired: ${rewardItem.amount} ${rewardItem.type} (session=$sessionId)")
            rewardGate.grantOnce(sessionId, callbackConfirmed = true, onGrant = onRewardEarned)
        }
    }

    fun clearCachedAds() {
        rewardedAd = null
        isLoadingRewarded = false
        _rewardedReady.value = false
        _rewardedLoading.value = false
        _rewardedError.value = null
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
                override fun onAdLoaded() {
                    Log.d("SciSprintAds", "Test banner ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w("SciSprintAds", "Banner failed: code=${error.code} msg=${error.message}")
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
