package CARS_HMS.classproject.infrastructure.persistence.factories

import CARS_HMS.classproject.domain.hikemanagement.*
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class HikeFactoryImpl : HikeFactory {

    override fun create(
        organizerId: String,
        trailId: String,
        title: String,
        description: String,
        capacity: Int,
        schedule: HikeSchedule
    ): Hike {
        return Hike(
            hikeId = UUID.randomUUID().toString(),
            organizerId = organizerId,
            trailId = trailId,
            title = title,
            description = description,
            capacity = capacity,
            schedule = schedule
        )
    }
}