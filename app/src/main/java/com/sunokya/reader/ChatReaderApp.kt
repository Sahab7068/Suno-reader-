package com.sunokya.reader

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.MobileAds

class ChatReaderApp : Application(), Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {

    lateinit var preferences: ReaderPreferences
        private set

    lateinit var adManager: AdManager
        private set

    private var currentActivity: Activity? = null
    private var hasHandledColdStart = false

    override fun onCreate() {
        super<Application>.onCreate()
        preferences = ReaderPreferences(this)
        adManager = AdManager(this)
        registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)

        // Initialize Google Mobile Ads off the main blocking path.
        Thread {
            MobileAds.initialize(this) {
                currentActivity?.runOnUiThread {
                    adManager.preloadAll()
                }
            }
        }.start()
    }

    fun markColdStartHandled() {
        hasHandledColdStart = true
    }

    override fun onStart(owner: LifecycleOwner) {
        if (!hasHandledColdStart) return
        val activity = currentActivity ?: return
        adManager.showAppOpenIfAvailable(
            activity = activity,
            isFromForegroundResume = true
        )
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        currentActivity = activity
    }

    override fun onActivityStarted(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) {
            currentActivity = null
        }
    }
}
