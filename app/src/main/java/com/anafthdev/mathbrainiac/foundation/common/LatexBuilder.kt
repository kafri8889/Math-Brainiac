package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.data.MatrixStyle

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

	open fun appendMatrix(matrix: List<List<String>>, style: MatrixStyle = MatrixStyle.Rect): LatexBuilder {
		stringBuilder.append("\\begin{${style.matrixCode}}")
		for (i in matrix.indices) {
			for (j in matrix[i].indices) {
				stringBuilder.append(matrix[i][j])
				if (j < matrix[i].lastIndex) stringBuilder.append(" & ")
			}
			if (i != matrix.lastIndex) stringBuilder.append("\\\\")
		}
		stringBuilder.append("\\end{${style.matrixCode}}")

		return this
	}

	override fun toString(): String {
		return stringBuilder.toString()
	}
}
