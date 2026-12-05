package CARS_HMS.classproject.domain.communication

import java.time.LocalDate
import java.time.LocalTime

data class ReminderMessage(
    val recipientEmail: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val trailName: String,
    val startingPoint: String,
    val weatherWarning: String? = null
)
