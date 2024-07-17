package com.anafthdev.mathbrainiac.feature.game

import android.os.Parcelable
import com.anafthdev.mathbrainiac.data.GamePad
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import kotlinx.parcelize.Parcelize
import javax.annotation.concurrent.Immutable

/**
 * @property gameDifficulty The difficulty level of the game
 * @property gameCategory The category of the game
 * @property gamePad The pad type of the game
 * @property gameCountDownTimer Count down timer before game start in seconds
 * @property correctAnswerCount The number of correct answers in the current game session.
 * @property score The score gained by the player.
 * @property xp The XP gained by the player.
 */
@Parcelize
@Immutable
data class GameState(
    val gameDifficulty: GameDifficulty = GameDifficulty.Easy,
    val gameCategory: GameCategory = GameCategory.Random,
    val gamePad: GamePad = GamePad.MultipleChoice,
    val gameCountDownTimer: Int = GameViewModel.INTERVAL_BEFORE_GAME_START_IN_SECOND,
    val correctAnswerCount: Int = 0,
    val score: Int = 0,
    val xp: Int = 0
): Parcelable
