package com.anafthdev.mathbrainiac.feature.game.game_result

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize

@Immutable
@Parcelize
data class GameResultState(
    val isXpDoublerActive: Boolean = false,
    val isNewHighScore: Boolean = false,
    val isGameValid: Boolean = true
): Parcelable
