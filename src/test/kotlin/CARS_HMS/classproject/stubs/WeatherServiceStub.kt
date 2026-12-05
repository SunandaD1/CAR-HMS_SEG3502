package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.application.services.WeatherService
import CARS_HMS.classproject.domain.communication.WeatherForecast
import java.time.LocalDate

class WeatherServiceStub : WeatherService {

    var forecast: WeatherForecast? =
        WeatherForecast(false, false)

    override fun getForecast(
        startingPoint: String,
        date: LocalDate
    ): WeatherForecast? {
        return forecast
    }
}
