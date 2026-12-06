package com.mobileapp.medalert.data

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalTime

class Converters {
    @TypeConverter
    fun fromDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromTime(time: LocalTime?): String? = time?.toString()

    @TypeConverter
    fun toTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it) }

    @TypeConverter
    fun fromTimes(times: List<LocalTime>): String = times.joinToString(",")

    @TypeConverter
    fun toTimes(value: String): List<LocalTime> =
        if (value.isBlank()) emptyList() else value.split(",").map { LocalTime.parse(it) }
}