package com.mmushtaq04.coupoop.data.ads

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.mmushtaq04.coupoop.BuildConfig
import com.mmushtaq04.coupoop.data.purchase.PremiumManager

object AdMobManager {
    private var adsReady by mutableStateOf(false)
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    /** Asks for consent where required (UK/EEA), then starts the ads SDK. */
    fun initialize(activity: Activity) {
        if (PremiumManager.isPremium(activity)) return
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        consent.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    onConsentUpdated(activity, consent)
                }
            },
            { onConsentUpdated(activity, consent) }
        )
        // Consent from an earlier session is usable straight away.
        onConsentUpdated(activity, consent)
    }

    private fun onConsentUpdated(activity: Activity, consent: ConsentInformation) {
        privacyOptionsRequired = consent.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (consent.canRequestAds() && !adsReady) {
            MobileAds.initialize(activity.applicationContext) {}
            adsReady = true
        }
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {}
    }

    @Composable
    fun BannerAd() {
        if (!adsReady) return
        AndroidView(
            factory = { ctx ->
                if (PremiumManager.isPremium(ctx)) android.view.View(ctx)
                else AdView(ctx).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = BuildConfig.ADMOB_BANNER_ID
                    loadAd(AdRequest.Builder().build())
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
