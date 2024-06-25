package com.anafthdev.common

enum class GameDifficulty {
	Easy,
	Medium,
	Hard;

	val xpMultiplier: Int
		get() = when (this) {
			Easy -> 1
			Medium -> 2
			Hard -> 3
		}
}
