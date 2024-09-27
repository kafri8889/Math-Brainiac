package com.anafthdev.mathbrainiac.feature.game.game

import android.os.Parcelable
import com.anafthdev.mathbrainiac.data.GamePad
import com.anafthdev.mathbrainiac.model.PowerUpPreference
import kotlinx.parcelize.Parcelize
import javax.annotation.concurrent.Immutable

/**
 * @property gamePad The pad type of the game
 * @property gameCountDownTimer Count down timer before game start in seconds
 * @property canAnswer Whether the user can answer the question or not by clicking the pad
 */
@Parcelize
@Immutable
data class GameState(
    val gamePad: GamePad = GamePad.MultipleChoice,
    val gameCountDownTimer: Int = GameViewModel.INTERVAL_BEFORE_GAME_START_IN_SECOND,
    val vibrationEnabled: Boolean = true,
    val canAnswer: Boolean = true,
    val powerUpPreference: PowerUpPreference = PowerUpPreference()
): Parcelable
