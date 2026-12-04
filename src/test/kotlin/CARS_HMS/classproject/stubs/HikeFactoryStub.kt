package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.hikemanagement.*
import java.util.UUID

class HikeFactoryStub : HikeFactory {

    override fun create(
        organizerId: String,
        trailId: String,
        title: String,
        description: String,
        capacity: Int,
        schedule: HikeSchedule
    ): Hike {
        return Hike(
            UUID.randomUUID().toString(),
            organizerId,
            trailId,
            title,
            description,
            capacity,
            schedule
        )
    }
}