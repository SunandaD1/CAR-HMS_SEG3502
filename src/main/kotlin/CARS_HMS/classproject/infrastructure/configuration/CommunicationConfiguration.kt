package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.services.EmailService
import CARS_HMS.classproject.application.services.WeatherService
import CARS_HMS.classproject.application.services.ReminderLogger
import CARS_HMS.classproject.domain.communication.CommunicationFacade
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CommunicationConfiguration {

    @Bean
    fun communicationFacade(
        weatherService: WeatherService,
        emailService: EmailService,
        reminderLogger: ReminderLogger
    ): CommunicationFacade {
        return CommunicationFacade(
            weatherService,
            emailService,
            reminderLogger
        )
    }
}
