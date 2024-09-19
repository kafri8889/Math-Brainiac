package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * @property id The question id
 * @property question The question as LaTeX string
 * @property index The index of question in the session
 * @property correctAnswer The correct answer as LaTeX string
 * @property answers The list of answers as LaTeX string, include the correct answer.
 */
@Parcelize
@Immutable
@Serializable
@Entity(
	tableName = "Question",
	foreignKeys = [
		ForeignKey(
			entity = Session::class,
			parentColumns = ["id"],
			childColumns = ["sessionId"],
			onDelete = ForeignKey.CASCADE
		)
	]
)
data class Question(
	@PrimaryKey val id: Int,
	@ColumnInfo(index = true) val sessionId: Int,
	@ColumnInfo val correctAnswer: String,
	@ColumnInfo val question: String,
	@ColumnInfo val index: Int,
	@ColumnInfo val answers: List<String>
): Parcelable
