package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.CancelHike
import CARS_HMS.classproject.application.dtos.queries.CancelHikeRequest
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.application.services.CancellationNotificationService
import CARS_HMS.classproject.application.services.DomainEventPublisher

class CancelHikeImpl(
    private val hikeRepository: HikeRepository,
    private val registrationRepository: RegistrationRepository,
    private val notificationService: CancellationNotificationService,
    private val eventPublisher: DomainEventPublisher
) : CancelHike {

    override fun cancelHike(request: CancelHikeRequest) {

        require(request.cancelledBy.isNotBlank())
        require(request.reason.isNotBlank())

        val hike = hikeRepository.findById(request.hikeId)
            ?: throw IllegalArgumentException("Hike not found")

        require(request.cancelledBy == hike.organizerId) {
            "User is not authorized"
        }

        hike.cancel(request.cancelledBy, request.reason)
        hikeRepository.save(hike)

        eventPublisher.publish(
            HikeCancelled(
                hike.hikeId,
                request.cancelledBy,
                request.reason
            )
        )

        val registrations =
            registrationRepository.findByHikeId(hike.hikeId)

        for (registration in registrations) {

            if (registration.status != RegistrationStatus.CANCELLED) {

                registration.cancel()
                registrationRepository.save(registration)

                eventPublisher.publish(
                    RegistrationCancelled(
                        registration.registrationId,
                        registration.hikerId,
                        registration.hikeId
                    )
                )

                notificationService.notifyCancellation(
                    registration.hikerId,
                    hike.hikeId,
                    request.reason
                )
            }
        }
    }
}