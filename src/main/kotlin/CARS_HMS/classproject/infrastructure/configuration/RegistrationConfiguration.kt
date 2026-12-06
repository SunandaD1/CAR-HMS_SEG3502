package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.services.*
import CARS_HMS.classproject.application.usecases.*
import CARS_HMS.classproject.application.usecases.implementation.*
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.domain.trailmanagement.*
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RegistrationConfiguration {

    // CU05 - Sign Up for Hike
    @Bean
    fun signUpForHike(
        hikeRepository: HikeRepository,
        registrationRepository: RegistrationRepository,
        registrationFactory: RegistrationFactory,
        trailRepository: TrailRepository,
        hikerRepository: HikerRepository,
        notificationService: RegistrationNotificationService,
        eventPublisher: DomainEventPublisher
    ): SignUpForHike {
        return SignUpForHikeImpl(
            hikeRepository,
            registrationRepository,
            registrationFactory,
            trailRepository,
            hikerRepository,
            notificationService,
            eventPublisher
        )
    }

    // CU06 - Cancel Sign-Up
    @Bean
    fun cancelSignUp(
        hikeRepository: HikeRepository,
        registrationRepository: RegistrationRepository,
        notificationService: PromotionNotificationService,
        eventPublisher: DomainEventPublisher
    ): CancelSignUp {
        return CancelSignUpImpl(
            hikeRepository,
            registrationRepository,
            notificationService,
            eventPublisher
        )
    }

    @Bean
    fun listMyRegistrations(
        registrationRepository: RegistrationRepository
    ): ListMyRegistrations {

        return ListMyRegistrationsImpl(
            registrationRepository
        )
    }
}