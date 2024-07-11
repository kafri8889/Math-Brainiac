package com.anafthdev.mathbrainiac.feature.game_result

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
import kotlinx.parcelize.Parcelize

@Immutable
@Parcelize
data class GameResultState(
    val answerRecords: List<AnswerRecord> = emptyList(),
    val questions: List<Question> = emptyList(),
    val scores: Int = 0
): Parcelable
