package CARS_HMS.classproject.application.services

import CARS_HMS.classproject.domain.communication.WeatherForecast
import java.time.LocalDate

interface WeatherService {
    fun getForecast(
        startingPoint: String,
        date: LocalDate
    ): WeatherForecast?
}
