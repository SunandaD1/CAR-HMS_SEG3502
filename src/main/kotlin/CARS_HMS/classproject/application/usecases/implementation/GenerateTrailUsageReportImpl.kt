package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.GenerateTrailUsageReport
import CARS_HMS.classproject.application.dtos.queries.GenerateTrailUsageReportRequest
import CARS_HMS.classproject.application.dtos.responses.TrailUsageReportDto
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.domain.hikemanagement.HikeStatus
import CARS_HMS.classproject.domain.registration.RegistrationRepository
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository

class GenerateTrailUsageReportImpl(
    private val hikeRepository: HikeRepository,
    private val registrationRepository: RegistrationRepository,
    private val trailRepository: TrailRepository
) : GenerateTrailUsageReport {

    override fun generateReport(
        request: GenerateTrailUsageReportRequest
    ): TrailUsageReportDto {

        require(!request.endDate.isBefore(request.startDate)) {
            "Invalid reporting period"
        }

        val trail = requireNotNull(
            trailRepository.findById(request.trailId)
        ) {
            "Trail not found"
        }

        val hikes = hikeRepository.findAll().filter {
            val date = it.schedule.startDateTime.toLocalDate()

            it.trailId == request.trailId &&
                !date.isBefore(request.startDate) &&
                !date.isAfter(request.endDate)
        }

        val cancelledHikes = hikes.count {
            it.status == HikeStatus.CANCELLED
        }

        val totalParticipants = hikes.filter {
            it.status != HikeStatus.CANCELLED
        }.sumOf {
            registrationRepository.countConfirmed(it.hikeId)
        }

        return TrailUsageReportDto(
            trailId = trail.trailId,
            trailName = trail.name,
            startDate = request.startDate,
            endDate = request.endDate,
            totalHikes = hikes.size,
            totalParticipants = totalParticipants,
            cancelledHikes = cancelledHikes
        )
    }
}
