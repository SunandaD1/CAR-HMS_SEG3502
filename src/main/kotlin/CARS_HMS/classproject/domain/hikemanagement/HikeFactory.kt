package CARS_HMS.classproject.domain.hikemanagement

interface HikeFactory {

    fun create(
        organizerId: String,
        trailId: String,
        title: String,
        description: String,
        capacity: Int,
        schedule: HikeSchedule
    ): Hike
}