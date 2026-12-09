package CARS_HMS.classproject.application.dtos.responses

import java.time.LocalDate

data class TrailUsageReportDto(
    val trailId: String,
    val trailName: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val totalHikes: Int,
    val totalParticipants: Int,
    val cancelledHikes: Int
)
