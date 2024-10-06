package com.anafthdev.mathbrainiac.common.question_model

import com.anafthdev.mathbrainiac.foundation.common.LatexBuilder
import com.anafthdev.mathbrainiac.foundation.common.QuestionModels
import org.junit.jupiter.api.Test

class FractionSimplificationQuestionModelTest {

    @Test
    fun `proper fraction model`() {
        val numeratorsAndDenominators = listOf(
            1 to 2,
            4 to 6,
            5 to 10,
            8 to 1,
            20 to 2
        )

        for ((n, d) in numeratorsAndDenominators) {
            val model = QuestionModels.FractionSimplification.ProperFractionModel(n, d)
            val modelLatex = model.toReplaceableLatex().latex
            val actualLatex = LatexBuilder()
                .appendFraction(n, d)
                .append(" \\to ")
                .appendFraction("?", "?")
                .toString()

            assert(modelLatex == actualLatex) {
                "Expected: $actualLatex, Actual: $modelLatex"
            }
        }
    }

}
