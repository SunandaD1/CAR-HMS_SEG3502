package CARS_HMS.classproject.domain.hikemanagement

import java.time.LocalDateTime

data class HikeSchedule(
    val startDateTime: LocalDateTime,
    val durationMinutes: Int,
    val registrationDeadline: LocalDateTime
)