package com.group8.campusspace.ui.common

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val instantFormatter = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault())

fun LocalTime.formatHm(): String = format(timeFormatter)

fun Instant.formatHm(): String = instantFormatter.format(this)
