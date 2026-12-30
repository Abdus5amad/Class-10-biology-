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
 * Required for GDPR/EEA/UK compliance when serving AdMob advertisements.
 */
class ConsentManager {
    companion object {
        private const val TAG = "SciSprintConsent"
    }

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _privacyOptionsRequired = MutableStateFlow(false)
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired.asStateFlow()

    fun gatherConsent(activity: Activity, onComplete: () -> Unit = {}) {
        runCatching {
            val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
            val params = ConsentRequestParameters.Builder().build()

            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(TAG, "Consent form error: ${formError.message}")
                        }
                        _canRequestAds.value = consentInfo.canRequestAds()
                        _privacyOptionsRequired.value =
                            consentInfo.privacyOptionsRequirementStatus ==
                                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                        onComplete()
                    }
                },
                { requestError ->
                    Log.w(TAG, "Consent info update failed: ${requestError.message}")
                    _canRequestAds.value = consentInfo.canRequestAds()
                    onComplete()
                }
            )
        }.onFailure { err ->
            Log.w(TAG, "UMP unavailable: ${err.javaClass.simpleName}")
            _canRequestAds.value = false
            onComplete()
        }
    }

    fun showPrivacyOptionsForm(activity: Activity) {
        runCatching {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                if (formError != null) {
                    Log.w(TAG, "Privacy options form error: ${formError.message}")
                }
                _canRequestAds.value = UserMessagingPlatform.getConsentInformation(activity).canRequestAds()
            }
        }
    }
}
