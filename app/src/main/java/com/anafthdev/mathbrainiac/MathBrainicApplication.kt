package com.anafthdev.mathbrainiac

import android.app.Application
import com.anafthdev.mathbrainiac.foundation.common.AdFreeTimer
import com.anafthdev.mathbrainiac.foundation.common.XpDoublerTimer
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class MathBrainiacApplication: Application() {
    @Inject lateinit var xpDoublerTimer: XpDoublerTimer
    @Inject lateinit var adFreeTimer: AdFreeTimer

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
    }
}
