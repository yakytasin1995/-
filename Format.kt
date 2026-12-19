package com.garagepro.app.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object Format {
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    fun date(d: LocalDate): String = d.format(dateFormatter)

    fun parseDate(s: String): LocalDate? = try {
        LocalDate.parse(s.trim(), dateFormatter)
    } catch (e: Exception) {
        null
    }

    fun today(): LocalDate = LocalDate.now()

    /** @return дней до истечения срока; null если срока нет */
    fun daysUntil(date: LocalDate): Long = ChronoUnit.DAYS.between(LocalDate.now(), date)

    fun parseDouble(s: String): Double? = s.trim().replace(",", ".").toDoubleOrNull()

    fun parseInt(s: String): Int? = s.trim().replace(" ", "").toIntOrNull()
}
