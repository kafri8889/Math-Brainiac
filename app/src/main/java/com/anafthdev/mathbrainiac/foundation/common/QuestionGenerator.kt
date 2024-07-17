package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.model.Question
import kotlin.random.Random

class QuestionGenerator {

	/**
	 * @param amount The amount of questions to generate
	 */
	fun generate(
        gameDifficulty: GameDifficulty,
        gameCategory: GameCategory,
        amount: Int = 10
	): List<Question> {
		val questions = mutableListOf<Question>()

		when (gameCategory) {
			GameCategory.FractionSimplification -> {
				val generator = FractionSimplificationQuestionGenerator()

				repeat(amount) {
					questions.add(
						generator.generateFractionSimplificationQuestion(
							id = it,
							gameDifficulty = gameDifficulty
						)
					)
				}
			}
			GameCategory.BalancedEquations -> {}
			GameCategory.SequencePatterns -> {}
			GameCategory.RapidCalculations -> {}
			GameCategory.TrueOrFalse -> {}
			GameCategory.Trigonometry -> {}
			GameCategory.Random -> {}
		}

		return questions
	}

}

private class FractionSimplificationQuestionGenerator {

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

		fun toLatex(): String {
			return LatexBuilder().apply {
				if (denominator == 1) append(numerator)
				else appendFraction(numerator, denominator)
			}.toString()
		}
	}

	private fun generateNumeratorAndDenominator(
		multiplier: Int,
		gameDifficulty: GameDifficulty
	): Fraction {
		val (numerator: Int, denominator: Int) = QuestionRules
			.FractionSimplificationRule
			.RandomNumeratorAndDenominatorRule()
			.getRule(gameDifficulty)

		return Fraction(numerator * multiplier, denominator * multiplier)
	}

	fun generateFractionSimplificationQuestion(
        gameDifficulty: GameDifficulty,
        id: Int = Random.nextInt()
	): Question {
		return when (val model = QuestionModels.FractionSimplificationModel.models.random()) {
			QuestionModels.FractionSimplificationModel.ProperFractionModel.id -> {
				val fractions = mutableListOf<Fraction>()
				val simplifiedFractions = mutableListOf<Fraction>()

				val multiplier: Int = QuestionRules
					.FractionSimplificationRule
					.RandomMultiplierRule()
					.getRule(gameDifficulty)

				while (fractions.size < 4) {
					val fraction = generateNumeratorAndDenominator(
						multiplier = multiplier,
						gameDifficulty = gameDifficulty
					)

					// Simplify the fraction if necessary. For example if numerator is 2 and denominator is 4,
					// then the simplified fraction is 1/2
					val gcd = MathHelper.gcd(fraction.numerator, fraction.denominator)
					val simplifiedNumerator = fraction.numerator / gcd
					val simplifiedDenominator = fraction.denominator / gcd
					val simplifiedFraction = Fraction(simplifiedNumerator, simplifiedDenominator)

					// Check if the simplified fraction is already in the list,
					// if so, skip it, otherwise add it
					if (!simplifiedFractions.contains(simplifiedFraction)) {
						fractions.add(fraction)
						simplifiedFractions.add(simplifiedFraction)
					}
				}

				// First fraction is the question and the simplifiedFraction is the correct answer
				val questionReplaceableLatex = QuestionModels.FractionSimplificationModel.ProperFractionModel(
					numerator = fractions[0].numerator * multiplier,
					denominator = fractions[0].denominator * multiplier
				).toReplaceableLatex()

				val correctAnswer = LatexBuilder()
					.appendFraction(simplifiedFractions[0].numerator, simplifiedFractions[0].denominator)
					.toString()

				Question(
					id = id,
					question = questionReplaceableLatex.latex,
					answeredQuestion = questionReplaceableLatex.replaceFraction(
						id = QuestionModels.FractionSimplificationModel.ProperFractionModel.REPLACEABLE_FRACTION_ID_ANSWER,
						numerator = simplifiedFractions[0].numerator.toString(),
						denominator = simplifiedFractions[0].denominator.toString()
					),
					correctAnswer = correctAnswer,
					answers = simplifiedFractions
						.map { it.toLatex() }
						.shuffled() // Shuffle the answers
				)
			}
			else -> throw UnsupportedOperationException("Unsupported model: $model")
		}
	}
}
