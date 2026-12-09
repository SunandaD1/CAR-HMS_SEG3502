package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.application.usecases.GenerateTrailUsageReport
import CARS_HMS.classproject.application.dtos.queries.GenerateTrailUsageReportRequest
import CARS_HMS.classproject.application.dtos.responses.TrailUsageReportDto
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.format.annotation.DateTimeFormat
import java.time.LocalDate

@RestController
@RequestMapping("/api/admin/reports")
class TrailReportController(
    private val generateTrailUsageReport: GenerateTrailUsageReport
) {

    @GetMapping("/trail-usage")
    fun generateReport(
        @RequestParam trailId: String,
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        startDate: LocalDate,
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        endDate: LocalDate
    ): TrailUsageReportDto {

        return generateTrailUsageReport.generateReport(
            GenerateTrailUsageReportRequest(
                trailId,
                startDate,
                endDate
            )
        )
    }
}
