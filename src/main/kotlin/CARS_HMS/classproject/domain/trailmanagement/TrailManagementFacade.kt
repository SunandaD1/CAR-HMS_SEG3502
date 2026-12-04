package CARS_HMS.classproject.domain.trailmanagement

import java.time.LocalDate

interface TrailManagementFacade {

    fun findTrail(trailId: String): Trail?

    fun findAllTrails(): List<Trail>

    fun isTrailAvailable(
        trailId: String,
        date: LocalDate
    ): Boolean
}