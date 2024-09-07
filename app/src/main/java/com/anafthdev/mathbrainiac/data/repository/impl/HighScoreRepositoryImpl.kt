package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.datastore.ProtoHighScore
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
//				trigonometry = it.trigonometry,
				trueOrFalse = it.trueOrFalse,
				moduloArithmetic = it.moduloArithmetic,
				matrix = it.matrix
			)
		}

	override suspend fun setFractionSimplificationHighScore(score: (HighScore) -> Int) {
		mbPreferenceDataSource.setFractionSimplificationHighScore { score(it.toHighScore()) }
	}

	override suspend fun setBalancedEquationsHighScore(score: (HighScore) -> Int) {
		mbPreferenceDataSource.setBalancedEquationsHighScore { score(it.toHighScore()) }
	}

	override suspend fun setSequencePatternsHighScore(score: (HighScore) -> Int) {
		mbPreferenceDataSource.setSequencePatternsHighScore { score(it.toHighScore()) }
	}

	override suspend fun setRapidCalculationsHighScore(score: (HighScore) -> Int) {
		mbPreferenceDataSource.setRapidCalculationsHighScore { score(it.toHighScore()) }
	}

//	override suspend fun setTrigonometryHighScore(score: (HighScore) -> Int) {
//		mbPreferenceDataSource.setTrigonometryHighScore { score(it.toHighScore()) }
//	}

	override suspend fun setTrueOrFalseHighScore(score: (HighScore) -> Int) {
		mbPreferenceDataSource.setTrueOrFalseHighScore { score(it.toHighScore()) }
	}

	override suspend fun setModuloArithmeticHighScore(score: (HighScore) -> Int) {
		mbPreferenceDataSource.setModuloArithmeticHighScore { score(it.toHighScore()) }
	}

	override suspend fun setMatrixHighScore(score: (HighScore) -> Int) {
		mbPreferenceDataSource.setMatrixHighScore { score(it.toHighScore()) }
	}
}

private fun ProtoHighScore.toHighScore() = HighScore(
	fractionSimplification = fractionSimplification,
	balancedEquations = balancedEquations,
	sequencePatterns = sequencePatterns,
	rapidCalculations = rapidCalculations,
//	trigonometry = trigonometry,
	trueOrFalse = trueOrFalse,
	moduloArithmetic = moduloArithmetic,
	matrix = matrix
)
