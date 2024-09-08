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

	fun sumMatrices(matrixA: List<List<Int>>, matrixB: List<List<Int>>): List<List<Int>> {
		// Cek apakah dimensi kedua matriks sama
		if (matrixA.size != matrixB.size || matrixA[0].size != matrixB[0].size) {
			throw IllegalArgumentException("Matriks harus memiliki dimensi yang sama untuk penjumlahan.")
		}

		val numRows = matrixA.size
		val numCols = matrixA[0].size
		val result = MutableList(numRows) { MutableList(numCols) { 0 } }

		for (i in 0 until numRows) {
			for (j in 0 until numCols) {
				result[i][j] = matrixA[i][j] + matrixB[i][j]
			}
		}

		return result
	}

	fun subtractMatrices(matrixA: List<List<Int>>, matrixB: List<List<Int>>): List<List<Int>> {
		// Cek apakah dimensi kedua matriks sama
		if (matrixA.size != matrixB.size || matrixA[0].size != matrixB[0].size) {
			throw IllegalArgumentException("Matriks harus memiliki dimensi yang sama untuk pengurangan.")
		}

		val numRows = matrixA.size
		val numCols = matrixA[0].size
		val result = MutableList(numRows) { MutableList(numCols) { 0 } }

		for (i in 0 until numRows) {
			for (j in 0 until numCols) {
				result[i][j] = matrixA[i][j] - matrixB[i][j]
			}
		}

		return result
	}

	fun multiplyMatrices(matrixA: List<List<Int>>, matrixB: List<List<Int>>): List<List<Int>> {
		// Cek apakah jumlah kolom di matriks A sama dengan jumlah baris di matriks B
		if (matrixA[0].size != matrixB.size) {
			throw IllegalArgumentException("Jumlah kolom di matriks A harus sama dengan jumlah baris di matriks B.")
		}

		val numRowsA = matrixA.size
		val numColsA = matrixA[0].size
		val numColsB = matrixB[0].size
		val result = MutableList(numRowsA) { MutableList(numColsB) { 0 } }

		for (i in 0 until numRowsA) {
			for (j in 0 until numColsB) {
				for (k in 0 until numColsA) {
					result[i][j] += matrixA[i][k] * matrixB[k][j]
				}
			}
		}

		return result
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
