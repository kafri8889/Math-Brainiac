package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.model.HighScore
import kotlinx.coroutines.flow.Flow

interface HighScoreRepository {

	val highScore: Flow<HighScore>

	suspend fun setFractionSimplificationHighScore(score: (HighScore) -> Int)

	suspend fun setBalancedEquationsHighScore(score: (HighScore) -> Int)

	suspend fun setSequencePatternsHighScore(score: (HighScore) -> Int)

	suspend fun setRapidCalculationsHighScore(score: (HighScore) -> Int)

//	suspend fun setTrigonometryHighScore(score: (HighScore) -> Int)

	suspend fun setTrueOrFalseHighScore(score: (HighScore) -> Int)

	suspend fun setModuloArithmeticHighScore(score: (HighScore) -> Int)

	suspend fun setMatrixHighScore(score: (HighScore) -> Int)

}
