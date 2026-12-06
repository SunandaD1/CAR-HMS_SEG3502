package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.dtos.responses.TrailDto
import CARS_HMS.classproject.application.usecases.ListTrails
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository

class ListTrailsImpl(
    private val trailRepository: TrailRepository
) : ListTrails {

    override fun listTrails(): List<TrailDto> {
        return trailRepository.findAll()
            .filter { it.hikingAllowed }
            .sortedBy { it.name }
            .map { trail ->
                TrailDto(
                    trailId = trail.trailId,
                    name = trail.name,
                    startingPoint = trail.startingPoint,
                    difficulty = trail.difficulty.name,
                    hikingAllowed = trail.hikingAllowed,
                    openingDate = trail.openingSeason.openingDate.toString(),
                    closingDate = trail.openingSeason.closingDate.toString()
                )
            }
    }
}