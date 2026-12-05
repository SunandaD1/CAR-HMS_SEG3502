package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.CreateHike
import CARS_HMS.classproject.application.dtos.queries.CreateHikeRequest
import CARS_HMS.classproject.application.dtos.responses.HikeDto
import CARS_HMS.classproject.application.services.*
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.trailmanagement.*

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
        TODO("CreateHike not implemented yet")
    }
}