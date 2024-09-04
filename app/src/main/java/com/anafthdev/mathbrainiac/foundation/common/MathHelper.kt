package com.anafthdev.mathbrainiac.foundation.common

import kotlin.math.abs
import kotlin.math.sqrt


object MathHelper {

	/**
	 * Fungsi untuk mencari FPB (Greatest Common Divisor)
	 */
	fun gcd(a: Int, b: Int): Int {
		var x = a
		var y = b
		while (y != 0) {
			val temp = y
			y = x % y
			x = temp
		}
		return x
	}

	fun lcm(a: Int, b: Int): Int = abs(a * b) / gcd(a, b)

	fun getAllFactors(n: Int): Set<Int> {
		val factors: MutableSet<Int> = HashSet()
		val step = if (n % 2 == 0) 1 else 2
		var i = 1
		while (i <= sqrt(n.toDouble())) {
			if (n % i == 0) {
				factors.add(i)
				factors.add(n / i)
			}
			i += step
		}
		return factors
	}

	object FractionSimplification {
		fun getNumeratorAndDenominatorFromDecimal(decimal: Double): Pair<Int, Int> {
			val precision = 1e9
			val num = (decimal * precision).toInt()
			val denom = precision.toInt()

			// Menggunakan FPB untuk menyederhanakan pecahan
			val commonDivisor = gcd(num, denom)
			val numerator = num / commonDivisor
			val denominator = denom / commonDivisor

			return Pair(numerator, denominator)
		}
	}

}
