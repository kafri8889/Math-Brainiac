package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.foundation.extension.nextBoolean
import com.anafthdev.mathbrainiac.foundation.extension.randomExcluding
import com.anafthdev.mathbrainiac.foundation.extension.randomExcludingOrNull
import timber.log.Timber
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

/**
 * Here we define the models for generating questions.
 */
interface QuestionModel {

	interface Models {
		/**
		 * List of models that will be used to generate questions.
		 */
		val models: List<String>
	}

	interface Model {
		/**
		 * Converts the model to [ReplaceableLatex].
		 */
		fun toReplaceableLatex(): ReplaceableLatex

		interface ID {
			/**
			 * Unique identifier for the model.
			 */
			val id: String
		}

	}

}

object QuestionModels {

	open class FractionSimplification: QuestionModel {

		companion object: QuestionModel.Models {
			const val REPLACEABLE_FRACTION_ID_ANSWER = "fs_answer"
			override val models: List<String>
				get() = listOf(
					ProperFractionModel.id,
					MixedFraction.id
				)
		}

		/**
		 * Example:
		 *
		 * `\frac{numerator}{denominator}`
		 */
		class ProperFractionModel(
			private val numerator: Int,
			private val denominator: Int
		): QuestionModel.Model {
			override fun toReplaceableLatex(): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.appendFraction(numerator, denominator)
					.append(" \\to ")
					.appendReplaceableFraction(REPLACEABLE_FRACTION_ID_ANSWER)
					.build()
			}

			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}
		}

		/**
		 * Example:
		 *
		 * `whole\frac{numerator}{denominator}` | `3(1/2)`
		 */
		class MixedFraction(
			private val numerator: Int,
			private val denominator: Int,
			private val whole: Int
		): QuestionModel.Model {
			override fun toReplaceableLatex(): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.append(whole)
					.appendFraction(numerator, denominator)
					.append(" \\to ")
					.appendReplaceableFraction(REPLACEABLE_FRACTION_ID_ANSWER)
					.build()
			}

			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}
		}
	}

	/**
	 * Common model for math equation
	 */
	open class Equation: QuestionModel {
		companion object: QuestionModel.Models {
			override val models: List<String>
				get() = listOf()
		}

		abstract class Template {

			protected val useLeftEq = Random.nextBoolean()

			/**
			 * Replace actual value with this variable, if null then the variable will not be replaced
			 */
			var variablePlaceHolder: String? = "?"

			abstract val supportedOperator: Set<Operator>

			abstract val numRange: IntRange

			abstract val latexStyleManager: LatexStyleManager

			/**
			 * If `true` all operator in this equation will be randomized, otherwise all operator are equals
			 */
			abstract val randomizeOperator: Boolean

			/**
			 * Generate random equation, return the question and the available answer, first element is the correct answer
			 *
			 * @return <Question, List<Answer>> or null if the equation cannot be generated
			 */
			abstract fun generateRandomEquation(): Pair<String, List<Int>>?

			/**
			 * Generate decoy answers untuk mengecoh user based on the correct answer and operator
			 */
			protected abstract fun generateDecoyAnswers(correctAnswer: Int, vararg operator: Operator): List<Int>

			/**
			 * Build the equation from the given left and right equation
			 */
			protected abstract fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex

			/**
			 * Append the bracket `()` if [num] < 0. If [num] is not a number, return [num]
			 */
			protected fun appendBracketForNegativeNumber(num: String): String {
				num.toIntOrNull().let {
					return if (it == null) num else if (it < 0) "(${num})" else num
				}
			}
		}

		object Templates {

			/**
			 * @param randomRange The range of the random template to use, make sure the range between 0 until total templates
			 */
			fun getRandomTemplate(
				latexStyleManager: LatexStyleManager,
				numRange: IntRange,
				supportedOperator: Set<Operator>,
				randomizeOperator: Boolean,
				randomRange: IntRange
			): Template {
				return when (Random.nextInt(randomRange.first, randomRange.last)) {
					0 -> Template1(latexStyleManager, numRange, supportedOperator, randomizeOperator)
					1 -> Template2(latexStyleManager, numRange, supportedOperator, randomizeOperator)
					2 -> Template3(latexStyleManager, numRange, supportedOperator, randomizeOperator)
					3 -> Template4(latexStyleManager, numRange, supportedOperator, randomizeOperator)
					else -> throw IllegalStateException("Invalid template, check the random range!")
				}
			}

			/**
			 * a op b = c
			 *
			 * Category: Easy
			 *
			 * Inputs: left = [[a, op, b]], right = [[c]]
			 */
			class Template1(
				override val latexStyleManager: LatexStyleManager,
				override val numRange: IntRange = 1..10,
				override val supportedOperator: Set<Operator> = Operator.entries.toSet(),
				override val randomizeOperator: Boolean = true
			): Template() {

				override fun generateRandomEquation(): Pair<String, List<Int>> {
					var a = numRange.random()
					val b = numRange.random()
					val operator = supportedOperator.random()

					var c = when (operator) {
						Operator.Plus -> a + b
						Operator.Minus -> a - b
						Operator.Multiply -> a * b
						Operator.Divide -> a / b
					}

					// Special case for operator == Divide
					if (operator == Operator.Divide) {
						c = a * b
						a = c.also { c = a }
					}

					val leftEq = mutableListOf(a.toString(), latexStyleManager.getLatexStyleFromOperator(operator), b.toString())
					val rightEq = mutableListOf(c.toString())

					val randomIndex = leftEq.indices.randomExcluding(1)
					val correctAnswer = leftEq[randomIndex]

					variablePlaceHolder?.let {
						leftEq[randomIndex] = it
					}

					return build(leftEq, rightEq).latex to listOf(correctAnswer.toInt()) + generateDecoyAnswers(correctAnswer.toInt(), operator)
				}

				override fun generateDecoyAnswers(
					correctAnswer: Int,
					vararg operator: Operator
				): List<Int> {
					val decoyAnswers = mutableSetOf<Int>()

					// Change operator's effect (e.g., multiply instead of add)
					val alt1 = when (operator[0]) {
						Operator.Plus -> correctAnswer - Random.nextInt(1, 5)
						Operator.Minus -> correctAnswer + Random.nextInt(1, 5)
						Operator.Multiply -> correctAnswer / Random.nextInt(2, 4)
						Operator.Divide -> correctAnswer * Random.nextInt(2, 4)
					}

					if (alt1 != correctAnswer) decoyAnswers.add(alt1)

					// Add a random value in the range but not the correct answer
					while (decoyAnswers.size < 3) {
						val randomDecoy = numRange.random()
						if (randomDecoy != correctAnswer) decoyAnswers.add(randomDecoy)
					}

					return decoyAnswers.toList()
				}

				override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
					return ReplaceableLatex.Builder()
						.append("${appendBracketForNegativeNumber(leftEq[0])} ")
						.append("${leftEq[1]} ")
						.append(appendBracketForNegativeNumber(leftEq[2]))
						.append(" = ")
						.append(appendBracketForNegativeNumber(rightEq[0]))
						.build()
				}
			}

			/**
			 * (a op b) op c = d
			 *
			 * Category: Medium
			 *
			 * Inputs: left = [[a, op, b, op, c]], right = [[d]]
			 */
			class Template2(
				override val latexStyleManager: LatexStyleManager,
				override val numRange: IntRange = 1..15,
				override val supportedOperator: Set<Operator> = Operator.entries.toSet(),
				override val randomizeOperator: Boolean = true
			): Template() {

				private fun randomOperand(numRange: IntRange) = numRange.random()

				override fun generateRandomEquation(): Pair<String, List<Int>> {
					var a: Int
					var b: Int
					var c: Int
					var op1: Operator
					var op2: Operator
					var d: Int

					while (true) {
						a = numRange.random()
						b = numRange.random()
						c = numRange.random()

						op1 = supportedOperator.random()
						op2 = if (randomizeOperator) supportedOperator.random() else op1

						val abResult = when (op1) {
							Operator.Plus -> a + b
							Operator.Minus -> a - b
							Operator.Multiply -> a * b
							Operator.Divide -> if (b != 0 && a % b == 0) a / b else continue
						}

						d = when (op2) {
							Operator.Plus -> abResult + c
							Operator.Minus -> abResult - c
							Operator.Multiply -> abResult * c
							Operator.Divide -> if (c != 0 && abResult % c == 0) abResult / c else continue
						}

						if (d in numRange) break
					}

					val leftEq = mutableListOf(
						"$a",
						latexStyleManager.getLatexStyleFromOperator(op1),
						"$b",
						latexStyleManager.getLatexStyleFromOperator(op2),
						"$c"
					)
					val rightEq = mutableListOf(d.toString())

					val randomIndex = leftEq.indices.randomExcluding(1, 3)
					val correctAnswer = leftEq[randomIndex]

					variablePlaceHolder?.let {
						leftEq[randomIndex] = it
					}

					return build(leftEq, rightEq).latex to listOf(correctAnswer.toInt()) + generateDecoyAnswers(correctAnswer.toInt(), op1, op2)
				}

				override fun generateDecoyAnswers(
					correctAnswer: Int,
					vararg operator: Operator
				): List<Int> {
					val decoyAnswers = mutableSetOf<Int>()

					// Generate decoys based on operations
					val altResult1 = when (operator[0]) {
						Operator.Plus -> correctAnswer - randomOperand(numRange)
						Operator.Minus -> correctAnswer + randomOperand(numRange)
						Operator.Multiply -> correctAnswer / randomOperand(numRange)
						Operator.Divide -> correctAnswer * randomOperand(numRange)
					}

					if (altResult1 != correctAnswer) decoyAnswers.add(altResult1)

					while (decoyAnswers.size < 3) {
						val randomDecoy = numRange.random()
						if (randomDecoy != correctAnswer) decoyAnswers.add(randomDecoy)
					}

					return decoyAnswers.toList()
				}

				override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
					return ReplaceableLatex.Builder()
						.append("{(${appendBracketForNegativeNumber(leftEq[0])} ")
						.append("${leftEq[1]} ")
						.append(appendBracketForNegativeNumber(leftEq[2]), ") ")
						.append("${leftEq[3]} ")
						.append(appendBracketForNegativeNumber(leftEq[4]))
						.append(" = ")
						.append(rightEq[0], "}")
						.build()
				}
			}

			/**
			 * a op b = c op d
			 *
			 * Category: Hard
			 *
			 * Inputs: left = [[a, op, b]], right = [[c, op, d]]
			 */
			class Template3(
				override val latexStyleManager: LatexStyleManager,
				override val numRange: IntRange = 1..10,
				override val supportedOperator: Set<Operator> = Operator.entries.toSet(),
				override val randomizeOperator: Boolean = true
			): Template() {

				private fun randomOperand(numRange: IntRange) = numRange.random()

				private fun findCAndDValue(leftEqResult: Int, operator: Operator): Pair<Int, Int>? {
					val c: Int
					val d: Int

					when (operator) {
						Operator.Plus -> {
							c = numRange.random()
							d = leftEqResult - c
						}
						Operator.Minus -> {
							c = numRange.random()
							d = c - leftEqResult
						}
						Operator.Multiply -> {
							val factors = numRange.filter { leftEqResult % it == 0 && leftEqResult / it in numRange }
							if (factors.isEmpty()) return null
							c = factors.random()
							d = leftEqResult / c
						}
						Operator.Divide -> {
							d = numRange.random()
							c = leftEqResult * d
						}
					}

					return c to d
				}

				override fun generateRandomEquation(): Pair<String, List<Int>>? {
					var a = numRange.random()
					val b = numRange.random()

					val op1 = supportedOperator.random()
					val op2 = if (randomizeOperator) supportedOperator.random() else op1

					val leftEqResult = when (op1) {
						Operator.Plus -> a + b
						Operator.Minus -> a - b
						Operator.Multiply -> a * b
						Operator.Divide -> {
							a *= b
							a / b
						}
					}

					Timber.d("a: $a, b: $b, op1: $op1, op2: $op2, leftEqResult: $leftEqResult")

					var (c, d) = findCAndDValue(leftEqResult, op2) ?: return null

					var attempts = 4
					while (c == a || c == b) {
						val (mc, md) = findCAndDValue(leftEqResult, op2) ?: return null
						c = mc
						d = md
						attempts--

						if (attempts <= 0) break
					}

					val leftEq = mutableListOf(a.toString(), latexStyleManager.getLatexStyleFromOperator(op1), b.toString())
					val rightEq = mutableListOf(c.toString(), latexStyleManager.getLatexStyleFromOperator(op2), d.toString())

					val randomIndex = if (useLeftEq) leftEq.indices.randomExcluding(1)
					else rightEq.indices.randomExcluding(1)

					val correctAnswer = if (useLeftEq) leftEq[randomIndex] else rightEq[randomIndex]

					if (useLeftEq) variablePlaceHolder?.let {
						leftEq[randomIndex] = it
					} else variablePlaceHolder?.let {
						rightEq[randomIndex] = it
					}

					return build(leftEq, rightEq).latex to listOf(correctAnswer.toInt()) + generateDecoyAnswers(correctAnswer.toInt(), op1, op2)
				}

				override fun generateDecoyAnswers(
					correctAnswer: Int,
					vararg operator: Operator
				): List<Int> {
					val decoyAnswers = mutableSetOf<Int>()

					// Generate decoys based on operations
					val altResult1 = when (operator[0]) {
						Operator.Plus -> correctAnswer - randomOperand(numRange)
						Operator.Minus -> correctAnswer + randomOperand(numRange)
						Operator.Multiply -> correctAnswer / randomOperand(numRange)
						Operator.Divide -> correctAnswer * randomOperand(numRange)
					}

					if (altResult1 != correctAnswer) decoyAnswers.add(altResult1)

					while (decoyAnswers.size < 3) {
						val randomDecoy = numRange.random()
						if (randomDecoy != correctAnswer) decoyAnswers.add(randomDecoy)
					}

					return decoyAnswers.toList()
				}

				override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
					return ReplaceableLatex.Builder()
						.append("{${appendBracketForNegativeNumber(leftEq[0])} ")
						.append("${leftEq[1]} ")
						.append(appendBracketForNegativeNumber(leftEq[2]))
						.append(" = ")
						.append(appendBracketForNegativeNumber(rightEq[0]), " ")
						.append("${rightEq[1]} ")
						.append(appendBracketForNegativeNumber(rightEq[2]), "}")
						.build()
				}
			}

			/**
			 * (a op b) op (c op d) = e op f
			 *
			 * Category: Hard
			 *
			 * Inputs: left = [[a, op, b, op, c, op, d]], right = [[e, op, f]]
			 */
			class Template4(
				override val latexStyleManager: LatexStyleManager,
				override val numRange: IntRange = 1..20,
				override val supportedOperator: Set<Operator> = Operator.entries.toSet(),
				override val randomizeOperator: Boolean = true
			): Template() {

				private fun randomOperand(numRange: IntRange) = numRange.random()

				override fun generateRandomEquation(): Pair<String, List<Int>> {
					var a: Int
					var b: Int
					var c: Int
					var d: Int
					var e: Int
					var f: Int
					var op1: Operator
					var op2: Operator
					var op3: Operator
					var op4: Operator
					var leftResult: Int

					while (true) {
						a = numRange.random()
						b = numRange.random()
						c = numRange.random()
						d = numRange.random()

						op1 = supportedOperator.random()
						op2 = if (randomizeOperator) supportedOperator.random() else op1
						op3 = if (randomizeOperator) supportedOperator.random() else op1
						op4 = if (randomizeOperator) supportedOperator.random() else op1

						val abResult = calculateResult(a, b, op1) ?: continue
						val cdResult = calculateResult(c, d, op2) ?: continue
						leftResult = calculateResult(abResult, cdResult, op3) ?: continue

						if (leftResult !in numRange) continue

						e = numRange.random()

						f = when (op4) {
							Operator.Plus -> leftResult - e
							Operator.Minus -> e - leftResult
							Operator.Multiply -> if (leftResult % e == 0) leftResult / e else continue
							Operator.Divide -> if (e != 0 && leftResult * e in numRange) leftResult * e else continue
						}

						if (f in numRange && (op4 == Operator.Plus || op4 == Operator.Minus || f * e == leftResult || leftResult / f == e)) break
					}

					val leftEq = mutableListOf(
						"$a",
						latexStyleManager.getLatexStyleFromOperator(op1),
						"$b",
						latexStyleManager.getLatexStyleFromOperator(op3),
						"$c",
						latexStyleManager.getLatexStyleFromOperator(op2),
						"$d"
					)

					val rightEq = mutableListOf("$e", latexStyleManager.getLatexStyleFromOperator(op4), "$f")

					val randomIndex = if (useLeftEq) leftEq.indices.randomExcluding(1, 3, 5)
					else rightEq.indices.randomExcluding(1)

					val correctAnswer = if (useLeftEq) leftEq[randomIndex] else rightEq[randomIndex]

					if (useLeftEq) variablePlaceHolder?.let {
						leftEq[randomIndex] = it
					} else variablePlaceHolder?.let {
						rightEq[randomIndex] = it
					}

					return build(leftEq, rightEq).latex to listOf(correctAnswer.toInt()) + generateDecoyAnswers(correctAnswer.toInt(), op1, op2, op3, op4)
				}

				private fun calculateResult(a: Int, b: Int, operator: Operator): Int? {
					return when (operator) {
						Operator.Plus -> a + b
						Operator.Minus -> a - b
						Operator.Multiply -> a * b
						Operator.Divide -> if (b != 0 && a % b == 0) a / b else null
					}
				}

				override fun generateDecoyAnswers(correctAnswer: Int, vararg operator: Operator): List<Int> {
					val decoyAnswers = mutableSetOf<Int>()

					// Generate decoys based on operations
					val altResult1 = when (operator[0]) {
						Operator.Plus -> correctAnswer - randomOperand(numRange)
						Operator.Minus -> correctAnswer + randomOperand(numRange)
						Operator.Multiply -> correctAnswer / randomOperand(numRange)
						Operator.Divide -> correctAnswer * randomOperand(numRange)
					}

					if (altResult1 != correctAnswer) decoyAnswers.add(altResult1)

					while (decoyAnswers.size < 3) {
						val randomDecoy = numRange.random()
						if (randomDecoy != correctAnswer) decoyAnswers.add(randomDecoy)
					}

					return decoyAnswers.toList()
				}

				override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
					return ReplaceableLatex.Builder()
						.append("{(", appendBracketForNegativeNumber(leftEq[0]), " ")
						.append("${leftEq[1]} ")
						.append("${appendBracketForNegativeNumber(leftEq[2])}) ")
						.append("${leftEq[3]} ")
						.append("(", appendBracketForNegativeNumber(leftEq[4]), " ")
						.append("${leftEq[5]} ")
						.append("${appendBracketForNegativeNumber(leftEq[6])})")
						.append(" = ")
						.append("${appendBracketForNegativeNumber(rightEq[0])} ")
						.append("${rightEq[1]} ")
						.append(appendBracketForNegativeNumber(rightEq[2]), "}")
						.build()
				}
			}

			/**
			 * a op b op c = d
			 *
			 * Category: Medium
			 *
			 * Inputs: left = [[a, op, b, op, c]], right = [[d]]
			 */
			class Template5(
				override val latexStyleManager: LatexStyleManager,
				override val numRange: IntRange = 1..12,
				override val supportedOperator: Set<Operator> = Operator.entries.toSet(),
				override val randomizeOperator: Boolean = true
			): Template() {

				/**
				 * Return operator 1 and operator 2, where if one of the operators is divide,
				 * then the other operator cannot be divide type
				 *
				 * @return Operator 1 and operator 2
				 */
				private fun getOperator(): Pair<Operator, Operator> {
					val op1 = supportedOperator.random()
					val op2 = ArrayList(supportedOperator).apply {
						remove(Operator.Divide)
					}.random()

					return op1 to op2
				}

				override fun generateRandomEquation(): Pair<String, List<Int>> {
					var a = numRange.random()
					var b = numRange.random()
					var c = numRange.random()
					val (op1, op2) = getOperator()

					if (op1 == Operator.Divide) {
						val (max, min) = max(a, b) to min(a, b)

						if (max % min == 0) a = max.also { b = min }
						else a = (max * Random.nextInt(1, 6)).also { b = max }
					}

					if (op2 == Operator.Divide) {
						val (max, min) = max(b, c) to min(b, c)

						if (max % min == 0) b = max.also { c = min }
						else b = (max * Random.nextInt(1, 6)).also { c = max }
					}

					val d = Parser(Lexer("$a ${op1.symbol} $b ${op2.symbol} $c").tokenize()).parse().accept(CommonVisitor())

					val leftEq = mutableListOf(
						a.toString(),
						latexStyleManager.getLatexStyleFromOperator(op1),
						b.toString(),
						latexStyleManager.getLatexStyleFromOperator(op2),
						c.toString()
					)

					val rightEq = mutableListOf(d.toString())

					val randomIndex = if (useLeftEq) leftEq.indices.randomExcluding(1, 3) else 0
					val correctAnswer = if (useLeftEq) leftEq[randomIndex] else rightEq[randomIndex]

					if (useLeftEq) variablePlaceHolder?.let {
						leftEq[randomIndex] = it
					} else variablePlaceHolder?.let {
						rightEq[randomIndex] = it
					}

					return build(leftEq, rightEq).latex to listOf(correctAnswer.toInt()) + generateDecoyAnswers(correctAnswer.toInt(), op1, op2)
				}

				override fun generateDecoyAnswers(
					correctAnswer: Int,
					vararg operator: Operator
				): List<Int> {
					val decoyAnswers = mutableSetOf<Int>()

					// Decoy 1: Mengubah hasil dengan mengganti operator pertama
					val alt1 = when (operator[0]) {
						Operator.Plus -> correctAnswer - Random.nextInt(1, 5)
						Operator.Minus -> correctAnswer + Random.nextInt(1, 5)
						Operator.Multiply -> if (correctAnswer != 0) correctAnswer / Random.nextInt(2, 4) else Random.nextInt(1, 5)
						Operator.Divide -> if (correctAnswer != 0) correctAnswer * Random.nextInt(2, 4) else Random.nextInt(1, 5)
					}
					if (alt1 != correctAnswer && alt1 in numRange) decoyAnswers.add(alt1)

					// Decoy 2: Mengubah hasil dengan mengganti operator kedua
					val alt2 = when (operator[1]) {
						Operator.Plus -> correctAnswer - Random.nextInt(1, 5)
						Operator.Minus -> correctAnswer + Random.nextInt(1, 5)
						Operator.Multiply -> if (correctAnswer != 0) correctAnswer / Random.nextInt(2, 4) else Random.nextInt(1, 5)
						Operator.Divide -> if (correctAnswer != 0) correctAnswer * Random.nextInt(2, 4) else Random.nextInt(1, 5)
					}
					if (alt2 != correctAnswer && alt2 in numRange) decoyAnswers.add(alt2)

					// Decoy 3: Mengubah hasil dengan melakukan operasi terbalik (invers)
					val alt3 = when (operator[0]) {
						Operator.Plus -> correctAnswer + Random.nextInt(1, 5)
						Operator.Minus -> correctAnswer - Random.nextInt(1, 5)
						Operator.Multiply -> if (correctAnswer != 0) correctAnswer * Random.nextInt(2, 4) else Random.nextInt(1, 5)
						Operator.Divide -> if (correctAnswer != 0) correctAnswer / Random.nextInt(2, 4) else Random.nextInt(1, 5)
					}
					if (alt3 != correctAnswer && alt3 in numRange) decoyAnswers.add(alt3)

					// Decoy 4: Random value yang masih dalam rentang angka tapi bukan jawaban benar
					while (decoyAnswers.size < 3) {
						val randomDecoy = numRange.random()
						if (randomDecoy != correctAnswer) decoyAnswers.add(randomDecoy)
					}

					return decoyAnswers.toMutableList().apply {
						if (correctAnswer < 0) {
							val i = indices.random()
							if (get(i) > 0) set(i, -get(i))
						}
					}
				}

				override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
					return ReplaceableLatex.Builder()
						.append("${appendBracketForNegativeNumber(leftEq[0])} ")
						.append("${leftEq[1]} ")
						.append("${appendBracketForNegativeNumber(leftEq[2])} ")
						.append("${leftEq[3]} ")
						.append(appendBracketForNegativeNumber(leftEq[4]))
						.append(" = ")
						.append(appendBracketForNegativeNumber(rightEq[0]))
						.build()
				}
			}

			/**
			 * a op b op c op d = e
			 *
			 * Category: Hard
			 *
			 * Inputs: left = [[a, op, b, op, c, op, d]], right = [[e]]
			 */
			class Template6(
				override val latexStyleManager: LatexStyleManager,
				override val numRange: IntRange = 1..12,
				override val supportedOperator: Set<Operator> = Operator.entries.toSet(),
				override val randomizeOperator: Boolean = true
			): Template() {

				/**
				 * Rule:
				 * - Max one [Operator.Divide] operator
				 * - Max two [Operator.Multiply] operator
				 * @return Operator 1, operator 2, and operator 3
				 */
				private fun getOperator(): Triple<Operator, Operator, Operator> {
					val operators = supportedOperator.toMutableList()

					val op1 = operators.random()
					if (op1 == Operator.Divide) operators.remove(Operator.Divide)
					val op2 = operators.random()
					if (op2 == Operator.Divide) operators.remove(Operator.Divide)
					if (op1 == Operator.Multiply && op2 == Operator.Multiply) operators.remove(Operator.Multiply)
					val op3 = operators.random()

					return Triple(op1, op2, op3)
				}

				private fun getValidDivisor(dividend: Int): Int {
					val validDivisors = numRange.filter { dividend % it == 0 }
					return if (validDivisors.isNotEmpty()) validDivisors.random() else numRange.random()
				}

				override fun generateRandomEquation(): Pair<String, List<Int>> {
					val a = numRange.random()
					var b = numRange.random()
					var c = numRange.random()
					var d = numRange.random()
					val (op1, op2, op3) = getOperator()

					// Logic untuk operator pembagian
					if (op1 == Operator.Divide) {
						b = getValidDivisor(a)
					}

					if (op2 == Operator.Divide) {
						c = getValidDivisor(b)
					}

					if (op3 == Operator.Divide) {
						d = getValidDivisor(c)
					}

					val e = Parser(Lexer("$a ${op1.symbol} $b ${op2.symbol} $c ${op3.symbol} $d").tokenize()).parse().accept(CommonVisitor())

					val leftEq = mutableListOf(
						a.toString(),
						latexStyleManager.getLatexStyleFromOperator(op1),
						b.toString(),
						latexStyleManager.getLatexStyleFromOperator(op2),
						c.toString(),
						latexStyleManager.getLatexStyleFromOperator(op3),
						d.toString()
					)

					val rightEq = mutableListOf(e.toString())

					val randomIndex = if (useLeftEq) leftEq.indices.randomExcluding(1, 3, 5) else 0
					val correctAnswer = if (useLeftEq) leftEq[randomIndex] else rightEq[randomIndex]

					if (useLeftEq) variablePlaceHolder?.let {
						leftEq[randomIndex] = it
					} else variablePlaceHolder?.let {
						rightEq[randomIndex] = it
					}

					return build(leftEq, rightEq).latex to listOf(correctAnswer.toInt()) + generateDecoyAnswers(correctAnswer.toInt(), op1, op2, op3)
				}

				override fun generateDecoyAnswers(
					correctAnswer: Int,
					vararg operator: Operator
				): List<Int> {
					val decoyAnswers = mutableSetOf<Int>()

					// 1. Modifikasi operator
					operator.forEach { op ->
						val altAnswer = when (op) {
							Operator.Plus -> correctAnswer - Random.nextInt(1, 5)
							Operator.Minus -> correctAnswer + Random.nextInt(1, 5)
							Operator.Multiply -> if (correctAnswer != 0) correctAnswer / Random.nextInt(2, 4) else Random.nextInt(1, 3)
							Operator.Divide -> if (correctAnswer != 0) correctAnswer * Random.nextInt(2, 4) else Random.nextInt(1, 3)
						}

						if (altAnswer != correctAnswer && altAnswer > 0) {
							decoyAnswers.add(altAnswer)
						}
						if (decoyAnswers.size == 3) return decoyAnswers.toList()
					}

					// 2. Pertukaran urutan operasi
					val shuffledOperators = operator.toList().shuffled()
					val shuffledAnswer = when (shuffledOperators[0]) {
						Operator.Plus -> correctAnswer + Random.nextInt(1, 3)
						Operator.Minus -> correctAnswer - Random.nextInt(1, 3)
						Operator.Multiply -> if (correctAnswer != 0) correctAnswer / Random.nextInt(2, 4) else Random.nextInt(1, 3)
						Operator.Divide -> if (correctAnswer != 0) correctAnswer * Random.nextInt(2, 4) else Random.nextInt(1, 3)
					}

					if (shuffledAnswer != correctAnswer && shuffledAnswer > 0) {
						decoyAnswers.add(shuffledAnswer)
					}
					if (decoyAnswers.size == 3) return decoyAnswers.toList()

					// 3. Tambahkan decoy answers secara acak
					while (decoyAnswers.size < 3) {
						val randomDecoy = numRange.random()
						if (randomDecoy != correctAnswer) decoyAnswers.add(randomDecoy)
					}

					return decoyAnswers.toMutableList().apply {
						if (correctAnswer < 0) {
							val i = indices.random()
							if (get(i) > 0) set(i, -get(i))
						}
					}
				}

				override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
					return ReplaceableLatex.Builder()
						.append("${appendBracketForNegativeNumber(leftEq[0])} ")
						.append("${leftEq[1]} ")
						.append("${appendBracketForNegativeNumber(leftEq[2])} ")
						.append("${leftEq[3]} ")
						.append("${appendBracketForNegativeNumber(leftEq[4])} ")
						.append("${leftEq[5]} ")
						.append(appendBracketForNegativeNumber(leftEq[6]))
						.append(" = ")
						.append(appendBracketForNegativeNumber(rightEq[0]))
						.build()
				}
			}
		}
	}

	/**
	 * Example question:
	 * - `2, 4, 6, ?, 10` | a = 2, d = 2
	 * - `3, 9, 27, 81, ?` | a = 3, r = 3
	 * - `2, 4, 7, 11, 16, ?` | a = 2, initialD = 2, increasedD = 1
	 */
	open class SequencePattern: QuestionModel {
		companion object: QuestionModel.Models {
			const val REPLACEABLE_SEQUENCE_LATEX_ID = "sequence"
			override val models: List<String>
				get() = listOf(
					ArithmeticSequence.id,
					GeometricSequence.id,
					MultiLevelArithmeticSequence.id,
					FindUn.id
				)

			/**
			 * Get geometric sequence at [n]
			 */
			fun getGeometricSequence(a: Int, r: Int, n: Int): Int = a * r.toDouble().pow(n - 1).toInt()
			private fun generateGeometricSequence(a: Int, r: Int, n: Int): List<Int> = (1..n).map { getGeometricSequence(a, r, it) }

			/**
			 * Generates a sequence of numbers based on a multi-level arithmetic progression.
			 *
			 * This function calculates each term in the sequence using the formula:
			 *
			 * `Un = a + (n-1)/1! * b + (n-1)(n-2)/2! * c + (n-1)(n-2)(n-3)/3! * d + ...`
			 *
			 * where `a` is the initial value, and `levels` is a list containing the coefficients
			 * for each level of the progression.
			 *
			 * @param a the initial value of the sequence.
			 * @param n the number of terms to generate in the sequence.
			 * @param levels a list of integers representing the coefficients for each level of the sequence.
			 *               The first element corresponds to the coefficient for the (n-1) * b term, the second
			 *               to the (n-1)(n-2)/2 * c term, and so on.
			 * @return a list of integers representing the generated sequence.
			 * @throws IllegalStateException if the levels list is empty.
			 */
			private fun generateMultiLevelArithmeticSequence(a: Int, n: Int, levels: List<Int>): List<Int> {
				if (levels.isEmpty()) throw IllegalStateException("Levels cannot be empty!")

				val sequences = mutableListOf<Int>()

				(1..n).forEach { i ->
					sequences.add(getMultiLevelArithmeticSequence(a, i, levels))
				}

				return sequences
			}

			/**
			 * Get a multi-level arithmetic sequence at [n].
			 *
			 * This function calculates each term in the sequence using the formula:
			 *
			 * `Un = a + (n-1)/1! * b + (n-1)(n-2)/2! * c + (n-1)(n-2)(n-3)/3! * d + ...`
			 *
			 * where `a` is the initial value, and `levels` is a list containing the coefficients
			 * for each level of the progression.
			 *
			 * @param a the initial value of the sequence.
			 * @param n the number at n.
			 * @param levels a list of integers representing the coefficients for each level of the sequence.
			 *               The first element corresponds to the coefficient for the (n-1) * b term, the second
			 *               to the (n-1)(n-2)/2 * c term, and so on.
			 * @return a number at the nth term of the sequence.
			 * @throws IllegalStateException if the levels list is empty.
			 */
			fun getMultiLevelArithmeticSequence(a: Int, n: Int, levels: List<Int>): Int {
				if (levels.isEmpty()) throw IllegalStateException("Levels cannot be empty!")

				val getFormulaForLevelN: (level: Int, n: Int, multiplier: Int) -> Int = { level, m, mul ->
					var numerator = 1
					val denominator = (1..level).reduce { acc, i -> acc * i }

					for (i in 1..level) numerator *= (m - i)

					numerator *= mul

					numerator / denominator
				}

				var un = a
				for (j in 1..levels.size) {
					un += getFormulaForLevelN(j, n, levels[j - 1])
				}

				return un
			}
		}

		/**
		 * Formula: `Un = a + (n - 1) * b`
		 *
		 * @property a The first term of the sequence
		 * @property d The common difference of the sequence
		 * @property n The number of terms in the sequence
		 */
		class ArithmeticSequence(
			val a: Int,
			val d: Int,
			val n: Int,
			private val sequenceIndexForQuestion: Int = (0..<n).random(),
		): QuestionModel.Model {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			private val sequences = generateMultiLevelArithmeticSequence(a, n, listOf(d))

			override fun toReplaceableLatex(): ReplaceableLatex {
				val builder = ReplaceableLatex.Builder()

				sequences.forEachIndexed { i, n ->
					if (i == sequenceIndexForQuestion) builder.appendReplaceableInt(
						REPLACEABLE_SEQUENCE_LATEX_ID
					) else builder.append(n)

					if (i != sequences.lastIndex) builder.append(", ")
				}

				return builder.build()
			}

			fun generateDecoyAnswer(): List<Int> {
				Timber.d("Generate decoy answer for arithmetic sequence: $a, $d, $n, $sequenceIndexForQuestion, $sequences")
				val min = sequences[sequenceIndexForQuestion - 1] + 1
				val max = sequences.getOrNull(sequenceIndexForQuestion + 1) ?: sequences[sequenceIndexForQuestion]
				val r1 = sequences[sequenceIndexForQuestion] - d / 2
				val r2 = sequences[sequenceIndexForQuestion] + d / 2
				val r3 = (min..max).randomExcludingOrNull(5, sequences[sequenceIndexForQuestion], r1, r2)
				return listOf(
					r1,
					r2,
					r3 ?: (sequences[0]..sequences[sequences.lastIndex]).randomExcluding(sequences[sequenceIndexForQuestion], r1, r2)
				)
			}
		}

		/**
		 * Formula: `Un = a * r ^ (n - 1)`
		 *
		 * @property a The first term of the sequence
		 * @property r The ratio of the sequence
		 * @property n The number of terms in the sequence
		 */
		class GeometricSequence(
			val a: Int,
			val r: Int,
			val n: Int,
			private val sequenceIndexForQuestion: Int = (0..<n).random(),
		): QuestionModel.Model {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			private val sequences = generateGeometricSequence(a, r, n)

			override fun toReplaceableLatex(): ReplaceableLatex {
				val builder = ReplaceableLatex.Builder()

				sequences.forEachIndexed { i, n ->
					if (i == sequenceIndexForQuestion) builder.appendReplaceableInt(
						REPLACEABLE_SEQUENCE_LATEX_ID
					) else builder.append(n)

					if (i != sequences.lastIndex) builder.append(", ")
				}

				return builder.build()
			}

			fun generateDecoyAnswer(): List<Int> {
				Timber.d("Generate decoy answer for geometric sequence: $a, $r, $n, $sequenceIndexForQuestion, $sequences")
				val min = sequences[sequenceIndexForQuestion - 1] + 1
				val max = sequences.getOrNull(sequenceIndexForQuestion + 1) ?: sequences[sequenceIndexForQuestion]
				val r1 = sequences[sequenceIndexForQuestion] - r / 2
				val r2 = sequences[sequenceIndexForQuestion] + r / 2
				val r3 = (min..max).randomExcludingOrNull(5, sequences[sequenceIndexForQuestion], r1, r2)
				return listOf(
					r1,
					r2,
					r3 ?: (sequences[0]..sequences[sequences.lastIndex]).randomExcluding(sequences[sequenceIndexForQuestion], r1, r2)
				)
			}
		}

		/**
		 * Formula: `Un = a + (n - 1) * b + ((n - 1) * (n - 2) * c) / 2! + ((n - 1) * (n - 2) * (n - 3) * d) / 3! + ...`
		 *
		 * @property a The first term of the sequence
		 * @property n The number of terms in the sequence
		 * @property levels The levels of the multi-level arithmetic sequence. e.g `[b, c, d, ...]`
		 *
		 * @see <a href="https://matematikaakuntansi.blogspot.com/2018/03/multi-storey-arithmetic-sequence.html">Multi-storey Arithmetic Sequence</a>
		 */
		class MultiLevelArithmeticSequence(
			val a: Int,
			val n: Int,
			private val levels: List<Int>,
			private val sequenceIndexForQuestion: Int = (0..<n).random()
		): QuestionModel.Model {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			private val sequences = generateMultiLevelArithmeticSequence(a, n, levels)

			override fun toReplaceableLatex(): ReplaceableLatex {
				val builder = ReplaceableLatex.Builder()

				sequences.forEachIndexed { i, n ->
					if (i == sequenceIndexForQuestion) builder.appendReplaceableInt(
						REPLACEABLE_SEQUENCE_LATEX_ID
					) else builder.append(n)

					if (i != sequences.lastIndex) builder.append(", ")
				}

				return builder.build()
			}

			fun generateDecoyAnswer(): List<Int> {
				Timber.d("Generate decoy answer for multi-level arithmetic sequence: $a, $levels, $n, $sequenceIndexForQuestion, $sequences")
				val min = sequences[sequenceIndexForQuestion - 1] + 1
				val max = sequences.getOrNull(sequenceIndexForQuestion + 1) ?: sequences[sequenceIndexForQuestion]
				val r1 = (min..max).randomExcluding(sequences[sequenceIndexForQuestion])
				val r2 = (min..max).randomExcluding(sequences[sequenceIndexForQuestion], r1)
				val r3 = (min..max).randomExcluding(sequences[sequenceIndexForQuestion], r1, r2)
				return listOf(r1, r2, r3)
			}
		}

		/**
		 * Formula: `Un = a + (n - 1) * b`
		 *
		 * For example:
		 * - [a] = 2
		 * - [n] = 5
		 * - [nForQuestion] = 10
		 *
		 * The generated question will be:
		 * ```
		 * 2, 7, 12, 17, 22, ...
		 *
		 * U10 = ?
		 * ```
		 *
		 * @property a The first term of the sequence
		 * @property n The number of terms in the sequence
		 * @property nForQuestion The number of terms for the question
		 */
		class FindUn(
			val a: Int,
			val d: Int,
			val n: Int,
			private val nForQuestion: Int
		): QuestionModel.Model {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			private val sequences = generateMultiLevelArithmeticSequence(a, n, listOf(d))

			override fun toReplaceableLatex(): ReplaceableLatex {
				val builder = ReplaceableLatex.Builder()

				sequences.forEach { n ->
					builder.append("$n, ")
				}

				with(builder) {
					append("...")
					append("\\\\ ")  // Latex line break (new line)
					append("a_{$nForQuestion} = ")
					appendReplaceableInt(REPLACEABLE_SEQUENCE_LATEX_ID)
				}

				return builder.build()
			}

			fun generateDecoyAnswer(): List<Int> {
				Timber.d("Generate decoy answer for find un sequence: $a, $d, $n, $nForQuestion, $sequences")
				val answer = getMultiLevelArithmeticSequence(a, nForQuestion, listOf(d))
				val min = getMultiLevelArithmeticSequence(a, nForQuestion - 1, listOf(d)) + 1
				val max = getMultiLevelArithmeticSequence(a, nForQuestion + 1, listOf(d))
				val r1 = answer - d / 2
				val r2 = answer + d / 2
				val r3 = (min..max).randomExcludingOrNull(5, answer, r1, r2)

				return listOf(
					r1,
					r2,
					r3 ?: (sequences[0]..sequences[sequences.lastIndex]).randomExcluding(answer, r1, r2)
				)
			}
		}
	}

	class TrueOrFalse: QuestionModel {
		companion object: QuestionModel.Models {
			override val models: List<String>
				get() = listOf(
					Model1.id,
					Model2.id,
					Model3.id,
				)
		}

		abstract class TrueOrFalseModel {
			protected val isTrueAnswer = Random.nextBoolean(50)
			protected val useLeftEq = Random.nextBoolean(50)

			abstract val latexStyleManager: LatexStyleManager

			abstract val supportedOperator: Set<Operator>

			abstract val numRange: IntRange

			/**
			 * Generate random equation, return the question and the answer
			 *
			 * @return `<Question, Boolean>` or null if the equation cannot be generated
			 */
			abstract fun generateRandomEquation(): Pair<String, Boolean>?

			/**
			 * Build the equation from the given left and right equation
			 */
			protected abstract fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex

			/**
			 * Append the bracket `()` if [num] < 0. If [num] is not a number, return [num]
			 */
			protected fun appendBracketForNegativeNumber(num: String): String {
				num.toIntOrNull().let {
					return if (it == null) num else if (it < 0) "(${num})" else num
				}
			}
		}

		/**
		 * a op b = c
		 *
		 * Inputs: left = [[a, op, b]], right = [[c]]
		 *
		 * @param numRangeForDivision num range when the operator is [Operator.Divide]
		 */
		class Model1(
			override val latexStyleManager: LatexStyleManager,
			override val supportedOperator: Set<Operator>,
			override val numRange: IntRange,
			private val numRangeForDivision: IntRange,
			private val numRangeForMultiplication: IntRange,
		): TrueOrFalseModel() {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			private fun parseExpression(a: Int, operator: Operator, b: Int): Int {
				return Parser(Lexer("$a ${operator.symbol} $b").tokenize()).parse().accept(CommonVisitor())
			}

			override fun generateRandomEquation(): Pair<String, Boolean> {
				val operator = supportedOperator.random()
				var a = when (operator) {
					Operator.Divide -> numRangeForDivision.random()
					Operator.Multiply -> numRangeForMultiplication.random()
					else -> numRange.random()
				}
				var b = when (operator) {
					Operator.Divide -> numRangeForDivision.random()
					Operator.Multiply -> numRangeForMultiplication.random()
					else -> numRange.random()
				}

				var c = parseExpression(a, operator, b)

				// Special case for operator == Divide
				if (operator == Operator.Divide) {
					c = a * b
					a = c.also { c = a }
				}

				if (!isTrueAnswer) {
					if (useLeftEq) {
						if (operator == Operator.Divide) {
							b = MathHelper.getAllFactors(a)
								.sorted()
								.drop(1) // all number have "1" as a factor, drop that
								.randomExcludingOrNull(5, b) ?: a
						} else {
							a = numRange.random()
							b = numRange.random()

							var left = parseExpression(a, operator, b)

							// If left result equals c, repeat until different
							while (left == c) {
								a = numRange.random()
								b = numRange.random()

								left = parseExpression(a, operator, b)
							}
						}
					} else {
						// Modify c instead of randomizing it
						val modifier = listOf(-1, 1).random() // Randomly choose whether to add or subtract
						val adjustmentFactor = (0..2).random() // Randomly choose how much to modify (0, 1, or 2)

						c += (if (modifier == 1) a else b) + adjustmentFactor * modifier

						// Ensure that c is still different enough to not be exactly equal to the correct result
						while (c == parseExpression(a, operator, b)) {
							c += modifier * adjustmentFactor // Further modify to ensure difference
						}
					}
				}

				// Handling if an incorrect answer occurs
				var newIsTrueAnswer = isTrueAnswer
				if (!isTrueAnswer && parseExpression(a, operator, b) == c) {
					newIsTrueAnswer = true
				}

				return build(
					mutableListOf(a.toString(), latexStyleManager.getLatexStyleFromOperator(operator), b.toString()),
					mutableListOf(c.toString())
				).latex to newIsTrueAnswer
			}

			override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.append("${appendBracketForNegativeNumber(leftEq[0])} ")
					.append("${leftEq[1]} ")
					.append(appendBracketForNegativeNumber(leftEq[2]))
					.append(" = ")
					.append(appendBracketForNegativeNumber(rightEq[0]))
					.build()
			}
		}

		/**
		 * a op b op c = d
		 *
		 * Inputs: left = [[a, op, b, op, c]], right = [[d]]
		 */
		class Model2(
			override val latexStyleManager: LatexStyleManager,
			override val numRange: IntRange,
			override val supportedOperator: Set<Operator>,
			private val numRangeForDivision: IntRange,
			private val numRangeForMultiplication: IntRange,
		): TrueOrFalseModel() {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			private fun parseExpression(m: Int, op1: Operator, n: Int, op2: Operator, o: Int): Int {
				return Parser(Lexer("$m ${op1.symbol} $n ${op2.symbol} $o").tokenize()).parse().accept(CommonVisitor())
			}

			override fun generateRandomEquation(): Pair<String, Boolean> {
				val operator1 = supportedOperator.random()
				val operator2 = if (operator1 == Operator.Divide) {
					supportedOperator.toMutableList()
						.apply { remove(Operator.Divide) }
						.random()
				} else supportedOperator.random()
				var a = when (operator1) {
					Operator.Divide -> numRangeForDivision.random()
					Operator.Multiply -> numRangeForMultiplication.random()
					else -> numRange.random()
				}
				var b = when {
					operator1 == Operator.Divide || operator2 == Operator.Divide -> numRangeForDivision.random()
					operator1 == Operator.Multiply || operator2 == Operator.Multiply -> numRangeForMultiplication.random()
					else -> numRange.random()
				}
				var c = when (operator2) {
					Operator.Divide -> numRangeForDivision.random()
					Operator.Multiply -> numRangeForMultiplication.random()
					else -> numRange.random()
				}

				// Pastikan pembagian menghasilkan bilangan bulat
				if (operator1 == Operator.Divide) {
					b = MathHelper.getAllFactors(a).sorted().let {
						if (it.size == 1) it[0]
						else it.drop(1).randomExcludingOrNull(5, b) ?: a
					}
				}

				if (operator2 == Operator.Divide) {
					c = MathHelper.getAllFactors(b).sorted().let {
						if (it.size == 1) it[0]
						else it.drop(1).randomExcludingOrNull(5, c) ?: b
					}
				}

				// Buat persamaan kiri
				val leftEqResult = parseExpression(a, operator1, b, operator2, c)
				var d = leftEqResult

				// Jika false, modifikasi salah satu sisi
				if (!isTrueAnswer) {
					if (useLeftEq) {
						// Acak sisi kiri (a, b, c, operator1, operator2)
						do {
							a = when (operator1) {
								Operator.Divide -> numRangeForDivision.random()
								Operator.Multiply -> numRangeForMultiplication.random()
								else -> numRange.random()
							}
							b = when {
								operator1 == Operator.Divide || operator2 == Operator.Divide -> numRangeForDivision.random()
								operator1 == Operator.Multiply || operator2 == Operator.Multiply -> numRangeForMultiplication.random()
								else -> numRange.random()
							}
							c = when (operator2) {
								Operator.Divide -> numRangeForDivision.random()
								Operator.Multiply -> numRangeForMultiplication.random()
								else -> numRange.random()
							}

							if (operator1 == Operator.Divide) {
								b = MathHelper.getAllFactors(a).sorted().let {
									if (it.size == 1) it[0]
									else it.drop(1).randomExcludingOrNull(5, b) ?: a
								}
							}

							if (operator2 == Operator.Divide) {
								c = MathHelper.getAllFactors(b).sorted().let {
									if (it.size == 1) it[0]
									else it.drop(1).randomExcludingOrNull(5, c) ?: b
								}
							}

							// Hitung ulang nilai kiri
							d = parseExpression(a, operator1, b, operator2, c)
						} while (d == leftEqResult) // Ulang jika hasilnya sama
					} else {
						// Modify d instead of randomizing it completely
						val modifier = listOf(-1, 1).random() // Randomly choose whether to add or subtract
						val adjustmentFactor = (0..2).random() // Randomly choose how much to modify (0, 1, or 2)

						// Start by calculating a value based on a, b, and c, then adjust it slightly
						d += (if (modifier == 1) listOf(a, b, c).random() else -listOf(a, b, c).random()) + adjustmentFactor * modifier

						// Ensure that d is still different enough to not be exactly equal to the correct result
						while (d == parseExpression(a, operator1, b, operator2, c)) {
							d += modifier * adjustmentFactor // Further modify to ensure difference
						}
					}
				}

				// Handling if an incorrect answer occurs
				var newIsTrueAnswer = isTrueAnswer
				if (!isTrueAnswer && parseExpression(a, operator1, b, operator2, c) == d) {
					newIsTrueAnswer = true
				}

				// Bangun persamaan dan kembalikan hasilnya
				return build(
					listOf(a.toString(), latexStyleManager.getLatexStyleFromOperator(operator1), b.toString(), latexStyleManager.getLatexStyleFromOperator(operator2), c.toString()),
					listOf(d.toString())
				).latex to newIsTrueAnswer
			}

			override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.append("${appendBracketForNegativeNumber(leftEq[0])} ")
					.append("${leftEq[1]} ")
					.append("${appendBracketForNegativeNumber(leftEq[2])} ")
					.append("${leftEq[3]} ")
					.append(appendBracketForNegativeNumber(leftEq[4]))
					.append(" = ")
					.append(appendBracketForNegativeNumber(rightEq[0]))
					.build()
			}
		}

		/**
		 * a op b = c op d
		 *
		 * Inputs: left = [[a, op, b]], right = [[c, op, d]]
		 */
		class Model3(
			override val latexStyleManager: LatexStyleManager,
			override val numRange: IntRange,
			override val supportedOperator: Set<Operator>
		): TrueOrFalseModel() {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			private fun findCAndDValue(leftEqResult: Int, operator: Operator): Pair<Int, Int>? {
				val c: Int
				val d: Int

				when (operator) {
					Operator.Plus -> {
						c = numRange.random()
						d = leftEqResult - c
					}
					Operator.Minus -> {
						c = numRange.random()
						d = c - leftEqResult
					}
					Operator.Multiply -> {
						val factors = numRange.filter { leftEqResult % it == 0 && leftEqResult / it in numRange }
						if (factors.isEmpty()) return null
						c = factors.random()
						d = leftEqResult / c
					}
					Operator.Divide -> {
						d = numRange.random()
						c = leftEqResult * d
					}
				}

				return c to d
			}

			private fun parseExpression(m: Int, operator: Operator, n: Int): Int {
				return Parser(Lexer("$m ${operator.symbol} $n").tokenize()).parse().accept(CommonVisitor())
			}

			override fun generateRandomEquation(): Pair<String, Boolean>? {
				var a = numRange.random()
				var b = numRange.random()

				val op1 = supportedOperator.random()
				val op2 = if (op1 == Operator.Divide) {
					supportedOperator.toMutableList()
						.apply { remove(Operator.Divide) }
						.random()
				} else supportedOperator.random()

				val leftEqResult = when (op1) {
					Operator.Plus -> a + b
					Operator.Minus -> a - b
					Operator.Multiply -> a * b
					Operator.Divide -> {
						a *= b
						a / b
					}
				}

				Timber.d("a: $a, b: $b, op1: $op1, op2: $op2, leftEqResult: $leftEqResult")
				Timber.d("use leftEq? $useLeftEq")

				var (c, d) = findCAndDValue(leftEqResult, op2) ?: return null

				var attempts = 4
				while (c == a || c == b) {
					val (mc, md) = findCAndDValue(leftEqResult, op2) ?: return null
					c = mc
					d = md
					attempts--

					if (attempts <= 0) break
				}

				if (!isTrueAnswer) {
					if (useLeftEq) {
						val right = parseExpression(c, op2, d)

						if (op1 == Operator.Divide) {
							b = MathHelper.getAllFactors(a)
								.sorted()
								.drop(1) // all number have "1" as a factor, drop that
								.randomExcludingOrNull(5, b) ?: a
						} else {
							a = numRange.random()
							b = numRange.random()

							var left = parseExpression(a, op1, b)

							while (left == right) {
								a = numRange.random()
								b = numRange.random()

								left = parseExpression(a, op1, b)
							}
						}
					} else {
						val left = parseExpression(a, op1, b)

						if (op2 == Operator.Divide) {
							d = MathHelper.getAllFactors(c)
								.sorted()
								.drop(1) // all number have "1" as a factor, drop that
								.randomExcludingOrNull(5, d) ?: c
						} else {
							c = numRange.random()
							d = numRange.random()

							var right = parseExpression(c, op2, d)

							while (left == right) {
								c = numRange.random()
								d = numRange.random()

								right = parseExpression(c, op2, d)
							}
						}
					}
				}

				val leftEq = mutableListOf(a.toString(), latexStyleManager.getLatexStyleFromOperator(op1), b.toString())
				val rightEq = mutableListOf(c.toString(), latexStyleManager.getLatexStyleFromOperator(op2), d.toString())

				// Handling if an incorrect answer occurs
				var newIsTrueAnswer = isTrueAnswer
				if (!isTrueAnswer && parseExpression(a, op1, b) == parseExpression(c, op2, d)) {
					newIsTrueAnswer = true
				}

				return build(leftEq, rightEq).latex to newIsTrueAnswer
			}

			override fun build(leftEq: List<String>, rightEq: List<String>): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.append("${appendBracketForNegativeNumber(leftEq[0])} ")
					.append("${leftEq[1]} ")
					.append(appendBracketForNegativeNumber(leftEq[2]))
					.append(" = ")
					.append("${appendBracketForNegativeNumber(rightEq[0])} ")
					.append("${rightEq[1]} ")
					.append(appendBracketForNegativeNumber(rightEq[2]))
					.build()
			}
		}
	}

	class ModuloArithmetic: QuestionModel {
		companion object: QuestionModel.Models {
			const val REPLACEABLE_MOD_ID_ANSWER = "mod_answer"
			override val models: List<String>
				get() = listOf(
					Model1.id
				)
		}

		/**
		 * `a mod b = ?`
		 */
		class Model1(
			val a: Int,
			val b: Int,
			val latexStyleManager: LatexStyleManager
		): QuestionModel.Model {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			fun generateModuloChoices(a: Int, b: Int): List<Int> {
				// Jawaban benar
				val correctAnswer = a % b

				// Fungsi untuk membuat jawaban salah yang mirip, tanpa loop tak terbatas
				fun generateFakeAnswer(correctAnswer: Int, b: Int): Int? {
					var fakeAnswer = correctAnswer
					var attempt = 5
					while (fakeAnswer == correctAnswer) {
						if (attempt <= 0) return null
						// Menghasilkan jawaban salah dalam rentang 0 hingga b-1 yang tidak sama dengan correctAnswer
						fakeAnswer = (correctAnswer + Random.nextInt(-2, 3)).let {
							if (it < 0) it + b else it % b
						}
						attempt--
					}
					return fakeAnswer
				}

				// Membuat 3 jawaban salah yang berbeda dari correctAnswer
				val fakeAnswers = mutableSetOf<Int>()
				while (fakeAnswers.size < 3) {
					val fakeAnswer = generateFakeAnswer(correctAnswer, b)
					if (fakeAnswer != null) fakeAnswers.add(fakeAnswer)
					else for (i in 0 until 20) { // Fallback jika tidak dapat jawaban
						if (i !in fakeAnswers && i != correctAnswer) {
							fakeAnswers.add(i)
							break
						}
					}
				}

				// Gabungkan jawaban benar dan jawaban salah, lalu acak
				val choices = mutableListOf(correctAnswer)
				choices.addAll(fakeAnswers)
				choices.shuffle()

				return choices
			}

			override fun toReplaceableLatex(): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.append(a)
					.append(" ${latexStyleManager.moduloStyle.style} ")
					.append(b)
					.append(" = ")
					.appendReplaceableInt(REPLACEABLE_MOD_ID_ANSWER)
					.build()
			}
		}
	}

	abstract class Matrix: QuestionModel {
		companion object: QuestionModel.Models {
			override val models: List<String>
				get() = listOf(
					Addition.id,
					Subtraction.id,
					Multiplication.id
				)
		}

		abstract val latexStyleManager: LatexStyleManager

		/**
		 * Get answer from given [matrix1] and [matrix2]
		 */
		abstract fun getAnswer(): List<List<Int>>

		/**
		 * Generate fake answer
		 */
		abstract fun generateFakeAnswer(
			correctAnswer: List<List<Int>>
		): List<List<Int>>

		class Addition(
			private val matrix1: List<List<Int>>,
			private val matrix2: List<List<Int>>,
			override val latexStyleManager: LatexStyleManager
		): Matrix(), QuestionModel.Model {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			override fun getAnswer(): List<List<Int>> {
				return MathHelper.sumMatrices(matrix1, matrix2)
			}

			override fun generateFakeAnswer(
				correctAnswer: List<List<Int>>
			): List<List<Int>> {
				val decoyMatrix = correctAnswer.map { it.toMutableList() }

				// Modify a few elements in the correctAnswer to create a decoy
				val randomRow = correctAnswer.indices.random()
				val randomCol = correctAnswer[randomRow].indices.random()

				// Adjust the value randomly
				val adjustment = listOf(-1, 1).random() // Either increase or decrease
				decoyMatrix[randomRow][randomCol] += adjustment

				return decoyMatrix
			}

			override fun toReplaceableLatex(): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.appendMatrix(matrix1.map { it.map { it.toString() } }, latexStyleManager.matrixStyle)
					.append(" + ")
					.appendMatrix(matrix2.map { it.map { it.toString() } }, latexStyleManager.matrixStyle)
					.build()
			}
		}

		class Subtraction(
			private val matrix1: List<List<Int>>,
			private val matrix2: List<List<Int>>,
			override val latexStyleManager: LatexStyleManager
		): Matrix(), QuestionModel.Model {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			override fun getAnswer(): List<List<Int>> {
				return MathHelper.subtractMatrices(matrix1, matrix2)
			}

			override fun generateFakeAnswer(correctAnswer: List<List<Int>>): List<List<Int>> {
				// Create a copy of the correct answer
				val fakeAnswer = correctAnswer.map { it.toMutableList() }

				// Modify some elements to generate decoy answer
				val randomRow = correctAnswer.indices.random()
				val randomCol = correctAnswer[randomRow].indices.random()

				// Adjust the value of one random element to create a fake answer
				val adjustment = listOf(-1, 1).random() // Randomly either decrease or increase
				fakeAnswer[randomRow][randomCol] += adjustment

				// Optionally, modify more than one element to make the decoy more challenging
				if (Random.nextBoolean()) {
					val anotherRow = correctAnswer.indices.random()
					val anotherCol = correctAnswer[anotherRow].indices.random()
					fakeAnswer[anotherRow][anotherCol] += listOf(-2, 2).random() // A slightly larger change
				}

				return fakeAnswer
			}

			override fun toReplaceableLatex(): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.appendMatrix(matrix1.map { it.map { it.toString() } }, latexStyleManager.matrixStyle)
					.append(" - ")
					.appendMatrix(matrix2.map { it.map { it.toString() } }, latexStyleManager.matrixStyle)
					.build()
			}
		}

		class Multiplication(
			private val matrix1: List<List<Int>>,
			private val matrix2: List<List<Int>>,
			override val latexStyleManager: LatexStyleManager
		): Matrix(), QuestionModel.Model {
			companion object: QuestionModel.Model.ID {
				override val id: String
					get() = this::class.java.name
			}

			override fun getAnswer(): List<List<Int>> {
				return MathHelper.multiplyMatrices(matrix1, matrix2)
			}

			override fun generateFakeAnswer(correctAnswer: List<List<Int>>): List<List<Int>> {
				// Create a copy of the correct answer
				val fakeAnswer = correctAnswer.map { it.toMutableList() }

				// Modify some elements to generate a decoy answer
				for (i in correctAnswer.indices) {
					for (j in correctAnswer[i].indices) {
						// Randomly decide whether to modify an element
						if (Random.nextBoolean()) {
							// Apply a slight adjustment to the element
							val adjustment = listOf(-1, 1).random() * (1 + Random.nextInt(2)) // Random small change
							fakeAnswer[i][j] += adjustment
						}
					}
				}

				return fakeAnswer
			}

			override fun toReplaceableLatex(): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.appendMatrix(matrix1.map { it.map { it.toString() } }, latexStyleManager.matrixStyle)
					.append(" ${latexStyleManager.multiplicationStyle.style} ")
					.appendMatrix(matrix2.map { it.map { it.toString() } }, latexStyleManager.matrixStyle)
					.build()
			}
		}
	}
}
