package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class HighScore(
	val fractionSimplification: Int,
	val balancedEquations: Int,
	val sequencePatterns: Int,
	val rapidCalculations: Int,
//	val trigonometry: Int,
	val trueOrFalse: Int,
	val moduloArithmetic: Int,
	val matrix: Int
): Parcelable
