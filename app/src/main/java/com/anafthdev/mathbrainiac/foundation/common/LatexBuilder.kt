package com.anafthdev.mathbrainiac.foundation.common

open class LatexBuilder {

	private val stringBuilder = StringBuilder()

	open fun append(s: String): LatexBuilder {
		stringBuilder.append(s)
		return this
	}

	open fun append(s: Int): LatexBuilder {
		stringBuilder.append(s)
		return this
	}

	open fun appendFraction(numerator: String, denominator: String): LatexBuilder {
		stringBuilder.append("\\frac{$numerator}{$denominator}")
		return this
	}

	open fun appendFraction(numerator: Int, denominator: Int): LatexBuilder {
		return appendFraction(numerator.toString(), denominator.toString())
	}

	override fun toString(): String {
		return stringBuilder.toString()
	}
}
