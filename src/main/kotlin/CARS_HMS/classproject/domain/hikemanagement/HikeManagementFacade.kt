package CARS_HMS.classproject.domain.hikemanagement

import java.time.LocalDateTime

interface HikeManagementFacade {

    fun findOpenHikes(): List<Hike>

    fun findHike(hikeId: String): Hike?

    fun createHike(
        organizerId: String,
        trailId: String,
        title: String,
        description: String,
        capacity: Int,
        schedule: HikeSchedule
    ): Hike

    fun cancelHike(
        hikeId: String,
        cancelledBy: String,
        reason: String
    )

    fun closeExpiredHikes(
        currentTime: LocalDateTime
    ): Int

    fun markHikeFull(hikeId: String)

    fun reopenHike(hikeId: String)
}