package CARS_HMS.classproject.infrastructure.persistence.adapters

import CARS_HMS.classproject.domain.trailmanagement.*
import CARS_HMS.classproject.infrastructure.persistence.entities.TrailEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaTrailRepository
import org.springframework.stereotype.Repository
import java.time.MonthDay

@Repository
class TrailRepositoryAdapter(
    private val repository: JpaTrailRepository
) : TrailRepository {

    override fun findById(trailId: String): Trail? {
        return repository.findById(trailId)
            .map { toDomain(it) }
            .orElse(null)
    }

    override fun findAll(): List<Trail> {
        return repository.findAll()
            .map { toDomain(it) }
    }

    private fun toDomain(entity: TrailEntity): Trail {
        return Trail(
            trailId = entity.trailId,
            name = entity.name,
            startingPoint = entity.startingPoint,
            difficulty = TrailDifficulty.valueOf(entity.difficulty),
            hikingAllowed = entity.hikingAllowed,
            openingSeason = OpeningSeason(
                MonthDay.parse(entity.openingDate),
                MonthDay.parse(entity.closingDate)
            )
        )
    }
}