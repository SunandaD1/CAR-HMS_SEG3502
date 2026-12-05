package CARS_HMS.classproject.domain.trailmanagement

import java.time.LocalDate
import java.time.MonthDay

data class OpeningSeason(
    val openingDate: MonthDay,
    val closingDate: MonthDay
) {
    fun contains(date: LocalDate): Boolean {
        val day = MonthDay.from(date)

        return if (openingDate <= closingDate) {
            day >= openingDate && day <= closingDate
        } else {
            day >= openingDate || day <= closingDate
        }
    }
}