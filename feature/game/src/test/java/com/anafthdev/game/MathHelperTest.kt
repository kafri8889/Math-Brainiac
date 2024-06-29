package com.anafthdev.game

import com.anafthdev.game.common.MathHelper
import org.junit.jupiter.api.Test

class MathHelperTest {

	@Test
	fun `should success`() {
		assert(MathHelper.FractionSimplification.getNumeratorAndDenominatorFromDecimal(1.0) == Pair(1, 1))
		assert(MathHelper.FractionSimplification.getNumeratorAndDenominatorFromDecimal(0.5) == Pair(1, 2))
		assert(MathHelper.FractionSimplification.getNumeratorAndDenominatorFromDecimal(0.125) == Pair(1, 4))
		assert(MathHelper.FractionSimplification.getNumeratorAndDenominatorFromDecimal(0.0625) == Pair(1, 8))
		assert(MathHelper.FractionSimplification.getNumeratorAndDenominatorFromDecimal(0.75) == Pair(3, 4))
	}

}
