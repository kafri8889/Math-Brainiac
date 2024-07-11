package com.anafthdev.game_result

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.model.AnswerRecord
import com.anafthdev.model.Question
import kotlinx.parcelize.Parcelize

@Immutable
@Parcelize
data class GameResultState(
    val answerRecords: List<AnswerRecord> = emptyList(),
    val questions: List<Question> = emptyList(),
    val scores: Int = 0
): Parcelable
