package com.example.ucp2_0027.ui.components

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val indonesianLocale: Locale = Locale.forLanguageTag("id-ID")
private val rupiahNumberFormat: NumberFormat = NumberFormat.getIntegerInstance(indonesianLocale)
private val displayDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy", indonesianLocale)

fun formatRupiah(amount: Int): String {
    return "Rp ${rupiahNumberFormat.format(amount)}"
}

fun formatDisplayDate(dateString: String?): String {
    if (dateString.isNullOrBlank()) return "-"
    return try {
        val parsed = LocalDate.parse(dateString.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
        parsed.format(displayDateFormatter)
    } catch (_: Exception) {
        dateString
    }
}

fun millisToIsoDate(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .format(DateTimeFormatter.ISO_LOCAL_DATE)
}

fun isoDateToMillis(dateString: String?): Long? {
    if (dateString.isNullOrBlank()) return null
    return try {
        LocalDate.parse(dateString.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    } catch (_: Exception) {
        null
    }
}
