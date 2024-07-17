package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.R

enum class GameDifficulty {
	Easy,
	Medium,
	Hard;

	val localizedName: Int
		get() = when (this) {
			Easy -> R.string.easy
			Medium -> R.string.medium
			Hard -> R.string.hard
		}

	val xpMultiplier: Int
		get() = when (this) {
			Easy -> 1
			Medium -> 2
			Hard -> 3
		}

	val scoreMultiplier: Float
		get() = when (this) {
			Easy -> 1f
			Medium -> 1.5f
			Hard -> 2f
		}

	val baseXp: Int
		get() = when (this) {
			Easy -> 10
			Medium -> 25
			Hard -> 50
		}

	/**
	 * Time per question in seconds
	 */
	val timePerQuestion: Int
		get() = when (this) {
			Easy -> 35
			Medium -> 25
			Hard -> 15
		}
}
