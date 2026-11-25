@file:OptIn(ExperimentalTime::class)

package com.medget.data

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

fun localDateTime(epochMillis: Long): LocalDateTime =
    Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.currentSystemDefault())

/** Whole calendar days between [epochMillis] and now (0 = today, 1 = yesterday). */
fun daysAgo(epochMillis: Long): Int {
    val then = localDateTime(epochMillis).date
    val today = localDateTime(nowMillis()).date
    return (today.toEpochDays() - then.toEpochDays()).toInt()
}
