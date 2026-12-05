package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.CreateHike
import CARS_HMS.classproject.application.dtos.queries.CreateHikeRequest
import CARS_HMS.classproject.application.dtos.responses.HikeDto
import CARS_HMS.classproject.application.services.*
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.trailmanagement.*
import java.time.LocalDateTime

class CreateHikeImpl(
    private val hikeRepository: HikeRepository,
    private val hikeFactory: HikeFactory,
    private val trailRepository: TrailRepository,
    private val hikerRepository: HikerRepository,
    private val trailService: TrailDataService,
    private val eventPublisher: DomainEventPublisher
) : CreateHike {

    override fun createHike(
        request: CreateHikeRequest
    ): HikeDto {

        require(request.organizerId.isNotBlank()) {
            "Organizer must be authenticated"
        }

        val organizer =
            hikerRepository.findById(request.organizerId)
                ?: throw IllegalArgumentException("Organizer not found")

        val certification = organizer.certification
            ?: throw IllegalArgumentException("Certification required")

        val hikeDate = request.startDateTime.toLocalDate()

        require(
            !hikeDate.isBefore(certification.issueDate) &&
            !hikeDate.isAfter(certification.expiryDate)
        ) {
            "Certification is not valid on the hike date"
        }

        val trail = try {
            trailService.findTrail(request.trailId)
        } catch (e: IllegalStateException) {
            trailRepository.findById(request.trailId)
        } ?: throw IllegalArgumentException("Trail not found")

        require(trail.hikingAllowed) {
            "Trail does not permit hiking"
        }

        require(trail.isOpenOn(hikeDate)) {
            "Trail is outside its opening season"
        }

        require(
            certification.organizerLevel.ordinal >=
                trail.difficulty.ordinal
        ) {
            "Organizer level is insufficient"
        }

        require(
            !request.registrationDeadline.isBefore(
                request.startDateTime.minusDays(14)
            )
        ) {
            "Registration deadline is more than 14 days before the hike"
        }

        require(
            request.registrationDeadline.isBefore(
                request.startDateTime
            )
        ) {
            "Registration deadline must be before the hike"
        }

        require(
            request.registrationDeadline.isAfter(LocalDateTime.now())
        ) {
            "Registration deadline must be in the future"
        }

        require(request.title.isNotBlank())
        require(request.capacity > 0)
        require(request.durationMinutes > 0)

        val schedule = HikeSchedule(
            request.startDateTime,
            request.durationMinutes,
            request.registrationDeadline
        )

        val hike = hikeFactory.create(
            organizerId = request.organizerId,
            trailId = request.trailId,
            title = request.title,
            description = request.description,
            capacity = request.capacity,
            schedule = schedule
        )

        hikeRepository.save(hike)

        eventPublisher.publish(
            HikeCreated(
                hike.hikeId,
                hike.organizerId
            )
        )

        return HikeDto(
            hikeId = hike.hikeId,
            title = hike.title,
            trailId = hike.trailId,
            startDateTime = hike.schedule.startDateTime,
            registrationDeadline = hike.schedule.registrationDeadline,
            capacity = hike.capacity,
            confirmedCount = 0,
            status = hike.status.name,
            difficulty = trail.difficulty.name,
            organizerId = hike.organizerId
        )
    }
}