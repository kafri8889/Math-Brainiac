package com.anafthdev.mathbrainiac.foundation.common

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration

open class Timer(
	protected val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {

	private var isRunning: Boolean = false
	private var timerType: TimerType = TimerType.CountDown
	private var countUpData: CountUpData? = null
	private var countDownData: CountDownData? = null
	private var timeListener: TimeListener? = null
	private var job: Job? = null

	fun isRunning(): Boolean = isRunning

	// TODO: Merge with isRunning
	fun isActive(): Boolean = job?.isActive ?: false

	fun getElapsedTime(): Duration {
		return when (timerType) {
			TimerType.CountDown -> countDownData?.timeLeft ?: Duration.ZERO
			TimerType.CountUp -> countUpData?.elapsed ?: Duration.ZERO
		}
	}

	fun setTimeListener(listener: TimeListener?) {
		timeListener = listener
	}

	fun start() {
		val started = job?.start()
		isRunning = true
		Timber.d("timer started: ${job == null} | $started")
	}

	fun stop() {
		job?.cancel(CancellationException("Cancelled or stopped by user"))
		job = null
		isRunning = false
	}

	/**
	 * Reset timer to default state
	 */
	fun reset() {
		job?.cancelChildren()
		job = null
		countDownData = null
		countUpData = null
		isRunning = false
		timerType = TimerType.CountDown
		Timber.d("Timer rested: ${job == null}")
	}

	fun pause() {
		job?.cancelChildren()
		job = null

		isRunning = false
	}

	fun resume() {
		Timber.d("Resume: $isRunning, $countDownData, $countUpData")

		if (!isRunning && (countDownData != null || countUpData != null)) {
			isRunning = true
			if (timerType == TimerType.CountDown) countDown(
				countDownData!!.timeLeft,
				countDownData!!.interval
			) else countUp(countUpData!!.interval)
		}
	}

	fun countDown(future: Duration, interval: Duration) {
		timerType = TimerType.CountDown

		countDownData = CountDownData(
			interval = interval,
			timeLeft = future
		)

		job?.cancelChildren()
		job = null
		job = scope.launch(
			start = CoroutineStart.LAZY
		) {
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

		Timber.d("count down timer initialized: $countDownData")
	}

	fun countUp(interval: Duration) {
		countUpData = CountUpData(
			interval = interval,
			elapsed = Duration.ZERO
		)

		job?.cancelChildren()
		job = null
		job = scope.launch(
			start = CoroutineStart.LAZY
		) {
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
