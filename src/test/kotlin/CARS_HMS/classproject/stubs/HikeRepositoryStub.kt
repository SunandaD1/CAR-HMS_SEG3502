package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.application.dtos.responses.HikeDto

class HikeRepositoryStub : HikeRepository {

    private val hikes = mutableListOf<HikeDto>()

    override fun findAll(): List<HikeDto> {
        return hikes.toList()
    }

    fun add(hike: HikeDto) {
        hikes.add(hike)
    }

    fun clear() {
        hikes.clear()
    }
}