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
 * Class used to store user answer history
 *
 * @property id The unique identifier of the answer record
 * @property questionId The unique identifier of the question [Question.id]
 * @property sessionId The unique identifier of the session [Session.id]
 * @property answer The user's answer as LaTeX string, one of [Question.answers]
 * @property timeLeft The time left in the current game session
 */
@Parcelize
@Serializable
@Immutable
@Entity(
	tableName = "AnswerRecord",
	foreignKeys = [
		ForeignKey(
			entity = Session::class,
			parentColumns = ["id"],
			childColumns = ["sessionId"],
			onDelete = ForeignKey.CASCADE
		),
		ForeignKey(
			entity = Question::class,
			parentColumns = ["id"],
			childColumns = ["questionId"],
			onDelete = ForeignKey.CASCADE
		)
	]
)
data class AnswerRecord(
	@PrimaryKey val id: Int,
	@ColumnInfo(index = true) val questionId: Int,
	@ColumnInfo(index = true) val sessionId: Int,
	@ColumnInfo val answer: String,
	@ColumnInfo val timeLeft: Int
): Parcelable
