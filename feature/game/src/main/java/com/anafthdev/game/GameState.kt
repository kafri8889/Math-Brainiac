package com.anafthdev.game

import android.os.Parcelable
import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import com.anafthdev.game.data.GamePad
import kotlinx.parcelize.Parcelize
import javax.annotation.concurrent.Immutable

@Parcelize
@Immutable
data class GameState(
	val gameDifficulty: GameDifficulty = GameDifficulty.Easy,
	val gameCategory: GameCategory = GameCategory.Random,
	val gamePad: GamePad = GamePad.MultipleChoice
): Parcelable
