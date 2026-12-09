package CARS_HMS.classproject.application.usecases

import CARS_HMS.classproject.application.dtos.queries.GenerateTrailUsageReportRequest
import CARS_HMS.classproject.application.dtos.responses.TrailUsageReportDto

interface GenerateTrailUsageReport {

    fun generateReport(
        request: GenerateTrailUsageReportRequest
    ): TrailUsageReportDto
}
