package com.anafthdev.game_overview

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import kotlinx.parcelize.Parcelize

@Parcelize
@Immutable
data class GameOverviewState(
	val gameCategory: GameCategory = GameCategory.Random,
	val gameDifficulty: GameDifficulty = GameDifficulty.Easy,
	val highScore: Int = 0
): Parcelable
