package com.anafthdev.mathbrainiac.feature.game_result

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import kotlinx.parcelize.Parcelize

@Immutable
@Parcelize
data class GameResultState(
    val gameDifficulty: GameDifficulty = GameDifficulty.Easy,
    val gameCategory: GameCategory = GameCategory.Random,
    val isNewHighScore: Boolean = false,
    val correctAnswer: Int = 0,
    val wrongAnswer: Int = 0,
    val scores: Int = 0,
    val coins: Int = 0,
    val xp: Int = 0,
): Parcelable
