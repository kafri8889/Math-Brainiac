package com.anafthdev.mathbrainiac.foundation.common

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
				return ReplaceableLatexBuilder()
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
				return ReplaceableLatexBuilder()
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
}
