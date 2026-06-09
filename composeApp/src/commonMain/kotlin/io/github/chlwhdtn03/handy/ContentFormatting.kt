package io.github.chlwhdtn03.handy

import io.github.chlwhdtn03.data.Subject
import kotlin.math.round

internal fun Subject.displayTitle(): String {
    val title = name.substringBeforeLast(" (", missingDelimiterValue = name).trim()
    return title.ifBlank { name }
}

internal fun Subject.courseCode(): String? {
    val code = name.substringAfterLast("(", "").removeSuffix(")").trim()
    return code.takeIf { it.isNotBlank() && it != name }
}

internal fun String.toPlainText(): String {
    return this
        .replace("<br>", "\n", ignoreCase = true)
        .replace("<br/>", "\n", ignoreCase = true)
        .replace("<br />", "\n", ignoreCase = true)
        .replace(Regex("<[^>]+>"), " ")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace(Regex("[\\t ]+"), " ")
        .replace(Regex("\\n\\s+"), "\n")
        .trim()
}

internal fun formatTimestamp(
    raw: String,
    includeTime: Boolean,
): String {
    return runCatching {
        parseUtcIsoToKst(raw)?.format(includeTime = includeTime) ?: raw
    }.getOrElse { raw }
}

private data class KstDateTime(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
) {
    fun format(includeTime: Boolean): String {
        return buildString {
            append(year)
            append(".")
            append(month.pad2())
            append(".")
            append(day.pad2())
            if (includeTime) {
                append(" ")
                append(hour.pad2())
                append(":")
                append(minute.pad2())
            }
        }
    }
}

private fun parseUtcIsoToKst(raw: String): KstDateTime? {
    val match = Regex("""(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})""").find(raw) ?: return null

    var year = match.groupValues[1].toIntOrNull() ?: return null
    var month = match.groupValues[2].toIntOrNull() ?: return null
    var day = match.groupValues[3].toIntOrNull() ?: return null
    var hour = match.groupValues[4].toIntOrNull() ?: return null
    val minute = match.groupValues[5].toIntOrNull() ?: return null

    hour += 9
    if (hour >= 24) {
        hour -= 24
        val nextDate = nextDate(year = year, month = month, day = day)
        year = nextDate.year
        month = nextDate.month
        day = nextDate.day
    }

    return KstDateTime(
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute,
    )
}

private fun nextDate(
    year: Int,
    month: Int,
    day: Int,
): KstDateTime {
    val maxDay = daysInMonth(year = year, month = month)
    return if (day < maxDay) {
        KstDateTime(year = year, month = month, day = day + 1, hour = 0, minute = 0)
    } else if (month < 12) {
        KstDateTime(year = year, month = month + 1, day = 1, hour = 0, minute = 0)
    } else {
        KstDateTime(year = year + 1, month = 1, day = 1, hour = 0, minute = 0)
    }
}

private fun daysInMonth(
    year: Int,
    month: Int,
): Int {
    return when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }
}

private fun isLeapYear(year: Int): Boolean {
    return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0
}

internal fun formatFileSize(size: Long): String {
    val kiloBytes = size / 1024.0
    val megaBytes = kiloBytes / 1024.0

    return when {
        megaBytes >= 1.0 -> "${megaBytes.format(1)} MB"
        kiloBytes >= 1.0 -> "${kiloBytes.format(1)} KB"
        else -> "$size B"
    }
}

private fun Double.format(scale: Int): String {
    val multiplier = 10.0.pow(scale)
    val rounded = round(this * multiplier) / multiplier
    val integerPart = rounded.toLong()
    val fraction = ((rounded - integerPart) * multiplier).toLong().toString().padStart(scale, '0')
    return "$integerPart.$fraction"
}

private fun Double.pow(scale: Int): Double {
    var result = 1.0
    repeat(scale) {
        result *= this
    }
    return result
}

private fun Int.pad2(): String = toString().padStart(2, '0')
