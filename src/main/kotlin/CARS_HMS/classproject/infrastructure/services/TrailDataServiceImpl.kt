package CARS_HMS.classproject.infrastructure.services

import CARS_HMS.classproject.application.services.TrailDataService
import CARS_HMS.classproject.domain.trailmanagement.Trail
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository
import org.springframework.stereotype.Service

@Service
class TrailDataServiceImpl(
    private val trailRepository: TrailRepository
) : TrailDataService {

    override fun findTrail(trailId: String): Trail? {
        return trailRepository.findById(trailId)
    }
}