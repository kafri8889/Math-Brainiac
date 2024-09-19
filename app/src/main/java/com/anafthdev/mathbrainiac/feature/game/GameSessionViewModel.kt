package com.anafthdev.mathbrainiac.feature.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.repository.AnswerRecordRepository
import com.anafthdev.mathbrainiac.data.repository.QuestionRepository
import com.anafthdev.mathbrainiac.data.repository.SessionRepository
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.foundation.common.LatexStyleManager
import com.anafthdev.mathbrainiac.foundation.common.QuestionGenerator
import com.anafthdev.mathbrainiac.foundation.common.Timer
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
import com.anafthdev.mathbrainiac.model.Session
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.LocalDateTime
import javax.inject.Inject
import kotlin.math.max
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GameSessionViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val questionRepository: QuestionRepository,
    private val answerRecordRepository: AnswerRecordRepository,
    private val mbPreferenceDataSource: MbPreferenceDataSource,
    private val latexStyleManager: LatexStyleManager,
    savedStateHandle: SavedStateHandle
): BaseViewModel<GameSessionState>(
    savedStateHandle = savedStateHandle,
    defaultState = GameSessionState()
) {

//    private val _answerRecords = mutableListOf<AnswerRecord>()
//    val answerRecords: List<AnswerRecord> = _answerRecords

    /**
     * The current session ID
     */
    private val _currentSessionId = MutableStateFlow<Int?>(null)
    val currentSessionId: StateFlow<Int?> = _currentSessionId

    /**
     * Current session taken from database with [currentSessionId]
     */
    private val _currentSession = MutableStateFlow<Session?>(null)
    val currentSession: StateFlow<Session?> = _currentSession

    /**
     * Current question from current session taken from database with [currentSessionId]
     */
    private val _questions: MutableStateFlow<ImmutableList<Question>> = MutableStateFlow(persistentListOf())
    val questions: StateFlow<ImmutableList<Question>> = _questions

    /**
     * Current answer record from current session taken from database with [currentSessionId]
     */
    private val _answerRecords: MutableStateFlow<ImmutableList<AnswerRecord>> = MutableStateFlow(persistentListOf())
    val answerRecords: StateFlow<ImmutableList<AnswerRecord>> = _answerRecords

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
        // Observe session id and get the session from database
        viewModelScope.launch {
            currentSessionId.flatMapLatest { id ->
                if (id != null) sessionRepository.getSessionById(id)
                else flowOf<Session?>(null)
            }.collectLatest { session ->
                _currentSession.emit(session)
            }
        }

        // Once the session is obtained, update the questions
        viewModelScope.launch {
            currentSessionId.flatMapLatest { id ->
                if (id != null) questionRepository.getQuestionsBySessionId(id)
                else flowOf(emptyList())
            }.collectLatest { questionList ->
                Timber.d("Observed questions: ${questionList.sortedBy { it.index }.map { it.question }}")
                _questions.emit(questionList.sortedBy { it.index }.toImmutableList())
            }
        }

        // Once the session is obtained, update the answer records
        viewModelScope.launch {
            currentSessionId.flatMapLatest { id ->
                if (id != null) answerRecordRepository.getAnswerRecordsBySessionId(id)
                else flowOf(emptyList())
            }.collectLatest { answerRecordList ->
                _answerRecords.emit(answerRecordList.toImmutableList())
            }
        }

        setSessionListener(
            object : SessionListener {
                override fun onTimeChanged(timeLeft: Duration) {}

                override fun onQuestionAnswered(question: Question, answer: AnswerRecord) {
                    Timber.d("On question answered ---------------------------------------")
                    viewModelScope.launch {
                        currentSession.value?.let { session ->
                            sessionRepository.updateSession(
                                session.copy(
                                    score = session.score + if (answer.answer == question.correctAnswer) {
                                        ((session.gameDifficulty.baseXp + (answer.timeLeft * 10)) * session.gameDifficulty.scoreMultiplier).toInt()
                                    } else 0,
                                    xp = session.xp + if (answer.answer == question.correctAnswer) {
                                        session.gameDifficulty.baseXp + (answer.timeLeft * session.gameDifficulty.xpMultiplier)
                                    } else 0
                                )
                            )
                        }
                    }

                    updateState {
                        copy(
                            correctAnswerCount = correctAnswerCount + if (answer.answer == question.correctAnswer) 1 else 0,
//                            score = score + if (answer.answer == question.correctAnswer) {
//                                ((gameDifficulty.baseXp + (answer.timeLeft * 10)) * gameDifficulty.scoreMultiplier).toInt()
//                            } else 0,
//                            xp = xp + if (answer.answer == question.correctAnswer) {
//                                gameDifficulty.baseXp + (answer.timeLeft * gameDifficulty.xpMultiplier)
//                            } else 0
                        )
                    }

                    Timber.d("On question answered ---------------------------------------")
                }

                override fun onTimeFinished() {
                    recordAnswer("")
                }

                override fun onGameFinished() {
                    Timber.d("Game finished")
                    Timber.d("$answerRecords")

                    stopTimer()

//                    val validatedAnswerRecords = validateAnswer()

//                    updateState {
//                        copy(
//                            answerRecords = validatedAnswerRecords
//                        )
//                    }

                    val isGameValid = true

                    viewModelScope.launch {
                        var isNewHighScore = false

                        if (isGameValid) {
                            // The game is valid

                            // Save XP, Coin and Score
                            mbPreferenceDataSource.run {
                                setCoins { it.coins + state.value.correctAnswerCount }
                                setXp { it.xp + (currentSession.value?.xp ?: 0) }

                                when (currentSession.value?.gameCategory ?: 0) {
                                    GameCategory.FractionSimplification -> setFractionSimplificationHighScore {
                                        isNewHighScore = (currentSession.value?.score ?: 0) > it.fractionSimplification
                                        max(it.fractionSimplification, currentSession.value?.score ?: 0)
                                    }
                                    GameCategory.BalancedEquations -> setBalancedEquationsHighScore {
                                        isNewHighScore = (currentSession.value?.score ?: 0) > it.balancedEquations
                                        max(it.balancedEquations, (currentSession.value?.score ?: 0))
                                    }
                                    GameCategory.SequencePatterns -> setSequencePatternsHighScore {
                                        isNewHighScore = (currentSession.value?.score ?: 0) > it.sequencePatterns
                                        max(it.sequencePatterns, (currentSession.value?.score ?: 0))
                                    }
                                    GameCategory.RapidCalculations -> setRapidCalculationsHighScore {
                                        isNewHighScore = (currentSession.value?.score ?: 0) > it.rapidCalculations
                                        max(it.rapidCalculations, (currentSession.value?.score ?: 0))
                                    }
                                    GameCategory.TrueOrFalse -> setTrueOrFalseHighScore {
                                        isNewHighScore = (currentSession.value?.score ?: 0) > it.trueOrFalse
                                        max(it.trueOrFalse, (currentSession.value?.score ?: 0))
                                    }
                                    GameCategory.ModuloArithmetic -> setModuloArithmeticHighScore {
                                        isNewHighScore = (currentSession.value?.score ?: 0) > it.moduloArithmetic
                                        max(it.moduloArithmetic, (currentSession.value?.score ?: 0))
                                    }
                                    GameCategory.Matrix -> setMatrixHighScore {
                                        isNewHighScore = (currentSession.value?.score ?: 0) > it.matrix
                                        max(it.matrix, (currentSession.value?.score ?: 0))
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
//                                    score = 0,
//                                    xp = 0
                                )
                            }
                        }

//                        if (currentSession.value?.isEndlessMode == true) updateState {
//                            copy(
//                                questions = if (questions.size <= QUESTION_ADDITION) {
//                                    questions.take(QUESTION_ADDITION)
//                                } else questions.dropLast(QUESTION_ADDITION)  // Remove the generated last question
//                            )
//                        }

                        sendEvent(GameSessionEvent.GameFinished(isNewHighScore, isGameValid))
                    }
                }
            }
        )
    }

//    /**
//     * Validate the game result
//     *
//     * @return `true` if the game in current session is valid, false otherwise
//     */
//    private fun validateGame(records: List<AnswerRecord>): Boolean {
//        var valid = true
//
//        var totalTime = 0
//        var correctAnswer = 0
//
//        Timber.d("questions: ${questions.value}, records: $records")
//        for (i in questions.value.indices) {
//            // TODO: Index out of bounds
//            if (questions.value[i].correctAnswer == records[i].answer) correctAnswer++
//            totalTime += records[i].timeLeft
//        }
//
//        // if total time greater than max time * 97% (threshold), then invalid
//        if (totalTime >= (currentSession.value?.maxTime ?: 0) * 10 * (97f/100f)) valid = false
//        // if correct answer greater than question size * 60% (threshold), then valid
//        if (correctAnswer >= 10 * (60f/100f)) valid = true
//
//        return valid
//    }

    /**
     * Validate or manipulate answer before sending to game result screen.
     */
    private fun validateAnswer(): List<AnswerRecord> {
        // TODO: remvove this function, move to fraction simplification generator
        val records = answerRecords.value.toMutableList()
//        when (state.value.gameCategory) {
//            GameCategory.FractionSimplification -> {
//                for (i in records.indices) {
//                    LatexParser.parseFraction(records[i].answer)?.let {
//                        val (numerator, denominator) = it
//
//                        if (denominator == 1) {
//                            records[i] = records[i].copy(
//                                answer = numerator.toString()
//                            )
//                        }
//                    }
//                }
//            }
//            GameCategory.BalancedEquations -> {}
//            GameCategory.SequencePatterns -> {}
//            GameCategory.RapidCalculations -> {}
//            GameCategory.TrueOrFalse -> {}
//            GameCategory.ModuloArithmetic -> {}
//            GameCategory.Matrix -> {}
//            GameCategory.Trigonometry -> {}
//            GameCategory.Random -> {}
//        }

        return records
    }

    /**
     * Generate questions for the game. This function prevent to generate the question below [amount]
     */
    private fun generateQuestions(
        amount: Int,
        gameCategory: GameCategory,
        gameDifficulty: GameDifficulty,
        dest: MutableList<Question>
    ) {
        while (dest.size < amount) {
            dest.clear()
            questionGenerator.generate(currentSessionId.value ?: 0, gameDifficulty, gameCategory, amount, dest =  dest)
        }
    }

    private fun nextQuestion() {
        stopTimer()

        timer.reset()
        timer.countDown(currentSession.value?.maxTime?.seconds ?: 0.seconds, 1.seconds)

        viewModelScope.launch {
            val state = state.value

            if (state.currentQuestionIndex + 1 >= questions.value.size && currentSession.value?.isEndlessMode != true) {
                sessionListener?.onGameFinished()
                return@launch
            }

            if (currentSession.value?.isEndlessMode == true) {
                val newQuestions = questionGenerator.generate(
                    currentSessionId.value ?: 0,
                    currentSession.value?.gameDifficulty ?: GameDifficulty.Easy,
                    currentSession.value?.gameCategory ?: GameCategory.FractionSimplification,
                    QUESTION_ADDITION,
                    lastIndex = questions.value.lastIndex
                )

                questionRepository.insertQuestion(*newQuestions.toTypedArray())
            }

            updateState {
                copy(
                    currentQuestionIndex = state.currentQuestionIndex + 1,
                    timeLeft = currentSession.value?.maxTime ?: 0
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

        viewModelScope.launch {
            val session = Session(
                id = Random.nextInt(),
                score = 0,
                xp = 0,
                gameCategory = gameCategory,
                gameDifficulty = gameDifficulty,
                maxTime = timePerQuestion.inWholeSeconds.toInt(),
                isEndlessMode = endlessMode,
                createdAt = LocalDateTime.now()
            )

            withContext(Dispatchers.IO) {
                sessionRepository.insertSession(session)
            }

            _currentSessionId.emit(session.id)

            generateQuestions(
                amount = if (endlessMode) 2 else 10,
                gameCategory = gameCategory,
                gameDifficulty = gameDifficulty,
                dest = questions
            )

            withContext(Dispatchers.IO) {
                questionRepository.insertQuestion(*questions.toTypedArray())
            }
        }

        Timber.d("Generated questions for $gameCategory with difficulty $gameDifficulty: $questions")

        timer.countDown(timePerQuestion, 1.seconds)

        updateState {
            copy(
                timeLeft = timePerQuestion.inWholeSeconds.toInt(),
                currentQuestionIndex = 0
            ).also { Timber.d("session started: $it") }
        }
    }

    /**
     * Stop the game session and delete current session before stopped if [deleteCurrentSession] is `true`.
     *
     * @param state The state to set after stopping the session.
     */
    fun stopSession(
        deleteCurrentSession: Boolean = false,
        state: GameSessionState.() -> GameSessionState = { GameSessionState() }
    ) {
        viewModelScope.launch {
            currentSession.value?.let {
                if (deleteCurrentSession) sessionRepository.deleteSession(it)
            }

            _currentSessionId.emit(null)
        }

        isSessionRunning = false
        timer.stop()
        updateState { state(this) }
    }

    fun recordAnswer(answer: String) {
        Timber.d("Recording answer ------------------------------------")

        questions.value.getOrNull(state.value.currentQuestionIndex)?.let { question ->
            val isCorrect = answer == question.correctAnswer

            Timber.d("Is answer correct (questionId: ${question.id})? $isCorrect")

            val answerRecord = AnswerRecord(
                id = Random.nextInt(),
                questionId = question.id,
                answer = answer,
                timeLeft = state.value.timeLeft,
                sessionId = currentSession.value?.id ?: 0
            )

            Timber.d("Current question: $question")
            Timber.d("Current question index: ${state.value.currentQuestionIndex}")
            Timber.d("Next question: ${questions.value.getOrNull(state.value.currentQuestionIndex + 1)}")
            Timber.d("Answer record to insert: $answerRecord")
            Timber.d("Answer records before: ${answerRecords.value}")

            viewModelScope.launch {
                answerRecordRepository.insertAnswerRecord(answerRecord)
            }

            sessionListener?.onQuestionAnswered(question, answerRecord)

            if (currentSession.value?.isEndlessMode == true && !isCorrect) {
                viewModelScope.launch {
                    val nextQuestions = questions.value.slice(state.value.currentQuestionIndex + 1..questions.value.lastIndex)
                    questionRepository.deleteQuestion(*nextQuestions.toTypedArray())
                }

                sessionListener?.onGameFinished()
                return
            }

            nextQuestion()

            Timber.d("Answer records after: ${answerRecords.value}")
        }

        Timber.d("Answer recorded ------------------------------------")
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
