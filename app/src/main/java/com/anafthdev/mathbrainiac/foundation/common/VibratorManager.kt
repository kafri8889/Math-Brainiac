package com.anafthdev.mathbrainiac.foundation.common

import android.content.Context
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi

class VibratorManager(private val context: Context) {

    @delegate:RequiresApi(Build.VERSION_CODES.S)
    private val vibratorManager: VibratorManager by lazy {
        context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
    }

    private val vibrator: Vibrator by lazy {
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    fun vibrate(
        duration: Long,
        amplitude: Int = VibrationEffect.DEFAULT_AMPLITUDE
    ) {
        val effect = VibrationEffect.createOneShot(duration, amplitude)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            vibratorManager.vibrate(CombinedVibration.createParallel(effect))
        } else vibrator.vibrate(effect)
    }

}
