package io.github.mcristoni.liftoff.core.database

import androidx.room.TypeConverter
import java.time.Instant

internal class Converters {
    @TypeConverter
    fun instantToEpochMillis(value: Instant): Long = value.toEpochMilli()

    @TypeConverter
    fun epochMillisToInstant(value: Long): Instant = Instant.ofEpochMilli(value)

    // Author names never contain a line break, so a newline-separated column is enough
    // and avoids pulling a JSON parser into the database layer.
    @TypeConverter
    fun stringListToText(value: List<String>): String = value.joinToString(separator = "\n")

    @TypeConverter
    fun textToStringList(value: String): List<String> = if (value.isEmpty()) emptyList() else value.split("\n")
}
