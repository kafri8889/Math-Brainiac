package com.anafthdev.game

import com.anafthdev.model.AnswerRecord
import com.anafthdev.model.Question

sealed class GameEvent {

    data class GameFinished(val questions: List<Question>, val answerRecords: List<AnswerRecord>): GameEvent()

}
