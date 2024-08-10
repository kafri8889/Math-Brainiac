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

	open class BalancedEquationsRule {

		class RandomNum(private val randomSeed: Int? = null): BalancedEquationsRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				val random = if (randomSeed == null) Random else Random(randomSeed)

				return when (gameDifficulty) {
					GameDifficulty.Easy -> random.nextInt(1, 11)
					GameDifficulty.Medium -> random.nextInt(1, 21)
					GameDifficulty.Hard -> random.nextInt(1, 31)
				}
			}
		}
	}
}
