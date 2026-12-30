package com.biosprint.app.monetization

import android.app.Activity
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Handles Google User Messaging Platform (UMP) consent before requesting ads.
 *
 * - Strictly enforces UMP consent for production ad units.
 * - When official Google AdMob TEST ad unit IDs are configured and no production UMP
 *   form exists yet, allows test-ad requests cleanly so development testing works.
 */
class ConsentManager {
    companion object {
        private const val TAG = "SciSprintConsent"
    }

    private val _canRequestAds = MutableStateFlow(SciSprintBillingConfig.isUsingOfficialTestAds)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _privacyOptionsRequired = MutableStateFlow(false)
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired.asStateFlow()

    fun gatherConsent(activity: Activity, onComplete: () -> Unit = {}) {
        val usingTestAds = SciSprintBillingConfig.isUsingOfficialTestAds
        Log.d(TAG, "gatherConsent started (usingTestAds=$usingTestAds)")

        runCatching {
            val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
            val params = ConsentRequestParameters.Builder().build()

            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    Log.d(
                        TAG,
                        "UMP update success: canRequestAds=${consentInfo.canRequestAds()}, formAvailable=${consentInfo.isConsentFormAvailable}"
                    )
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(TAG, "UMP form error (${formError.errorCode}): ${formError.message}")
                        }
                        val umpAllows = consentInfo.canRequestAds()
                        _canRequestAds.value = umpAllows || (usingTestAds && !consentInfo.isConsentFormAvailable)
                        _privacyOptionsRequired.value =
                            consentInfo.privacyOptionsRequirementStatus ==
                                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                        Log.d(TAG, "Final canRequestAds=${_canRequestAds.value} (umpAllows=$umpAllows)")
                        onComplete()
                    }
                },
                { requestError ->
                    Log.w(TAG, "UMP update failed (${requestError.errorCode}): ${requestError.message}")
                    val umpAllows = consentInfo.canRequestAds()
                    _canRequestAds.value = umpAllows || usingTestAds
                    Log.d(TAG, "Fallback canRequestAds=${_canRequestAds.value} (usingTestAds=$usingTestAds)")
                    onComplete()
                }
            )
        }.onFailure { err ->
            Log.w(TAG, "UMP unavailable: ${err.javaClass.simpleName}: ${err.message}")
            _canRequestAds.value = usingTestAds
            onComplete()
        }
    }

    fun showPrivacyOptionsForm(activity: Activity) {
        runCatching {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                if (formError != null) {
                    Log.w(TAG, "Privacy options form error: ${formError.message}")
                }
                val umpAllows = UserMessagingPlatform.getConsentInformation(activity).canRequestAds()
                _canRequestAds.value = umpAllows || SciSprintBillingConfig.isUsingOfficialTestAds
            }
        }
    }
}
