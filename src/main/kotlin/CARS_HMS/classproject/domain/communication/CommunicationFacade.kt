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
        return try {
            weatherService.getForecast(startingPoint, date)
        } catch (e: Exception) {
            null
        }
    }

    fun sendReminder(
        hiker: Hiker,
        hike: Hike,
        trail: Trail,
        forecast: WeatherForecast?
    ): Boolean {

        val warning = if (forecast?.hasWeatherWarning() == true) {
            "Rain or snow is expected at the starting point."
        } else {
            null
        }

        val message = ReminderMessage(
            recipientEmail = hiker.email,
            date = hike.schedule.startDateTime.toLocalDate(),
            startTime = hike.schedule.startDateTime.toLocalTime(),
            trailName = trail.name,
            startingPoint = trail.startingPoint,
            weatherWarning = warning
        )

        val sent = try {
            emailService.send(message)
        } catch (e: Exception) {
            false
        }

        if (!sent) {
            logger.logFailure(hiker.email)
        }

        return sent
    }
}
