package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.trailmanagement.*

class TrailRepositoryStub : TrailRepository {

    private val trails = mutableListOf<Trail>()

    override fun findById(trailId: String): Trail? {
        return trails.find { it.trailId == trailId }
    }

    override fun findAll(): List<Trail> {
        return trails.toList()
    }

    fun add(trail: Trail) {
        trails.removeAll { it.trailId == trail.trailId }
        trails.add(trail)
    }

    fun clear() {
        trails.clear()
    }
}