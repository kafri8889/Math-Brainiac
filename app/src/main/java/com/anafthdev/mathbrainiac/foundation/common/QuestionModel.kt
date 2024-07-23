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

	open class FractionSimplificationModel: QuestionModel {

		companion object: QuestionModel.Models {
			override val models: List<String>
				get() = listOf(
					ProperFractionModel.id
				)
		}

		/**
		 * Example:
		 *
		 * `\frac{d}{d}`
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

				const val REPLACEABLE_FRACTION_ID_ANSWER = "fs_answer"
			}
		}
	}
}
