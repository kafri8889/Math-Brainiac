package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.parcelize.Parcelize
import java.time.LocalDateTime

/**
 * Class used to store user game session, you can access question and answer record by using session [id]
 *
 * @property id The unique identifier of the session
 * @property score The score gained by the player.
 * @property xp The XP gained by the player.
 * @property gameCategory The category of the game
 * @property gameDifficulty The difficulty level of the game
 * @property maxTime The maximum time allowed in the current game session in second.
 * @property isEndlessMode `true` if the game mode is endless
 * @property createdAt The date and time when the session is created
 */
@Parcelize
@Immutable
@Entity(tableName = "Session")
data class Session(
    @PrimaryKey val id: Int,
    @ColumnInfo val score: Int,
    @ColumnInfo val xp: Int,
    @ColumnInfo val gameCategory: GameCategory,
    @ColumnInfo val gameDifficulty: GameDifficulty,
    @ColumnInfo val maxTime: Int,
    @ColumnInfo val isEndlessMode: Boolean,
    @ColumnInfo val createdAt: LocalDateTime,

    @Ignore val questions: ImmutableList<Question> = persistentListOf(),
    @Ignore val answerRecords: ImmutableList<AnswerRecord> = persistentListOf()
): Parcelable {
    constructor(
        id: Int,
        score: Int,
        xp: Int,
        gameCategory: GameCategory,
        gameDifficulty: GameDifficulty,
        maxTime: Int,
        isEndlessMode: Boolean,
        createdAt: LocalDateTime
    ): this(id, score, xp, gameCategory, gameDifficulty, maxTime, isEndlessMode, createdAt, persistentListOf(), persistentListOf())
}
