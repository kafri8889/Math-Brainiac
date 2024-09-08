package com.anafthdev.mathbrainiac.foundation.common

open class LatexBuilder {

	private val stringBuilder = StringBuilder()

	open fun append(vararg s: String): LatexBuilder {
		for (ss in s) stringBuilder.append(ss)
		return this
	}

	open fun append(vararg n: Int): LatexBuilder {
		for (num in n) stringBuilder.append(num)
		return this
	}

	open fun appendFraction(numerator: String, denominator: String): LatexBuilder {
		stringBuilder.append("\\frac{$numerator}{$denominator}")
		return this
	}

	open fun appendFraction(numerator: Int, denominator: Int): LatexBuilder {
		return appendFraction(numerator.toString(), denominator.toString())
	}

	open fun appendMatrix(matrix: List<List<String>>): LatexBuilder {
		stringBuilder.append("\\begin{bmatrix}")
		for (i in matrix.indices) {
			for (j in matrix[i].indices) {
				stringBuilder.append(matrix[i][j])
				if (j < matrix[i].lastIndex) stringBuilder.append(" & ")
			}
			if (i != matrix.lastIndex) stringBuilder.append("\\\\")
		}
		stringBuilder.append("\\end{bmatrix}")

		return this
	}

	override fun toString(): String {
		return stringBuilder.toString()
	}
}
