package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.SignUpForHike
import CARS_HMS.classproject.application.dtos.queries.SignUpForHikeRequest
import CARS_HMS.classproject.application.dtos.responses.RegistrationDto
import CARS_HMS.classproject.application.services.*
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.domain.trailmanagement.*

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
        TODO("SignUpForHike not implemented yet")
    }
}