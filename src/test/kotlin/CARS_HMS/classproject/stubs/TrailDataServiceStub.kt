package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.application.services.TrailDataService
import CARS_HMS.classproject.domain.trailmanagement.Trail

class TrailDataServiceStub : TrailDataService {

    private val trails = mutableListOf<Trail>()

    var available = true

    override fun findTrail(trailId: String): Trail? {

        if (!available) {
            throw IllegalStateException(
                "Trail data service unavailable"
            )
        }

        return trails.find {
            it.trailId == trailId
        }
    }

    fun add(trail: Trail) {
        trails.add(trail)
    }

    fun clear() {
        trails.clear()
        available = true
    }
}