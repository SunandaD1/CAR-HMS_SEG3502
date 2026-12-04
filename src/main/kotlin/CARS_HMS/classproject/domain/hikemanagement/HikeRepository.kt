package CARS_HMS.classproject.domain.hikemanagement

import CARS_HMS.classproject.application.dtos.responses.HikeDto

interface HikeRepository {
    fun findAll(): List<HikeDto>
}