package com.cococopi.mchost.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun formatClock(ms: Long): String {
    val total = (ms.coerceAtLeast(0)) / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return String.format(Locale.US, "%d:%02d:%02d", h, m, s)
}

fun formatDuration(ms: Long): String {
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    return when {
        h > 0 -> if (m > 0) "${h}h ${m}m" else "${h}h"
        m > 0 -> "${m} min"
        else -> "${total}s"
    }
}

fun compactNumber(n: Int): String = when {
    n >= 1_000_000 -> String.format(Locale.US, "%.1fM", n / 1_000_000.0)
    n >= 1_000 -> String.format(Locale.US, "%.1fk", n / 1_000.0)
    else -> n.toString()
}

fun formatDate(ms: Long): String =
    SimpleDateFormat("d MMM, HH:mm", Locale.US).format(Date(ms))

fun formatDateShort(ms: Long): String =
    SimpleDateFormat("d MMM", Locale.US).format(Date(ms))

fun fakeLanAddress(seed: Long): String {
    val n = abs(seed)
    return "192.168.1.${(n % 200 + 20)}"
}
