package com.anafthdev.mathbrainiac.feature.game

import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question


sealed class GameEvent {

    data class GameFinished(val questions: List<Question>, val answerRecords: List<AnswerRecord>): GameEvent()

}
