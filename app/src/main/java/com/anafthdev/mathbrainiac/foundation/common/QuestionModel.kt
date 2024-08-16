package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.foundation.extension.randomExcluding
import timber.log.Timber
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

	abstract class Model {
		/**
		 * Converts the model to [ReplaceableLatex].
		 */
		abstract fun toReplaceableLatex(): ReplaceableLatex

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
		): QuestionModel.Model() {
			override fun toReplaceableLatex(): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.appendFraction(numerator, denominator)
					.append(" => ")
					.appendReplaceableFraction(REPLACEABLE_FRACTION_ID_ANSWER)
					.build()
			}

			companion object: ID {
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
		): QuestionModel.Model() {
			override fun toReplaceableLatex(): ReplaceableLatex {
				return ReplaceableLatex.Builder()
					.append(whole)
					.appendFraction(numerator, denominator)
					.append(" => ")
					.appendReplaceableFraction(REPLACEABLE_FRACTION_ID_ANSWER)
					.build()
			}

			companion object: ID {
				override val id: String
					get() = this::class.java.name
			}
		}
	}

	open class BalancedEquation: QuestionModel {
		companion object: QuestionModel.Models {
			override val models: List<String>
				get() = listOf()
		}

		abstract class Template {

			protected val useLeftEq = Random.nextInt(0, 2) == 1

			protected val variablePlaceHolder: String = "?"

			abstract val supportedOperator: Set<Operator>

			abstract val numRange: IntRange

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
			 * Build the equation from given left and right equation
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
				numRange: IntRange,
				supportedOperator: Set<Operator>,
				randomizeOperator: Boolean,
				randomRange: IntRange
			): Template {
				return when (Random.nextInt(randomRange.first, randomRange.last)) {
					0 -> Template1(numRange, supportedOperator, randomizeOperator)
					1 -> Template2(numRange, supportedOperator, randomizeOperator)
					2 -> Template3(numRange, supportedOperator, randomizeOperator)
					3 -> Template4(numRange, supportedOperator, randomizeOperator)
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


					val leftEq = mutableListOf(a.toString(), operator.latexStyle, b.toString())
					val rightEq = mutableListOf(c.toString())

					val randomIndex = leftEq.indices.randomExcluding(1)
					val correctAnswer = leftEq[randomIndex]

					leftEq[randomIndex] = variablePlaceHolder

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

					val leftEq = mutableListOf("$a", op1.latexStyle, "$b", op2.latexStyle, "$c")
					val rightEq = mutableListOf(d.toString())

					val randomIndex = leftEq.indices.randomExcluding(1, 3)
					val correctAnswer = leftEq[randomIndex]

					leftEq[randomIndex] = variablePlaceHolder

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

					val leftEq = mutableListOf(a.toString(), op1.latexStyle, b.toString())
					val rightEq = mutableListOf(c.toString(), op2.latexStyle, d.toString())

					val randomIndex = if (useLeftEq) leftEq.indices.randomExcluding(1)
					else rightEq.indices.randomExcluding(1)

					val correctAnswer = if (useLeftEq) leftEq[randomIndex] else rightEq[randomIndex]

					if (useLeftEq) leftEq[randomIndex] = variablePlaceHolder
					else rightEq[randomIndex] = variablePlaceHolder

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

						// Perbaikan di sini: Penanganan setiap operator untuk memastikan hasil yang benar
						f = when (op4) {
							Operator.Plus -> leftResult - e
							Operator.Minus -> e - leftResult
							Operator.Multiply -> if (leftResult % e == 0) leftResult / e else continue
							Operator.Divide -> if (e != 0 && leftResult * e in numRange) leftResult * e else continue
						}

						if (f in numRange && (op4 == Operator.Plus || op4 == Operator.Minus || f * e == leftResult || leftResult / f == e)) break
					}

					val leftEq = mutableListOf("$a", op1.latexStyle, "$b", op3.latexStyle, "$c", op2.latexStyle, "$d")
					val rightEq = mutableListOf("$e", op4.latexStyle, "$f")

					val randomIndex = if (useLeftEq) leftEq.indices.randomExcluding(1, 3, 5)
					else rightEq.indices.randomExcluding(1)

					val correctAnswer = if (useLeftEq) leftEq[randomIndex] else rightEq[randomIndex]

					if (useLeftEq) leftEq[randomIndex] = variablePlaceHolder
					else rightEq[randomIndex] = variablePlaceHolder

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
		}

	}
}
