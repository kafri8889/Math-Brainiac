package com.anafthdev.game.common

import com.anafthdev.common.GameDifficulty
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
		 * Gets a random number that will be used to multiply the numerator and denominator
		 */
		class RandomMultiplierRule: FractionSimplificationRule(), QuestionRule<Int> {
			override fun getRule(gameDifficulty: GameDifficulty): Int {
				return when (gameDifficulty) {
					GameDifficulty.Easy -> Random.nextInt(1, 10)
					GameDifficulty.Medium -> Random.nextInt(1, 20)
					GameDifficulty.Hard -> Random.nextInt(1, 30)
				}
			}
		}

		/**
		 * Gets a random numerator and denominator that will be used to simplify the fraction
		 */
		class RandomNumeratorAndDenominatorRule: FractionSimplificationRule(), QuestionRule<Pair<Int, Int>> {
			override fun getRule(gameDifficulty: GameDifficulty): Pair<Int, Int> {
				// 20% chance to get a same numerator and denominator
				val chance = Random.nextInt(1, 100) > 80

				val max = when (gameDifficulty) {
					GameDifficulty.Easy -> 5
					GameDifficulty.Medium -> 6
					GameDifficulty.Hard -> 7
				}

				var numerator = Random.nextInt(1, max)
				var denominator = Random.nextInt(1, max)

				// If the chance is false and the numerator and denominator are the same,
				// generate a new numerator and denominator
				if (!chance && numerator == denominator) {
					// Keep generating a new numerator and denominator until they are different
					while (numerator == denominator) {
						numerator = Random.nextInt(1, max)
						denominator = Random.nextInt(1, max)
					}
				}

				return Pair(numerator, denominator)
			}
		}
	}
}
