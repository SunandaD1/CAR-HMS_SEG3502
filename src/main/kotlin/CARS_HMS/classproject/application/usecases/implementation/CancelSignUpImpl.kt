package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.CancelSignUp
import CARS_HMS.classproject.application.dtos.queries.CancelSignUpRequest
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.application.services.PromotionNotificationService
import CARS_HMS.classproject.application.services.DomainEventPublisher
import java.time.LocalDateTime

class CancelSignUpImpl(
    private val hikeRepository: HikeRepository,
    private val registrationRepository: RegistrationRepository,
    private val notificationService: PromotionNotificationService,
    private val eventPublisher: DomainEventPublisher
) : CancelSignUp {

    override fun cancelSignUp(request: CancelSignUpRequest) {

        require(request.hikerId.isNotBlank())

        val registration =
            registrationRepository.findById(request.registrationId)
                ?: throw IllegalArgumentException("Registration not found")

        require(registration.hikerId == request.hikerId) {
            "User is not authorized"
        }

        check(registration.status != RegistrationStatus.CANCELLED)

        val hike = hikeRepository.findById(registration.hikeId)
            ?: throw IllegalArgumentException("Hike not found")

        check(
            hike.status == HikeStatus.OPEN ||
            hike.status == HikeStatus.FULL
        )

        check(
            hike.schedule.registrationDeadline
                .isAfter(LocalDateTime.now())
        ) {
            "Registration deadline has passed"
        }

        val wasConfirmed =
            registration.status == RegistrationStatus.CONFIRMED

        registration.cancel()
        registrationRepository.save(registration)

        eventPublisher.publish(
            RegistrationCancelled(
                registration.registrationId,
                registration.hikerId,
                registration.hikeId
            )
        )

        if (wasConfirmed) {

            val nextRegistration =
                registrationRepository.findFirstWaitlisted(hike.hikeId)

            if (nextRegistration != null) {

                nextRegistration.confirm()
                registrationRepository.save(nextRegistration)

                eventPublisher.publish(
                    RegistrationPromoted(
                        nextRegistration.registrationId,
                        nextRegistration.hikerId,
                        hike.hikeId
                    )
                )

                notificationService.notifyPromotion(
                    nextRegistration.hikerId,
                    hike.hikeId
                )

            } else if (
                hike.status == HikeStatus.FULL &&
                registrationRepository.countConfirmed(hike.hikeId)
                    < hike.capacity
            ) {

                hike.reopen()
                hikeRepository.save(hike)

                eventPublisher.publish(
                    HikeReopened(hike.hikeId)
                )
            }
        }
    }
}