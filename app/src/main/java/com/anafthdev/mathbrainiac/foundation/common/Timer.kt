package com.anafthdev.mathbrainiac.foundation.common

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration

class Timer(
	private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {

	private var isPaused: Boolean = false
	private var timerType: TimerType = TimerType.CountDown
	private var countUpData: CountUpData? = null
	private var countDownData: CountDownData? = null
	private var timeListener: TimeListener? = null
	private var job: Job? = null

	fun setTimeListener(listener: TimeListener) {
		timeListener = listener
	}

	fun start() {
		job?.start()
	}

	fun stop() {
		job?.cancel(CancellationException("Cancelled by user"))
	}

	/**
	 * Reset timer to default state
	 */
	fun reset() {
		job?.cancel()
		job = null
		countDownData = null
		countUpData = null
		isPaused = false
		timerType = TimerType.CountDown
	}

	fun pause() {
		job?.cancel()
		job = null

		isPaused = true
	}

	fun resume() {
        Timber.d("Resume: $isPaused, $countDownData, $countUpData")

		if (isPaused && (countDownData != null || countUpData != null)) {
			isPaused = false
			if (timerType == TimerType.CountDown) countDown(
				countDownData!!.timeLeft,
				countDownData!!.interval
			) else countUp(countUpData!!.interval)
		}
	}

	fun countDown(future: Duration, interval: Duration) {
		timerType = TimerType.CountDown

		job?.cancel()
		job = null
		job = scope.launch(
			start = CoroutineStart.LAZY
		) {
			countDownData = CountDownData(
                interval = interval,
                timeLeft = future
            )

			while (true) {
                delay(interval)
				if (countDownData != null) {
					countDownData!!.timeLeft -= interval
					if (countDownData!!.timeLeft.isNegative()) {
						timeListener?.onFinish()
						break
					} else timeListener?.onTick(countDownData!!.timeLeft)
				}
			}
		}
	}

	fun countUp(interval: Duration) {
		job?.cancel()
		job = null
		job = scope.launch(
			start = CoroutineStart.LAZY
		) {
			countUpData = CountUpData(
                interval = interval,
                elapsed = Duration.ZERO
            )

			while (true) {
                delay(interval)
				if (countUpData != null) {
					countUpData!!.elapsed += interval
					timeListener?.onTick(countUpData!!.elapsed)
				}
			}
		}
	}

	interface TimeListener {
		fun onTick(time: Duration)
		fun onFinish()
	}

}

private enum class TimerType {
	CountDown,
	CountUp
}

private data class CountDownData(
	var interval: Duration,
	var timeLeft: Duration
)

private data class CountUpData(
	var interval: Duration,
	var elapsed: Duration
)
