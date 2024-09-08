package com.anafthdev.mathbrainiac.foundation.common

import kotlin.random.Random

/**
 * Here we define the rules for generating questions.
 */
interface QuestionRule<T> {

	fun getRule(gameDifficulty: GameDifficulty): T

}

object QuestionRules {

	open class FractionSimplificationRule {

		/**
		 * Gets a random numerator and denominator that will be used to simplify the fraction
		 */
		class RandomNumeratorAndDenominatorRule(private val randomSeed: Int? = null): FractionSimplificationRule(), QuestionRule<Pair<Int, Int>> {

			/**
			 * @return A pair of numerator and denominator
			 */
			override fun getRule(gameDifficulty: GameDifficulty): Pair<Int, Int> {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				// 20% chance to get a same numerator and denominator
				val sameNumeratorAndDenominatorChance = random.nextInt(1, 100) > 80

				// 10% chance to get unsimplified fraction
				val unsimplifiedChance = random.nextInt(1, 100) > 90

				val numeratorRange = when (gameDifficulty) {
					GameDifficulty.Easy -> 1..48
					GameDifficulty.Medium -> 1..72
					GameDifficulty.Hard -> 1..144
				}

				val denominatorRange = when (gameDifficulty) {
					GameDifficulty.Easy -> 2..64
					GameDifficulty.Medium -> 2..96
					GameDifficulty.Hard -> 2..162
				}

				var numerator = random.nextInt(numeratorRange.first, numeratorRange.last)
				var denominator = random.nextInt(denominatorRange.first, denominatorRange.last)

				// If the chance is false, generate a fraction that can be simplified
				if (!unsimplifiedChance) {
					var maxTry = 5

					do {
						numerator = random.nextInt(numeratorRange.first, numeratorRange.last)
						denominator = random.nextInt(denominatorRange.first, denominatorRange.last)
						maxTry--

						if (maxTry == 0) break
					} while (MathHelper.gcd(numerator, denominator) == 1)  // Ensure that the fraction can be simplified
				}

				// If the chance is false and the numerator and denominator are the same,
				// generate a new numerator and denominator
				if (!sameNumeratorAndDenominatorChance && numerator == denominator) {
					// Keep generating a new numerator and denominator until they are different
					while (numerator == denominator) {
						numerator = random.nextInt(numeratorRange.first, numeratorRange.last)
						denominator = random.nextInt(denominatorRange.first, denominatorRange.last)
					}
				}

				return Pair(numerator, denominator)
			}
		}
	}

	open class SequencePatternRule {

		/**
		 * Randomize `a` value based on the game difficulty.
		 *
		 * `a` is the first term of the sequence. in `Un = a + (n - 1) * d` or `Un = a * r^(n - 1)` formula
		 *
		 * @property forArithmeticSequence If true, the sequence will be arithmetic, otherwise it will be geometric
		 * @property randomSeed If not null, the random seed will be used to generate the sequence
		 */
		class RandomA(
			private val forArithmeticSequence: Boolean = true,
			private val randomSeed: Int? = null
		): SequencePatternRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> if (forArithmeticSequence) random.nextInt(1, 9) else random.nextInt(1, 6)
					GameDifficulty.Medium -> if (forArithmeticSequence) random.nextInt(3, 16) else random.nextInt(2, 11)
					GameDifficulty.Hard -> if (forArithmeticSequence) random.nextInt(5, 21) else random.nextInt(3, 16)
				}
			}
		}

		/**
		 * Randomize `d` value based on the game difficulty.
		 *
		 * `d` is the common difference of the sequence. in `Un = a + (n - 1) * d` formula
		 *
		 * @property randomSeed If not null, the random seed will be used to generate the sequence
		 */
		class RandomD(
			private val randomSeed: Int? = null
		): SequencePatternRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> random.nextInt(2, 6)
					GameDifficulty.Medium -> random.nextInt(3, 11)
					GameDifficulty.Hard -> random.nextInt(6, 21)
				}
			}
		}

		/**
		 * Randomize `r` value based on the game difficulty.
		 *
		 * `r` is the ratio of the sequence. in `Un = a * r^(n - 1)` formula
		 *
		 * @property randomSeed If not null, the random seed will be used to generate the sequence
		 */
		class RandomR(
			private val randomSeed: Int? = null
		): SequencePatternRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> random.nextInt(2, 5)
					GameDifficulty.Medium -> random.nextInt(2, 6)
					GameDifficulty.Hard -> random.nextInt(2, 7)
				}
			}
		}

		/**
		 * Randomize `n` value based on the game difficulty.
		 *
		 * `n` is the number of terms in the sequence.
		 *
		 * @property randomSeed If not null, the random seed will be used to generate the sequence
		 */
		class RandomN(
			private val forArithmeticSequence: Boolean,
			private val randomSeed: Int? = null
		): SequencePatternRule(), QuestionRule<Int> {
			companion object {
				const val MIN_ARITHMETIC_N = 7
				const val MIN_GEOMETRIC_N = 4
			}

			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> if (forArithmeticSequence) random.nextInt(MIN_ARITHMETIC_N, 12) else random.nextInt(
						MIN_GEOMETRIC_N, 7)
					GameDifficulty.Medium -> if (forArithmeticSequence) random.nextInt(MIN_ARITHMETIC_N, 12) else random.nextInt(
						MIN_GEOMETRIC_N, 7)
					GameDifficulty.Hard -> if (forArithmeticSequence) random.nextInt(MIN_ARITHMETIC_N, 12) else random.nextInt(
						MIN_GEOMETRIC_N, 7)
				}
			}
		}

		/**
		 * Randomize `n` value based on the game difficulty.
		 *
		 * `n` is the number of terms in the sequence.
		 *
		 * @property randomSeed If not null, the random seed will be used to generate the sequence
		 */
		class RandomNForQuestion(
			private val randomSeed: Int? = null
		): SequencePatternRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> random.nextInt(10, 20)
					GameDifficulty.Medium -> random.nextInt(12, 25)
					GameDifficulty.Hard -> random.nextInt(15, 30)
				}
			}
		}

		/**
		 * Randomize sequence pattern level value based on the game difficulty.
		 *
		 * `level` is the level in multi-level sequence pattern
		 *
		 * @property randomSeed If not null, the random seed will be used to generate the sequence
		 */
		class RandomLevels(
			private val levelSize: Int = 2,
			private val randomSeed: Int? = null
		): SequencePatternRule(), QuestionRule<List<Int>> {
			override fun getRule(gameDifficulty: GameDifficulty): List<Int> {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> buildList { repeat(levelSize) { add(random.nextInt(1, 4)) } }
					GameDifficulty.Medium -> buildList { repeat(levelSize) { add(random.nextInt(2, 6)) } }
					GameDifficulty.Hard -> buildList { repeat(levelSize) { add(random.nextInt(3, 11)) } }
				}
			}
		}
	}

	open class ModuloArithmeticRule {

		class RandomValue(
			private val randomSeed: Int? = null
		): ModuloArithmeticRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> random.nextInt(1, 21)
					GameDifficulty.Medium -> random.nextInt(2, 31)
					GameDifficulty.Hard -> random.nextInt(2, 51)
				}
			}
		}

		class RandomValueFromN(
			private val n: Int,
			private val randomSeed: Int? = null
		): ModuloArithmeticRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return try {
					when (gameDifficulty) {
						GameDifficulty.Easy -> random.nextInt(n, 21)
						GameDifficulty.Medium -> random.nextInt(n, 31)
						GameDifficulty.Hard -> random.nextInt(n, 51)
					}
				} catch (e: IllegalArgumentException) { n }
			}
		}
	}

	open class MatrixRule {

		class RandomElement(
			private val randomSeed: Int? = null
		): MatrixRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> random.nextInt(1, 10)
					GameDifficulty.Medium -> random.nextInt(1, 16)
					GameDifficulty.Hard -> random.nextInt(1, 21)
				}
			}
		}

		class RandomElementForMultiplication(
			private val randomSeed: Int? = null
		): MatrixRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> random.nextInt(1, 6)
					GameDifficulty.Medium -> random.nextInt(1, 11)
					GameDifficulty.Hard -> random.nextInt(1, 16)
				}
			}
		}

		class RandomSize(
			private val shouldSizeBeEquals: Boolean,
			private val randomSeed: Int? = null
		): MatrixRule(), QuestionRule<Pair<Int, Int>> {
			override fun getRule(gameDifficulty: GameDifficulty): Pair<Int, Int> {
				val random = if (randomSeed == null) Random else Random(randomSeed)
				val m = when (gameDifficulty) {
					GameDifficulty.Easy -> random.nextInt(2, 4)
					GameDifficulty.Medium -> random.nextInt(2, 4)
					GameDifficulty.Hard -> random.nextInt( 2, 4)
				}

				val n = if (shouldSizeBeEquals) m else {
					when (gameDifficulty) {
						GameDifficulty.Easy -> random.nextInt(2, 4)
						GameDifficulty.Medium -> random.nextInt(2, 4)
						GameDifficulty.Hard -> random.nextInt( 2, 4)
					}
				}

				return m to n
			}
		}

	}
}
