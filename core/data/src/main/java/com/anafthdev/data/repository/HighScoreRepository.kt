package com.anafthdev.data.repository

import com.anafthdev.model.HighScore
import kotlinx.coroutines.flow.Flow

interface HighScoreRepository {

	val highScore: Flow<HighScore>

	suspend fun setFractionSimplificationHighScore(score: Int)

	suspend fun setBalancedEquationsHighScore(score: Int)

	suspend fun setSequencePatternsHighScore(score: Int)

	suspend fun setRapidCalculationsHighScore(score: Int)

	suspend fun setTrigonometryHighScore(score: Int)

}
