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
class HikeConfiguration {

    // CU01 - Browse Hikes
    @Bean
    fun browseHikes(
        hikeRepository: HikeRepository,
        registrationRepository: RegistrationRepository,
        trailRepository: TrailRepository,
        hikerRepository: HikerRepository
    ): BrowseHikes {
        return BrowseHikesImpl(
            hikeRepository,
            registrationRepository,
            trailRepository,
            hikerRepository
        )
    }

    // CU02 - Create Hike
    @Bean
    fun createHike(
        hikeRepository: HikeRepository,
        hikeFactory: HikeFactory,
        trailRepository: TrailRepository,
        hikerRepository: HikerRepository,
        trailService: TrailDataService,
        eventPublisher: DomainEventPublisher
    ): CreateHike {
        return CreateHikeImpl(
            hikeRepository,
            hikeFactory,
            trailRepository,
            hikerRepository,
            trailService,
            eventPublisher
        )
    }

    // CU03 - Cancel Hike
    @Bean
    fun cancelHike(
        hikeRepository: HikeRepository,
        registrationRepository: RegistrationRepository,
        notificationService: CancellationNotificationService,
        eventPublisher: DomainEventPublisher
    ): CancelHike {
        return CancelHikeImpl(
            hikeRepository,
            registrationRepository,
            notificationService,
            eventPublisher
        )
    }

    // CU04 - Close Hike
    @Bean
    fun closeHike(
        hikeRepository: HikeRepository,
        eventPublisher: DomainEventPublisher
    ): CloseHike {
        return CloseHikeImpl(
            hikeRepository,
            eventPublisher
        )
    }
}