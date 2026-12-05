package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.SignUpForHike
import CARS_HMS.classproject.application.dtos.queries.SignUpForHikeRequest
import CARS_HMS.classproject.application.dtos.responses.RegistrationDto
import CARS_HMS.classproject.application.services.*
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.domain.trailmanagement.*
import java.time.LocalDateTime

class SignUpForHikeImpl(
    private val hikeRepository: HikeRepository,
    private val registrationRepository: RegistrationRepository,
    private val registrationFactory: RegistrationFactory,
    private val trailRepository: TrailRepository,
    private val hikerRepository: HikerRepository,
    private val notificationService: RegistrationNotificationService,
    private val eventPublisher: DomainEventPublisher
) : SignUpForHike {

    override fun signUp(
        request: SignUpForHikeRequest
    ): RegistrationDto {

        require(request.hikerId.isNotBlank())

        val hiker = hikerRepository.findById(request.hikerId)
            ?: throw IllegalArgumentException("Hiker not found")

        require(hiker.membershipStatus == MembershipStatus.ACTIVE) {
            "Membership is not active"
        }

        val hike = hikeRepository.findById(request.hikeId)
            ?: throw IllegalArgumentException("Hike not found")

        check(
            hike.status == HikeStatus.OPEN ||
            hike.status == HikeStatus.FULL
        ) {
            "Hike does not accept registrations"
        }

        check(
            hike.schedule.registrationDeadline
                .isAfter(LocalDateTime.now())
        ) {
            "Registration deadline has passed"
        }

        val trail = trailRepository.findById(hike.trailId)
            ?: throw IllegalArgumentException("Trail not found")

        require(
            trail.difficulty.ordinal <= hiker.skillLevel.ordinal + 1
        ) {
            "Hiker skill level is insufficient"
        }

        check(
            registrationRepository.findActiveRegistration(
                hiker.hikerId,
                hike.hikeId
            ) == null
        ) {
            "Hiker already has an active registration"
        }

        val confirmedCount =
            registrationRepository.countConfirmed(hike.hikeId)

        val registration: Registration

        if (
            hike.status == HikeStatus.OPEN &&
            confirmedCount < hike.capacity
        ) {

            registration = registrationFactory.createConfirmed(
                hiker.hikerId,
                hike.hikeId
            )

            registrationRepository.save(registration)

            eventPublisher.publish(
                RegistrationConfirmed(
                    registration.registrationId,
                    registration.hikerId,
                    registration.hikeId
                )
            )

            if (confirmedCount + 1 >= hike.capacity) {
                hike.markFull()
                hikeRepository.save(hike)

                eventPublisher.publish(
                    HikeFilled(hike.hikeId)
                )
            }

            notificationService.sendConfirmation(
                hiker.hikerId,
                hike.hikeId
            )

        } else {

            registration = registrationFactory.createWaitlisted(
                hiker.hikerId,
                hike.hikeId
            )

            registrationRepository.save(registration)

            eventPublisher.publish(
                RegistrationWaitlisted(
                    registration.registrationId,
                    registration.hikerId,
                    registration.hikeId
                )
            )

            val position = registrationRepository
                .findByHikeId(hike.hikeId)
                .count {
                    it.status == RegistrationStatus.WAITLISTED
                }

            notificationService.sendWaitingListPosition(
                hiker.hikerId,
                hike.hikeId,
                position
            )
        }

        return RegistrationDto(
            registrationId = registration.registrationId,
            hikerId = registration.hikerId,
            hikeId = registration.hikeId,
            registeredAt = registration.registeredAt,
            status = registration.status.name
        )
    }
}