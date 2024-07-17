package com.anafthdev.mathbrainiac.feature.game_result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.foundation.common.Quad
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): BaseViewModel<GameResultState>(
    savedStateHandle = savedStateHandle,
    defaultState = GameResultState()
) {

    private val gameCategory: Flow<GameCategory> = savedStateHandle
        .getStateFlow<GameCategory?>("gameCategory", null)
        .filterNotNull()

    private val gameDifficulty: Flow<GameDifficulty> = savedStateHandle
        .getStateFlow<GameDifficulty?>("gameDifficulty", null)
        .filterNotNull()

    private val questionCount: Flow<Int> = savedStateHandle.getStateFlow("questionCount", 0)
    private val correctAnswerCount: Flow<Int> = savedStateHandle.getStateFlow("correctAnswerCount", 0)
    private val score: Flow<Int> = savedStateHandle.getStateFlow("score", 0)
    private val xp: Flow<Int> = savedStateHandle.getStateFlow("xp", 0)

//    private val answerRecords: Flow<String> = savedStateHandle.getStateFlow("answerRecords", "[]")
//
//    private val questions: Flow<String> = savedStateHandle.getStateFlow("questions", "[]")

    init {
//        viewModelScope.launch {
//            combine(
//                answerRecords,
//                questions,
//                gameCategory,
//                gameDifficulty
//            ) { answerRecordJson, questionsJson, category, difficulty ->
//                Quad(answerRecordJson, questionsJson, category, difficulty)
//            }.collectLatest { (answerRecordJson, questionsJson, category, difficulty) ->
//                val answerRecordList = Json.decodeFromString<List<AnswerRecord>>(answerRecordJson)
//                val questionList = Json.decodeFromString<List<Question>>(questionsJson)
//
//                var correctAnswer = 0
//                var xps = 0
//                for (i in questionList.indices) {
//                    if (answerRecordList[i].answer == questionList[i].correctAnswer) {
//                        xps += difficulty.baseXp + (answerRecordList[i].timeLeft * difficulty.xpMultiplier)
//                        correctAnswer++
//                    }
//                }
//
//                updateState {
//                    copy(
//                        answerRecords = answerRecordList,
//                        questions = questionList,
//                        correctAnswer = correctAnswer,
//                        wrongAnswer = questionList.size - correctAnswer,
//                        xp = xps
//                    )
//                }
//            }
//        }

        viewModelScope.launch {
            combine(
                questionCount,
                correctAnswerCount,
                score,
                xp
            ) { questionCount, correctAnswerCount, score, xp ->
                Quad(questionCount, correctAnswerCount, score, xp)
            }.collectLatest { (questionCount, correctAnswerCount, score, xp) ->
                updateState {
                    copy(
                        correctAnswer = correctAnswerCount,
                        wrongAnswer = questionCount - correctAnswerCount,
                        scores = score,
                        coins = correctAnswerCount,
                        xp = xp
                    )
                }
            }
        }

        viewModelScope.launch {
            gameDifficulty.collectLatest { difficulty ->
                updateState {
                    copy(
                        gameDifficulty = difficulty
                    )
                }
            }
        }

        viewModelScope.launch {
            gameCategory.collectLatest { category ->
                updateState {
                    copy(
                        gameCategory = category
                    )
                }
            }
        }
    }

}
