package com.mobileapp.medalert.ui

import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val timeFormat = DateTimeFormatter.ofPattern("h:mm a")

fun LocalTime.display(): String = format(timeFormat)