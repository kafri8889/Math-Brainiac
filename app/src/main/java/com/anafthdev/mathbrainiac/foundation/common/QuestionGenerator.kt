package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.foundation.extension.nextBoolean
import com.anafthdev.mathbrainiac.model.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.random.Random

class QuestionGenerator(private val latexStyleManager: LatexStyleManager) {

	/**
	 * @param amount The amount of questions to generate
	 */
	fun generate(
		sessionId: Int,
        gameDifficulty: GameDifficulty,
        gameCategory: GameCategory,
        amount: Int = 10,
		lastIndex: Int = 0,
		dest: MutableList<Question>
	) {
		val generator = when (gameCategory) {
			GameCategory.FractionSimplification -> FractionSimplificationQuestionGenerator(sessionId)
			GameCategory.BalancedEquations -> BalanceEquationQuestionGenerator(latexStyleManager, sessionId)
			GameCategory.RapidCalculations -> RapidCalculationQuestionGenerator(latexStyleManager, sessionId)
			GameCategory.SequencePatterns -> SequencePatternQuestionGenerator(sessionId)
			GameCategory.TrueOrFalse -> TrueOrFalseQuestionGenerator(latexStyleManager, sessionId)
			GameCategory.ModuloArithmetic -> ModuloArithmeticQuestionGenerator(latexStyleManager, sessionId)
			GameCategory.Matrix -> MatrixQuestionGenerator(latexStyleManager, sessionId)
		}

		var index = lastIndex
		while (dest.size < amount) {
			generator.generateQuestion(gameDifficulty, index, Random.nextInt())?.let {
				dest.add(it)
				index++
			}
		}

		println("Generated question: $dest")
	}

	/**
	 * @param amount The amount of questions to generate
	 */
	fun generate(
		sessionId: Int,
        gameDifficulty: GameDifficulty,
        gameCategory: GameCategory,
        amount: Int = 10,
		lastIndex: Int = 0
	): List<Question> {
		val dest = mutableListOf<Question>()
		val generator = when (gameCategory) {
			GameCategory.FractionSimplification -> FractionSimplificationQuestionGenerator(sessionId)
			GameCategory.BalancedEquations -> BalanceEquationQuestionGenerator(latexStyleManager, sessionId)
			GameCategory.RapidCalculations -> RapidCalculationQuestionGenerator(latexStyleManager, sessionId)
			GameCategory.SequencePatterns -> SequencePatternQuestionGenerator(sessionId)
			GameCategory.TrueOrFalse -> TrueOrFalseQuestionGenerator(latexStyleManager, sessionId)
			GameCategory.ModuloArithmetic -> ModuloArithmeticQuestionGenerator(latexStyleManager, sessionId)
			GameCategory.Matrix -> MatrixQuestionGenerator(latexStyleManager, sessionId)
		}

		var index = lastIndex
		while (dest.size < amount) {
			generator.generateQuestion(gameDifficulty, index, Random.nextInt())?.let {
				dest.add(it)
				index++
			}
		}

		println("Generated question: $dest")

		return dest
	}

	interface Generator {
		val sessionId: Int

		/**
		 * Generate a question based on the given [gameDifficulty] and [id].
		 *
		 * @return The generated question or null if question cannot be generated.
		 */
		fun generateQuestion(
			gameDifficulty: GameDifficulty,
			index: Int,
			id: Int
		): Question?
	}
}

private class FractionSimplificationQuestionGenerator(override val sessionId: Int): QuestionGenerator.Generator {

	private data class Fraction(
		val numerator: Int,
		val denominator: Int
	) {
		override fun equals(other: Any?): Boolean {
			if (other is Fraction) {
				return numerator == other.numerator && denominator == other.denominator
			}

			return super.equals(other)
		}

		override fun hashCode(): Int {
			var result = numerator
			result = 31 * result + denominator
			return result
		}

		/**
		 * Try to simplify the fraction if possible.
		 *
		 * @return A copy of this fraction with simplified numerator and denominator
		 */
		fun simplify(): Fraction {
			// Simplify the fraction if necessary. For example if numerator is 2 and denominator is 4,
			// then the simplified fraction is 1/2
			val gcd = MathHelper.gcd(numerator, denominator)
			val simplifiedNumerator = numerator / gcd
			val simplifiedDenominator = denominator / gcd

			return Fraction(simplifiedNumerator, simplifiedDenominator)
		}

		fun toLatex(): String {
			return LatexBuilder().apply {
				if (denominator == 1) append(numerator)
				else appendFraction(numerator, denominator)
			}.toString()
		}
	}

	private fun generateNumeratorAndDenominator(
		gameDifficulty: GameDifficulty
	): Fraction {
		val (numerator: Int, denominator: Int) = QuestionRules
			.FractionSimplificationRule
			.RandomNumeratorAndDenominatorRule()
			.getRule(gameDifficulty)

		return Fraction(numerator, denominator)
	}

	override fun generateQuestion(
        gameDifficulty: GameDifficulty,
		index: Int,
        id: Int
	): Question {
		val fractions = mutableListOf<Fraction>()
		val simplifiedFractions = mutableListOf<Fraction>()

		while (fractions.size < 4) {
			val fraction = generateNumeratorAndDenominator(gameDifficulty)
			val simplifiedFraction = fraction.simplify()

			// Check if the simplified fraction is already in the list,
			// if so, skip it, otherwise add it
			if (!simplifiedFractions.contains(simplifiedFraction)) {
				fractions.add(fraction)
				simplifiedFractions.add(simplifiedFraction)
			}
		}

		return when (val model = QuestionModels.FractionSimplification.models.random()) {
			QuestionModels.FractionSimplification.ProperFractionModel.id -> {

				// First fraction is the question and the simplifiedFraction is the correct answer
				val questionReplaceableLatex = QuestionModels.FractionSimplification.ProperFractionModel(
					numerator = fractions[0].numerator,
					denominator = fractions[0].denominator
				).toReplaceableLatex()

				val correctAnswer = LatexBuilder()
					.appendFraction(simplifiedFractions[0].numerator, simplifiedFractions[0].denominator)
					.toString()

				Question(
					id = id,
					question = questionReplaceableLatex.latex,
					correctAnswer = correctAnswer,
					sessionId = sessionId,
					index = index,
					answers = simplifiedFractions
						.map { it.toLatex() }
						.shuffled() // Shuffle the answers
				)
			}
			QuestionModels.FractionSimplification.MixedFraction.id -> {
				val numerator: Int
				val denominator: Int

				// First fraction is the question and the simplifiedFraction is the correct answer
				// Because this is mixed fraction, the numerator must be greater than the denominator.
				// if numerator and denominator should flip, then the correct answer must flip too
				if (fractions[0].denominator > fractions[0].numerator) {
					numerator = fractions[0].denominator
					denominator = fractions[0].numerator
				} else {
					numerator = fractions[0].numerator
					denominator = fractions[0].denominator
				}

				val whole = numerator / denominator
				val mixedNumerator = numerator - whole * denominator

				// In some cases, the mixed numerator can be simplified to 0,
				// e.g:
				// 		10/5 => 2(0/5)
				// 		32/32 => 1(0/32)
				// if this case occurs, change the question to proper fraction form
				val questionReplaceableLatex: ReplaceableLatex = if (mixedNumerator == 0) {
					QuestionModels.FractionSimplification.ProperFractionModel(
						numerator = numerator,
						denominator = denominator
					).toReplaceableLatex()
				} else {
					QuestionModels.FractionSimplification.MixedFraction(
						numerator = mixedNumerator,
						denominator = denominator,
						whole = whole
					).toReplaceableLatex()
				}

				val correctAnswer = Fraction(numerator, denominator).simplify()
				simplifiedFractions[0] = correctAnswer

				Question(
					id = id,
					question = questionReplaceableLatex.latex,
					correctAnswer = correctAnswer.toLatex(),
					sessionId = sessionId,
					index = index,
					answers = simplifiedFractions
						.map { it.toLatex() }
						.shuffled() // Shuffle the answers
				)
			}
			else -> throw UnsupportedOperationException("Unsupported model: $model")
		}
	}
}

private class BalanceEquationQuestionGenerator(
	private val latexStyleManager: LatexStyleManager,
	override val sessionId: Int
): QuestionGenerator.Generator {

	override fun generateQuestion(
		gameDifficulty: GameDifficulty,
		index: Int,
		id: Int
	): Question? {
		val template = when (gameDifficulty) {
			GameDifficulty.Easy -> QuestionModels.Equation.Templates.Template1(
				latexStyleManager = latexStyleManager,
				supportedOperator = setOf(Operator.Plus, Operator.Minus),
				numRange = 1..15
			)
			GameDifficulty.Medium -> QuestionModels.Equation.Templates.Template2(
				latexStyleManager = latexStyleManager,
				supportedOperator = setOf(Operator.Plus, Operator.Minus, Operator.Multiply),
				randomizeOperator = true,
				numRange = 1..12
			)
			GameDifficulty.Hard -> QuestionModels.Equation.Templates.getRandomTemplate(
				latexStyleManager = latexStyleManager,
				supportedOperator = setOf(Operator.Plus, Operator.Minus, Operator.Multiply, Operator.Divide),
				randomizeOperator = true,
				numRange = 1..16,
				randomRange = 2..4
			)
		}

		val (question, answers) = template.generateRandomEquation() ?: return null

		return Question(
			id = id,
			question = question,
			correctAnswer = answers[0].toString(),
			answers = answers.map { it.toString() }.shuffled(),
			sessionId = sessionId,
			index = index
		)
	}

}

private class RapidCalculationQuestionGenerator(
	private val latexStyleManager: LatexStyleManager,
	override val sessionId: Int
): QuestionGenerator.Generator {

	override fun generateQuestion(
		gameDifficulty: GameDifficulty,
		index: Int,
		id: Int
	): Question? {
		val template = when (gameDifficulty) {
			GameDifficulty.Easy -> QuestionModels.Equation.Templates.Template1(latexStyleManager)
			GameDifficulty.Medium -> QuestionModels.Equation.Templates.Template5(
				latexStyleManager = latexStyleManager,
				numRange = 1..15
			)
			GameDifficulty.Hard -> QuestionModels.Equation.Templates.Template6(
				latexStyleManager = latexStyleManager,
				numRange = 1..15
			)
		}

		val (question, answers) = template.generateRandomEquation() ?: return null

		return Question(
			id = id,
			question = question,
			correctAnswer = answers[0].toString(),
			answers = answers.map { it.toString() }.shuffled(),
			sessionId = sessionId,
			index = index
		)
	}

}

private class SequencePatternQuestionGenerator(override val sessionId: Int): QuestionGenerator.Generator {

	override fun generateQuestion(
		gameDifficulty: GameDifficulty,
		index: Int,
		id: Int
	): Question {
		val decoyAnswers = mutableListOf<Int>()

		val answer: Int?
		val question = when (val model = QuestionModels.SequencePattern.models.random()) {
			QuestionModels.SequencePattern.ArithmeticSequence.id -> {
				val a = QuestionRules.SequencePatternRule.RandomA().getRule(gameDifficulty)
				val d = QuestionRules.SequencePatternRule.RandomD().getRule(gameDifficulty)
				val n = QuestionRules.SequencePatternRule.RandomN(true).getRule(gameDifficulty)
				val minStartN = QuestionRules.SequencePatternRule.RandomN.MIN_ARITHMETIC_N - 2
				val sequenceIndexForQuestion =  (minStartN..<n).random()
				answer = QuestionModels.SequencePattern.getMultiLevelArithmeticSequence(a, sequenceIndexForQuestion + 1, listOf(d))
				QuestionModels.SequencePattern.ArithmeticSequence(a, d, n, sequenceIndexForQuestion).also {
					decoyAnswers.addAll(it.generateDecoyAnswer())
				}.toReplaceableLatex()
			}
			QuestionModels.SequencePattern.GeometricSequence.id -> {
				val a = QuestionRules.SequencePatternRule.RandomA().getRule(gameDifficulty)
				val r = QuestionRules.SequencePatternRule.RandomR().getRule(gameDifficulty)
				val n = QuestionRules.SequencePatternRule.RandomN(false).getRule(gameDifficulty)
				val minStartN = QuestionRules.SequencePatternRule.RandomN.MIN_GEOMETRIC_N - 1
				val sequenceIndexForQuestion =  (minStartN..<n).random()
				answer = QuestionModels.SequencePattern.getGeometricSequence(a, r, sequenceIndexForQuestion + 1)
				QuestionModels.SequencePattern.GeometricSequence(a, r, n, sequenceIndexForQuestion).also {
					decoyAnswers.addAll(it.generateDecoyAnswer())
				}.toReplaceableLatex()
			}
			QuestionModels.SequencePattern.MultiLevelArithmeticSequence.id -> {
				val a = QuestionRules.SequencePatternRule.RandomA().getRule(gameDifficulty)
				val n = QuestionRules.SequencePatternRule.RandomN(true).getRule(gameDifficulty)
				val levels = QuestionRules.SequencePatternRule.RandomLevels().getRule(gameDifficulty)
				val minStartN = QuestionRules.SequencePatternRule.RandomN.MIN_ARITHMETIC_N - 2
				val sequenceIndexForQuestion =  (minStartN..<n).random()
				answer = QuestionModels.SequencePattern.getMultiLevelArithmeticSequence(a, sequenceIndexForQuestion + 1, levels)
				QuestionModels.SequencePattern.MultiLevelArithmeticSequence(a, n, levels, sequenceIndexForQuestion).also {
					decoyAnswers.addAll(it.generateDecoyAnswer())
				}.toReplaceableLatex()
			}
			QuestionModels.SequencePattern.FindUn.id -> {
				val a = QuestionRules.SequencePatternRule.RandomA().getRule(gameDifficulty)
				val d = QuestionRules.SequencePatternRule.RandomD().getRule(gameDifficulty)
				val nForQuestion = QuestionRules.SequencePatternRule.RandomNForQuestion().getRule(gameDifficulty)
				val n = QuestionRules.SequencePatternRule.RandomN(true).getRule(gameDifficulty)
				answer = QuestionModels.SequencePattern.getMultiLevelArithmeticSequence(a, nForQuestion, listOf(d))
				QuestionModels.SequencePattern.FindUn(a, d, n, nForQuestion).also {
					decoyAnswers.addAll(it.generateDecoyAnswer())
				}.toReplaceableLatex()
			}
			else -> throw UnsupportedOperationException("Unsupported model: $model")
		}

		return Question(
			id = id,
			question = question.latex,
			correctAnswer = answer.toString(),
			sessionId = sessionId,
			index = index,
			answers = decoyAnswers
				.also { it.add(0, answer) }
				.map { it.toString() }
				.shuffled()
		)
	}
}

private class TrueOrFalseQuestionGenerator(
	private val latexStyleManager: LatexStyleManager,
	override val sessionId: Int
): QuestionGenerator.Generator {
	override fun generateQuestion(gameDifficulty: GameDifficulty, index: Int, id: Int): Question? {
		val models = when (gameDifficulty) {
			GameDifficulty.Medium, GameDifficulty.Hard -> QuestionModels.TrueOrFalse.models
			GameDifficulty.Easy -> listOf(
				QuestionModels.TrueOrFalse.Model1.id,
				QuestionModels.TrueOrFalse.Model2.id,
			)
		}

		val (question, answer) = when (val model = models.random()) {
			QuestionModels.TrueOrFalse.Model1.id -> {
				QuestionModels.TrueOrFalse.Model1(
					supportedOperator = Operator.entries.toSet(),
					numRange = 1..50,
					numRangeForDivision = 1..12,
					numRangeForMultiplication = 1..15,
					latexStyleManager = latexStyleManager
				).generateRandomEquation()
			}
			QuestionModels.TrueOrFalse.Model2.id -> {
				QuestionModels.TrueOrFalse.Model2(
					supportedOperator = Operator.entries.toSet(),
					numRange = 1..50,
					numRangeForDivision = 1..12,
					numRangeForMultiplication = 1..15,
					latexStyleManager = latexStyleManager
				).generateRandomEquation()
			}
			QuestionModels.TrueOrFalse.Model3.id -> {
				QuestionModels.TrueOrFalse.Model3(
					supportedOperator = Operator.entries.toSet(),
					numRange = 1..12,
					latexStyleManager = latexStyleManager
				).generateRandomEquation().let {
					it ?: return null
				}
			}
			else -> throw UnsupportedOperationException("Unsupported model: $model")
		}

		return Question(
			id = id,
			question = question,
			correctAnswer = answer.toString(),
			answers = listOf(true.toString(), false.toString()),
			sessionId = sessionId,
			index = index
		)
	}
}

private class ModuloArithmeticQuestionGenerator(
	private val latexStyleManager: LatexStyleManager,
	override val sessionId: Int
): QuestionGenerator.Generator {

	override fun generateQuestion(gameDifficulty: GameDifficulty, index: Int, id: Int): Question {
		val answers: List<Int>
		val shouldAGreaterThanB = Random.nextBoolean(75)
		val b = QuestionRules.ModuloArithmeticRule.RandomValue().getRule(gameDifficulty)
		val a = if (shouldAGreaterThanB) {
			QuestionRules.ModuloArithmeticRule.RandomValueFromN(b).getRule(gameDifficulty)
		} else QuestionRules.ModuloArithmeticRule.RandomValue().getRule(gameDifficulty)

		val question = when (val model = QuestionModels.ModuloArithmetic.models.random()) {
			QuestionModels.ModuloArithmetic.Model1.id -> {
				QuestionModels.ModuloArithmetic.Model1(
					a = a,
					b = b,
					latexStyleManager = latexStyleManager
				).apply {
					answers = generateModuloChoices(a, b)
				}.toReplaceableLatex()
			}
			else -> throw UnsupportedOperationException("Unsupported model: $model")
		}

		return Question(
			id = id,
			question = question.latex,
			correctAnswer = (a % b).toString(),
			answers = answers.map { it.toString() },
			sessionId = sessionId,
			index = index
		)
	}
}

private class MatrixQuestionGenerator(
	private val latexStyleManager: LatexStyleManager,
	override val sessionId: Int
): QuestionGenerator.Generator {
	override fun generateQuestion(gameDifficulty: GameDifficulty, index: Int, id: Int): Question? {
		// Gunakan coroutine untuk menjalankan generate matrix di background
		return runBlocking {
			withContext(Dispatchers.Default) {
				generateMatrixQuestion(gameDifficulty, index, id)
			}
		}
	}

	private fun generateMatrixQuestion(gameDifficulty: GameDifficulty, index: Int, id: Int): Question? {
		val model = QuestionModels.Matrix.models.random()
		val (m, n) = QuestionRules.MatrixRule.RandomSize(
			shouldSizeBeEquals = Random.nextBoolean(60)
		).getRule(gameDifficulty)

		val elementRule = QuestionRules.MatrixRule.RandomElement()

		val matrix1 = mutableListOf<List<Int>>()
		val matrix2 = mutableListOf<List<Int>>()

		buildMatrix(m to n, matrix1) {
			elementRule.getRule(gameDifficulty)
		}

		if (model == QuestionModels.Matrix.Multiplication.id) {
			val (_, p) = QuestionRules.MatrixRule.RandomSize(
				shouldSizeBeEquals = Random.nextBoolean(60)
			).getRule(gameDifficulty)

			buildMatrix(n to p, matrix2) {
				QuestionRules.MatrixRule.RandomElementForMultiplication().getRule(gameDifficulty)
			}
		} else buildMatrix(m to n, matrix2) {
			elementRule.getRule(gameDifficulty)
		}

		val answer: String
		val answers = mutableListOf<String>()

		val question = when (model) {
			QuestionModels.Matrix.Addition.id -> {
				QuestionModels.Matrix.Addition(
					matrix1 = matrix1,
					matrix2 = matrix2,
					latexStyleManager = latexStyleManager
				).apply {
					answer = generateAnswerAndFakes(this, answers)
				}.toReplaceableLatex()
			}
			QuestionModels.Matrix.Subtraction.id -> {
				QuestionModels.Matrix.Subtraction(
					matrix1 = matrix1,
					matrix2 = matrix2,
					latexStyleManager = latexStyleManager
				).apply {
					answer = generateAnswerAndFakes(this, answers)
				}.toReplaceableLatex()
			}
			QuestionModels.Matrix.Multiplication.id -> {
				QuestionModels.Matrix.Multiplication(
					matrix1 = matrix1,
					matrix2 = matrix2,
					latexStyleManager = latexStyleManager
				).apply {
					answer = generateAnswerAndFakes(this, answers)
				}.toReplaceableLatex()
			}
			else -> throw UnsupportedOperationException("Unsupported model: $model")
		}

		return Question(
			id = id,
			question = question.latex,
			correctAnswer = answer,
			answers = answers.shuffled(),
			sessionId = sessionId,
			index = index
		)
	}

	private fun generateAnswerAndFakes(
		model: QuestionModels.Matrix,
		answers: MutableList<String>
	): String {
		val correctMatrixAnswer = model.getAnswer()
		val answer = matrixToLatex(correctMatrixAnswer, latexStyleManager)
		answers.add(answer)

		while (answers.size < 4) {
			var fakeAnswer = matrixToLatex(model.generateFakeAnswer(correctMatrixAnswer), latexStyleManager)

			if (fakeAnswer != answer && fakeAnswer !in answers) {
				answers.add(fakeAnswer)
			} else {
				var attempt = 10
				val fallbackAnswers = mutableListOf<String>()

				while (attempt > 0) {
					fakeAnswer = matrixToLatex(model.generateFakeAnswer(correctMatrixAnswer), latexStyleManager)
					if (fakeAnswer != answer && fakeAnswer !in answers) {
						fallbackAnswers.add(fakeAnswer)
						attempt--
					}
				}

				// Fallback in case valid answers are not enough
				if (answers.size + fallbackAnswers.size >= 4) {
					answers.addAll(fallbackAnswers.take(4 - answers.size))
				}
			}
		}


		return answer
	}

	private fun matrixToLatex(matrix: List<List<Int>>, latexStyleManager: LatexStyleManager): String {
		return ReplaceableLatex.Builder()
			.appendMatrix(matrix.map { it.map { it.toString() } }, latexStyleManager.matrixStyle)
			.build()
			.latex
	}

	private fun buildMatrix(
		size: Pair<Int, Int>,
		dest: MutableList<List<Int>>,
		getElement: () -> Int
	) {
		for (i in 0 until size.first) {
			dest.add(
				mutableListOf<Int>().apply {
					for (j in 0 until size.second) {
						add(getElement())
					}
				}
			)
		}
	}
}
