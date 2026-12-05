package CARS_HMS.classproject.domain.communication

import CARS_HMS.classproject.application.services.*
import CARS_HMS.classproject.domain.hikemanagement.Hike
import CARS_HMS.classproject.domain.hikermanagement.Hiker
import CARS_HMS.classproject.domain.trailmanagement.Trail
import java.time.LocalDate

class CommunicationFacade(
    private val weatherService: WeatherService,
    private val emailService: EmailService,
    private val logger: ReminderLogger
) {
    fun getWeatherForecast(
        startingPoint: String,
        date: LocalDate
    ): WeatherForecast? {
        TODO("Get weather forecast")
    }

    fun sendReminder(
        hiker: Hiker,
        hike: Hike,
        trail: Trail,
        forecast: WeatherForecast?
    ): Boolean {
        TODO("Send hike reminder")
    }
}

