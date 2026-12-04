package CARS_HMS.classproject.domain.hikemanagement

import CARS_HMS.classproject.application.dtos.responses.HikeDto

interface HikeRepository {
    
    fun findAll(): List<Hike>

    fun findById(hikeId: String): Hike?

    fun save(hike: Hike)
}