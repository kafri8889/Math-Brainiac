package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.repository.HighScoreRepository
import com.anafthdev.mathbrainiac.model.HighScore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HighScoreRepositoryImpl @Inject constructor(
	private val mbPreferenceDataSource: MbPreferenceDataSource
): HighScoreRepository {

	override val highScore: Flow<HighScore>
		get() = mbPreferenceDataSource.highScore.map {
			HighScore(
				fractionSimplification = it.fractionSimplification,
				balancedEquations = it.balancedEquations,
				sequencePatterns = it.sequencePatterns,
				rapidCalculations = it.rapidCalculations,
				trigonometry = it.trigonometry
			)
		}

	override suspend fun setFractionSimplificationHighScore(score: Int) {
		mbPreferenceDataSource.setFractionSimplificationHighScore(score)
	}

	override suspend fun setBalancedEquationsHighScore(score: Int) {
		mbPreferenceDataSource.setBalancedEquationsHighScore(score)
	}

	override suspend fun setSequencePatternsHighScore(score: Int) {
		mbPreferenceDataSource.setSequencePatternsHighScore(score)
	}

	override suspend fun setRapidCalculationsHighScore(score: Int) {
		mbPreferenceDataSource.setRapidCalculationsHighScore(score)
	}

	override suspend fun setTrigonometryHighScore(score: Int) {
		mbPreferenceDataSource.setTrigonometryHighScore(score)
	}
}
