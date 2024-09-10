package com.anafthdev.mathbrainiac.feature.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.foundation.common.LatexParser
import com.anafthdev.mathbrainiac.foundation.common.LatexStyleManager
import com.anafthdev.mathbrainiac.foundation.common.QuestionGenerator
import com.anafthdev.mathbrainiac.foundation.common.Timer
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import kotlin.math.max
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class GameSessionViewModel @Inject constructor(
    private val mbPreferenceDataSource: MbPreferenceDataSource,
    private val latexStyleManager: LatexStyleManager,
    savedStateHandle: SavedStateHandle
): BaseViewModel<GameSessionState>(
    savedStateHandle = savedStateHandle,
    defaultState = GameSessionState()
) {

    private val _answerRecords = mutableListOf<AnswerRecord>()
    val answerRecords: List<AnswerRecord> = _answerRecords

    private val questionGenerator = QuestionGenerator(latexStyleManager)
    private val timer: Timer = Timer().apply {
        setTimeListener(object : Timer.TimeListener {
            override fun onTick(time: Duration) {
                sessionListener?.onTimeChanged(time)

                Timber.d("millisUntilFinished: ${time.inWholeMilliseconds}")

                viewModelScope.launch {
                    updateState {
                        copy(
                            timeLeft = time.inWholeSeconds.toInt()
                        ).also { Timber.d("timeLeft: ${it.timeLeft}") }
                    }
                }
            }

            override fun onFinish() {
                sessionListener?.onTimeFinished()
            }
        })
    }

    private var sessionListener: SessionListener? = null

    var isSessionRunning: Boolean = false
        private set

    init {
        setSessionListener(
            object : SessionListener {
                override fun onTimeChanged(timeLeft: Duration) {}

                override fun onQuestionAnswered(question: Question, answer: AnswerRecord) {
                    updateState {
                        copy(
                            correctAnswerCount = correctAnswerCount + if (answer.answer == question.correctAnswer) 1 else 0,
                            score = score + if (answer.answer == question.correctAnswer) {
                                ((gameDifficulty.baseXp + (answer.timeLeft * 10)) * gameDifficulty.scoreMultiplier).toInt()
                            } else 0,
                            xp = xp + if (answer.answer == question.correctAnswer) {
                                gameDifficulty.baseXp + (answer.timeLeft * gameDifficulty.xpMultiplier)
                            } else 0
                        )
                    }
                }

                override fun onTimeFinished() {
                    recordAnswer("")
                }

                override fun onGameFinished() {
                    Timber.d("Game finished")
                    Timber.d("$answerRecords")

                    stopTimer()

                    val validatedAnswerRecords = validateAnswer()

                    updateState {
                        copy(
                            answerRecords = validatedAnswerRecords
                        )
                    }

                    val isGameValid = if (state.value.isEndlessMode) true
                    else validateGame(validatedAnswerRecords)

                    viewModelScope.launch {
                        var isNewHighScore = false

                        if (isGameValid) {
                            // The game is valid

                            // Save XP, Coin and Score
                            mbPreferenceDataSource.run {
                                setCoins { it.coins + state.value.correctAnswerCount }
                                setXp { it.xp + state.value.xp }

                                when (state.value.gameCategory) {
                                    GameCategory.FractionSimplification -> setFractionSimplificationHighScore {
                                        isNewHighScore = state.value.score > it.fractionSimplification
                                        max(it.fractionSimplification, state.value.score)
                                    }
                                    GameCategory.BalancedEquations -> setBalancedEquationsHighScore {
                                        isNewHighScore = state.value.score > it.balancedEquations
                                        max(it.balancedEquations, state.value.score)
                                    }
                                    GameCategory.SequencePatterns -> setSequencePatternsHighScore {
                                        isNewHighScore = state.value.score > it.sequencePatterns
                                        max(it.sequencePatterns, state.value.score)
                                    }
                                    GameCategory.RapidCalculations -> setRapidCalculationsHighScore {
                                        isNewHighScore = state.value.score > it.rapidCalculations
                                        max(it.rapidCalculations, state.value.score)
                                    }
                                    GameCategory.TrueOrFalse -> setTrueOrFalseHighScore {
                                        isNewHighScore = state.value.score > it.trueOrFalse
                                        max(it.trueOrFalse, state.value.score)
                                    }
                                    GameCategory.ModuloArithmetic -> setModuloArithmeticHighScore {
                                        isNewHighScore = state.value.score > it.moduloArithmetic
                                        max(it.moduloArithmetic, state.value.score)
                                    }
                                    GameCategory.Matrix -> setMatrixHighScore {
                                        isNewHighScore = state.value.score > it.matrix
                                        max(it.matrix, state.value.score)
                                    }
//                                    GameCategory.Trigonometry -> setTrigonometryHighScore {
//                                        isNewHighScore = state.value.score > it.trigonometry
//                                        max(it.trigonometry, state.value.score)
//                                    }
                                }
                            }
                        } else {
                            // Invalid game
                            updateState {
                                copy(
                                    correctAnswerCount = 0,
                                    score = 0,
                                    xp = 0
                                )
                            }
                        }

                        if (state.value.isEndlessMode) updateState {
                            copy(
                                questions = if (questions.size <= QUESTION_ADDITION) {
                                    questions.take(QUESTION_ADDITION)
                                } else questions.dropLast(QUESTION_ADDITION)  // Remove the generated last question
                            )
                        }

                        sendEvent(GameSessionEvent.GameFinished(isNewHighScore, isGameValid))
                    }
                }
            }
        )
    }

    /**
     * Validate the game result
     *
     * @return `true` if the game in current session is valid, false otherwise
     */
    private fun validateGame(records: List<AnswerRecord>): Boolean {
        var valid = true

        var totalTime = 0
        var correctAnswer = 0

        Timber.d("questions: ${state.value.questions}, records: $records")
        for (i in state.value.questions.indices) {
            if (state.value.questions[i].correctAnswer == records[i].answer) correctAnswer++
            totalTime += records[i].timeLeft
        }

        // if total time greater than max time * 97% (threshold), then invalid
        if (totalTime >= state.value.maxTime * 10 * (97f/100f)) valid = false
        // if correct answer greater than question size * 60% (threshold), then valid
        if (correctAnswer >= 10 * (60f/100f)) valid = true

        return valid
    }

    /**
     * Validate or manipulate answer before sending to game result screen.
     */
    private fun validateAnswer(): List<AnswerRecord> {
        when (state.value.gameCategory) {
            GameCategory.FractionSimplification -> {
                for (i in answerRecords.indices) {
                    LatexParser.parseFraction(answerRecords[i].answer)?.let {
                        val (numerator, denominator) = it

                        if (denominator == 1) {
                            _answerRecords[i] = answerRecords[i].copy(
                                answer = numerator.toString()
                            )
                        }
                    }
                }
            }
            GameCategory.BalancedEquations -> {}
            GameCategory.SequencePatterns -> {}
            GameCategory.RapidCalculations -> {}
            GameCategory.TrueOrFalse -> {}
            GameCategory.ModuloArithmetic -> {}
            GameCategory.Matrix -> {}
//            GameCategory.Trigonometry -> {}
//            GameCategory.Random -> {}
        }

        return answerRecords
    }

    /**
     * Generate questions for the game. This function prevent to generate the question below [amount]
     */
    private fun generateQuestions(amount: Int, gameCategory: GameCategory, gameDifficulty: GameDifficulty, dest: MutableList<Question>) {
        while (dest.size < amount) {
            dest.clear()
            questionGenerator.generate(gameDifficulty, gameCategory, amount, dest)
        }
    }

    private fun nextQuestion() {
        stopTimer()

        timer.reset()
        timer.countDown(state.value.maxTime.seconds, 1.seconds)

        viewModelScope.launch {
            val state = state.value

            if (state.currentQuestionIndex + 1 >= state.questions.size && !state.isEndlessMode) {
                sessionListener?.onGameFinished()
                return@launch
            }

            updateState {
                copy(
                    currentQuestionIndex = state.currentQuestionIndex + 1,
                    currentQuestion = state.questions[state.currentQuestionIndex + 1],
                    timeLeft = state.maxTime,
                    questions = questions.toMutableList().apply {
                        if (isEndlessMode) questionGenerator.generate(gameDifficulty, gameCategory, size + QUESTION_ADDITION, this)
                    }
                )
            }

            startTimer()
        }
    }

    /**
     * Start the game session.
     */
    fun startSession(
        gameDifficulty: GameDifficulty,
        gameCategory: GameCategory,
        timePerQuestion: Duration = gameDifficulty.timePerQuestion.seconds,
        endlessMode: Boolean = false
    ) {
        val questions = mutableListOf<Question>()

        isSessionRunning = true
        generateQuestions(if (endlessMode) 2 else 10, gameCategory, gameDifficulty, questions)

        Timber.d("Generated questions for $gameCategory with difficulty $gameDifficulty: $questions")

        timer.countDown(timePerQuestion, 1.seconds)

        updateState {
            copy(
                gameCategory = gameCategory,
                gameDifficulty = gameDifficulty,
                questions = questions,
                currentQuestion = questions[0],
                maxTime = timePerQuestion.inWholeSeconds.toInt(),
                timeLeft = timePerQuestion.inWholeSeconds.toInt(),
                isEndlessMode = endlessMode
            ).also { Timber.d("session started: $it") }
        }
    }

    /**
     * Stop the game session.
     *
     * @param state The state to set after stopping the session.
     */
    fun stopSession(
        state: GameSessionState.() -> GameSessionState = { GameSessionState() }
    ) {
        isSessionRunning = false
        timer.stop()
        _answerRecords.clear()
        updateState { state(this) }
    }

    fun recordAnswer(answer: String) {
        state.value.currentQuestion?.let { question ->
            val isCorrect = answer == question.correctAnswer

            Timber.d("Is answer correct (questionId: ${question.id})? $isCorrect")

            val answerRecord = AnswerRecord(
                id = Random.nextInt(),
                questionId = question.id,
                answer = answer,
                timeLeft = state.value.timeLeft
            )

            Timber.d("Current question: $question")
            Timber.d("Answer record to insert: $answerRecord")
            Timber.d("Answer records before: $_answerRecords")

            sessionListener?.onQuestionAnswered(question, answerRecord)
            _answerRecords.add(answerRecord)

            if (state.value.isEndlessMode && !isCorrect) {
                sessionListener?.onGameFinished()
                return
            }

            nextQuestion()

            Timber.d("Answer records after: $_answerRecords")
        }
    }

    fun setSessionListener(sessionListener: SessionListener) {
        this.sessionListener = sessionListener
    }

    fun startTimer() {
        timer.start()
    }

    fun stopTimer() {
        timer.stop()
    }

    fun pauseTimer() {
        timer.pause()
    }

    fun resumeTimer() {
        timer.resume()
    }

    interface SessionListener {

        /**
         * Called when the current question is answered
         */
        fun onQuestionAnswered(question: Question, answer: AnswerRecord)

        /**
         * Called when the time changed
         */
        fun onTimeChanged(timeLeft: Duration)

        /**
         * Called when time for current question is finished
         */
        fun onTimeFinished()

        /**
         * Called when the game is finished (all question answered)
         */
        fun onGameFinished()
    }

    companion object {
        /**
         * Question addition for endless mode, every user answered a question, then a new question will be generated.
         */
        const val QUESTION_ADDITION = 1
    }

}
