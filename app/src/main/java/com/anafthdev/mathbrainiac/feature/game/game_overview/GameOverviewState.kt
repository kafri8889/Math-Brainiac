package com.anafthdev.mathbrainiac.feature.game.game_overview

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import kotlinx.parcelize.Parcelize

@Parcelize
@Immutable
data class GameOverviewState(
    val gameCategory: GameCategory = GameCategory.FractionSimplification,
    val gameDifficulty: GameDifficulty = GameDifficulty.Easy,
    val isXpDoublerActive: Boolean = false,
    val isEndlessModeEnabled: Boolean = false,
    val highScore: Int = 0
): Parcelable
