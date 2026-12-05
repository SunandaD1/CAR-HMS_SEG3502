package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.BrowseHikes
import CARS_HMS.classproject.application.dtos.queries.BrowseHikesRequest
import CARS_HMS.classproject.application.dtos.responses.HikeDto
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.domain.trailmanagement.*
import java.time.LocalDateTime

class BrowseHikesImpl(
    private val repository: HikeRepository,
    private val registrationRepository: RegistrationRepository,
    private val trailRepository: TrailRepository,
    private val hikerRepository: HikerRepository
) : BrowseHikes {

    override fun browseHikes(
        request: BrowseHikesRequest
    ): List<HikeDto> {

        val hiker = request.requesterId?.let {
            hikerRepository.findById(it)
        }

        return repository.findAll()

            .filter {
                it.status == HikeStatus.OPEN ||
                it.status == HikeStatus.FULL
            }

            .filter {
                it.schedule.registrationDeadline
                    .isAfter(LocalDateTime.now())
            }

            .mapNotNull { hike ->

                val trail = trailRepository.findById(hike.trailId)
                    ?: return@mapNotNull null

                val difficulty = when (trail.difficulty) {
                    TrailDifficulty.BEGINNER -> "EASY"
                    TrailDifficulty.INTERMEDIATE -> "MODERATE"
                    TrailDifficulty.ADVANCED -> "DIFFICULT"
                    TrailDifficulty.EXPERT -> "EXPERT"
                }

                if (
                    request.trailName != null &&
                    !trail.name.contains(
                        request.trailName,
                        ignoreCase = true
                    )
                ) {
                    return@mapNotNull null
                }

                if (
                    request.date != null &&
                    hike.schedule.startDateTime.toLocalDate() != request.date
                ) {
                    return@mapNotNull null
                }

                if (
                    request.difficulty != null &&
                    !difficulty.equals(
                        request.difficulty,
                        ignoreCase = true
                    ) &&
                    !trail.difficulty.name.equals(
                        request.difficulty,
                        ignoreCase = true
                    )
                ) {
                    return@mapNotNull null
                }

                val confirmedCount =
                    registrationRepository.countConfirmed(hike.hikeId)

                val matchesSkillLevel =
                    hiker != null &&
                    trail.difficulty.ordinal == hiker.skillLevel.ordinal

                HikeDto(
                    hikeId = hike.hikeId,
                    title = hike.title,
                    trailId = hike.trailId,
                    startDateTime = hike.schedule.startDateTime,
                    registrationDeadline = hike.schedule.registrationDeadline,
                    capacity = hike.capacity,
                    confirmedCount = confirmedCount,
                    status = hike.status.name,
                    difficulty = difficulty,
                    organizerId = hike.organizerId,
                    matchesSkillLevel = matchesSkillLevel
                )
            }

            .sortedBy { it.startDateTime }
    }
}