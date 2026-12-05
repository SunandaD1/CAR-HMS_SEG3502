package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.CloseHike
import CARS_HMS.classproject.application.dtos.queries.CloseHikesRequest
import CARS_HMS.classproject.application.services.DomainEventPublisher
import CARS_HMS.classproject.domain.hikemanagement.*

class CloseHikeImpl(
    private val hikeRepository: HikeRepository,
    private val eventPublisher: DomainEventPublisher
) : CloseHike {

    override fun closeExpiredRegistrations(
        request: CloseHikesRequest
    ): Int {

        var closedCount = 0

        for (hike in hikeRepository.findAll()) {

            if (
                (hike.status == HikeStatus.OPEN ||
                 hike.status == HikeStatus.FULL) &&
                hike.checkRegistrationDeadline(request.currentTime)
            ) {
                hike.close()
                hikeRepository.save(hike)

                eventPublisher.publish(
                    HikeClosed(hike.hikeId, request.currentTime)
                )

                closedCount++
            }
        }

        return closedCount
    }
}