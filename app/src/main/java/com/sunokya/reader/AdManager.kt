package com.sunokya.reader

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

class AdManager(private val appContext: Context) {

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAppOpen = false
    private var appOpenLoadTimeMs: Long = 0L

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false
    private var lastInterstitialShownMs: Long = 0L

    private var isShowingAd = false
    private var suppressNextAppOpen = false

    private val _appOpenReady = MutableStateFlow(false)
    val appOpenReady: StateFlow<Boolean> = _appOpenReady.asStateFlow()

    fun preloadAll() {
        loadAppOpenAd()
        loadInterstitialAd()
    }

    fun suppressNextForegroundAppOpen() {
        suppressNextAppOpen = true
    }

    fun loadAppOpenAd() {
        if (isLoadingAppOpen || isAppOpenAdAvailable()) return
        isLoadingAppOpen = true
        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            appContext,
            APP_OPEN_AD_UNIT_ID,
            request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    appOpenLoadTimeMs = Date().time
                    isLoadingAppOpen = false
                    _appOpenReady.value = true
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    appOpenAd = null
                    isLoadingAppOpen = false
                    _appOpenReady.value = false
                }
            }
        )
    }

    private fun isAppOpenAdAvailable(): Boolean {
        val ad = appOpenAd ?: return false
        val elapsedMs = Date().time - appOpenLoadTimeMs
        val fourHoursMs = 4L * 3600L * 1000L
        return elapsedMs < fourHoursMs
    }

    fun showAppOpenIfAvailable(
        activity: Activity,
        isFromForegroundResume: Boolean = false,
        onComplete: () -> Unit = {}
    ) {
        if (isFromForegroundResume && suppressNextAppOpen) {
            suppressNextAppOpen = false
            onComplete()
            return
        }
        if (isShowingAd || activity.isFinishing || activity.isDestroyed) {
            onComplete()
            return
        }
        if (!isAppOpenAdAvailable()) {
            loadAppOpenAd()
            onComplete()
            return
        }
        val ad = appOpenAd ?: run {
            onComplete()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                _appOpenReady.value = false
                isShowingAd = false
                loadAppOpenAd()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                _appOpenReady.value = false
                isShowingAd = false
                loadAppOpenAd()
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
            }
        }
        isShowingAd = true
        ad.show(activity)
    }

    fun loadInterstitialAd() {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        val request = AdRequest.Builder().build()
        InterstitialAd.load(
            appContext,
            INTERSTITIAL_AD_UNIT_ID,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingInterstitial = false
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    interstitialAd = null
                    isLoadingInterstitial = false
                }
            }
        )
    }

    fun showInterstitialIfReady(
        activity: Activity,
        onComplete: () -> Unit
    ) {
        val now = System.currentTimeMillis()
        val cooldownPassed = (now - lastInterstitialShownMs) >= INTERSTITIAL_COOLDOWN_MS
        val ad = interstitialAd

        if (ad == null || isShowingAd || !cooldownPassed || activity.isFinishing || activity.isDestroyed) {
            loadInterstitialAd()
            onComplete()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowingAd = false
                loadInterstitialAd()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                isShowingAd = false
                loadInterstitialAd()
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
                lastInterstitialShownMs = System.currentTimeMillis()
            }
        }
        suppressNextAppOpen = true
        isShowingAd = true
        ad.show(activity)
    }

    companion object {
        const val APP_OPEN_AD_UNIT_ID = "ca-app-pub-4223271609836011/8632032271"
        const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-4223271609836011/1471727557"
        private const val INTERSTITIAL_COOLDOWN_MS = 60_000L
    }
}
