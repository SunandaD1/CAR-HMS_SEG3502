package CARS_HMS.classproject.application.dtos.queries

import java.time.LocalDate

data class GenerateTrailUsageReportRequest(
    val trailId: String,
    val startDate: LocalDate,
    val endDate: LocalDate
)
