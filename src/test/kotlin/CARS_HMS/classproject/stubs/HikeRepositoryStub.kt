package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.hikemanagement.*

class HikeRepositoryStub : HikeRepository {

    private val hikes = mutableListOf<Hike>()

    override fun findAll(): List<Hike> {
        return hikes.toList()
    }

    override fun findById(hikeId: String): Hike? {
        return hikes.find { it.hikeId == hikeId }
    }

    override fun save(hike: Hike) {
        hikes.removeAll { it.hikeId == hike.hikeId }
        hikes.add(hike)
    }

    fun add(hike: Hike) {
        save(hike)
    }

    fun clear() {
        hikes.clear()
    }
}