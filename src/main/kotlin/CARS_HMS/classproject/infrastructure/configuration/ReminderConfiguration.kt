package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.usecases.SendHikeReminder
import CARS_HMS.classproject.application.usecases.implementation.SendHikeReminderImpl
import CARS_HMS.classproject.domain.registration.RegistrationRepository
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.domain.hikermanagement.HikerRepository
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository
import CARS_HMS.classproject.domain.communication.CommunicationFacade
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ReminderConfiguration {

    @Bean
    fun sendHikeReminder(
        registrationRepository: RegistrationRepository,
        hikeRepository: HikeRepository,
        hikerRepository: HikerRepository,
        trailRepository: TrailRepository,
        communicationFacade: CommunicationFacade,
        reminderHistory: CARS_HMS.classproject.application.services.ReminderHistory
    ): SendHikeReminder {

        return SendHikeReminderImpl(
            registrationRepository,
            hikeRepository,
            hikerRepository,
            trailRepository,
            communicationFacade,
            reminderHistory
        )
    }
}


