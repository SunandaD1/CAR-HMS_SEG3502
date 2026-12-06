package CARS_HMS.classproject.infrastructure.persistence.adapters

import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.infrastructure.persistence.entities.HikeEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaHikeRepository
import org.springframework.stereotype.Repository

@Repository
class HikeRepositoryAdapter(
    private val repository: JpaHikeRepository
) : HikeRepository {

    override fun findAll(): List<Hike> {
        return repository.findAll().map { toDomain(it) }
    }

    override fun findById(hikeId: String): Hike? {
        return repository.findById(hikeId)
            .map { toDomain(it) }
            .orElse(null)
    }

    override fun save(hike: Hike) {
        repository.save(toEntity(hike))
    }

    private fun toDomain(entity: HikeEntity): Hike {
        val hike = Hike(
            hikeId = entity.hikeId,
            organizerId = entity.organizerId,
            trailId = entity.trailId,
            title = entity.title,
            description = entity.description,
            capacity = entity.capacity,
            schedule = HikeSchedule(
                startDateTime = entity.startDateTime,
                durationMinutes = entity.durationMinutes,
                registrationDeadline = entity.registrationDeadline
            ),
            status = HikeStatus.valueOf(entity.status)
        )

        val cancelledBy = entity.cancelledBy
        val reason = entity.cancellationReason

        if (cancelledBy != null && reason != null) {
            hike.cancellationDetails = CancellationDetails(
                cancelledBy,
                reason
            )
        }

        return hike
    }

    private fun toEntity(hike: Hike): HikeEntity {
        return HikeEntity(
            hikeId = hike.hikeId,
            organizerId = hike.organizerId,
            trailId = hike.trailId,
            title = hike.title,
            description = hike.description,
            capacity = hike.capacity,
            startDateTime = hike.schedule.startDateTime,
            durationMinutes = hike.schedule.durationMinutes,
            registrationDeadline = hike.schedule.registrationDeadline,
            status = hike.status.name,
            cancelledBy = hike.cancellationDetails?.cancelledBy,
            cancellationReason = hike.cancellationDetails?.reason
        )
    }
}