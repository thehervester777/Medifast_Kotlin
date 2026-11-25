package com.medget.ui

import androidx.compose.runtime.Composable
import com.medget.data.OrderStatus
import com.medget.data.daysAgo
import com.medget.data.localDateTime
import com.medget.resources.Res
import com.medget.resources.status_cancelled
import com.medget.resources.status_confirmed
import com.medget.resources.status_delivered
import com.medget.resources.status_packed
import com.medget.resources.status_pending
import com.medget.resources.status_shipped
import com.medget.resources.today
import com.medget.resources.yesterday
import org.jetbrains.compose.resources.stringResource

private val Months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

fun shortDate(epochMillis: Long): String {
    val d = localDateTime(epochMillis).date
    return "${d.day} ${Months[d.month.ordinal]}"
}

fun clockTime(epochMillis: Long): String {
    val t = localDateTime(epochMillis)
    val h = t.hour % 12
    return "${if (h == 0) 12 else h}:${t.minute.toString().padStart(2, '0')} ${if (t.hour < 12) "AM" else "PM"}"
}

/** "today", "yesterday" or "12 Oct". */
@Composable
fun dayLabel(epochMillis: Long): String = when (daysAgo(epochMillis)) {
    0 -> stringResource(Res.string.today)
    1 -> stringResource(Res.string.yesterday)
    else -> shortDate(epochMillis)
}

/** Notification time: clock time today, otherwise the day. */
@Composable
fun noticeTime(epochMillis: Long): String = when (daysAgo(epochMillis)) {
    0 -> clockTime(epochMillis)
    1 -> stringResource(Res.string.yesterday).replaceFirstChar { it.uppercase() }
    else -> shortDate(epochMillis)
}

@Composable
fun statusLabel(status: OrderStatus): String = stringResource(
    when (status) {
        OrderStatus.Pending -> Res.string.status_pending
        OrderStatus.Confirmed -> Res.string.status_confirmed
        OrderStatus.Packed -> Res.string.status_packed
        OrderStatus.Shipped -> Res.string.status_shipped
        OrderStatus.Delivered -> Res.string.status_delivered
        OrderStatus.Cancelled -> Res.string.status_cancelled
    },
)
