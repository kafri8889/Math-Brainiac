package com.anafthdev.mathbrainiac.foundation.common

class LatexBuilder {

	private val stringBuilder = StringBuilder()

	fun append(s: String): LatexBuilder {
		stringBuilder.append(s)
		return this
	}

	fun append(s: Int): LatexBuilder {
		stringBuilder.append(s)
		return this
	}

	fun appendFraction(numerator: String, denominator: String): LatexBuilder {
		stringBuilder.append("\\frac{$numerator}{$denominator}")
		return this
	}

	fun appendFraction(numerator: Int, denominator: Int): LatexBuilder {
		stringBuilder.append("\\frac{$numerator}{$denominator}")
		return this
	}

	override fun toString(): String {
		return stringBuilder.toString()
	}
}
