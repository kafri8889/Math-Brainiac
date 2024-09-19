package com.anafthdev.mathbrainiac.data.datasource.local

import androidx.room.TypeConverter
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import java.time.ZoneOffset

object DatabaseTypeConverters {

    @TypeConverter
    fun gameCategoryToInt(gameCategory: GameCategory): Int {
        return gameCategory.ordinal
    }

    @TypeConverter
    fun intToGameCategory(value: Int): GameCategory {
        return GameCategory.entries[value]
    }

    @TypeConverter
    fun gameDifficultyToInt(gameDifficulty: GameDifficulty): Int {
        return gameDifficulty.ordinal
    }

    @TypeConverter
    fun intToGameDifficulty(value: Int): GameDifficulty {
        return GameDifficulty.entries[value]
    }

    @TypeConverter
    fun stringCollectionToJson(collection: List<String>): String {
        return Json.encodeToString(ListSerializer(String.serializer()), collection)
    }

    @TypeConverter
    fun jsonToStringCollection(json: String): List<String> {
        return Json.decodeFromString(ListSerializer(String.serializer()), json)
    }

    @TypeConverter
    fun localDateTimeToLong(dateTime: LocalDateTime): Long {
        return dateTime.toEpochSecond(ZoneOffset.UTC)
    }

    @TypeConverter
    fun longToLocalDateTime(value: Long): LocalDateTime {
        return LocalDateTime.ofEpochSecond(value, 0, ZoneOffset.UTC)
    }

}
