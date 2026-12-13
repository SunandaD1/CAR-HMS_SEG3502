package CARS_HMS.classproject.infrastructure.services

import CARS_HMS.classproject.application.services.WeatherService
import CARS_HMS.classproject.domain.communication.WeatherForecast
import org.springframework.stereotype.Service
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.client.RestClient
import org.springframework.http.client.SimpleClientHttpRequestFactory
import java.time.LocalDate

@Service
class WeatherServiceImpl(@Value("\${app.weather.enabled:true}") private val weatherEnabled: Boolean = true) : WeatherService {

    private val client = RestClient.builder()
        .requestFactory(
            SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(3000)
                setReadTimeout(3000)
            }
        )
        .build()

    override fun getForecast(
        startingPoint: String,
        date: LocalDate
    ): WeatherForecast? {

        if (!weatherEnabled) return null

        return try {

            val geocoding = client.get()
                .uri(
                    "https://geocoding-api.open-meteo.com/v1/search?name={name}&count=5&countryCode=CA",
                    startingPoint
                )
                .retrieve()
                .body(Map::class.java)

            val results =
                geocoding?.get("results") as? List<*>
                    ?: return null

            val location =
                results.firstOrNull() as? Map<*, *>
                    ?: return null

            val latitude =
                location["latitude"] as? Number
                    ?: return null

            val longitude =
                location["longitude"] as? Number
                    ?: return null

            val response = client.get()
                .uri(
                    "https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&daily=rain_sum,snowfall_sum&timezone=auto&start_date={date}&end_date={date}",
                    latitude,
                    longitude,
                    date.toString(),
                    date.toString()
                )
                .retrieve()
                .body(Map::class.java)

            val daily =
                response?.get("daily") as? Map<*, *>
                    ?: return null

            val rain =
                (daily["rain_sum"] as? List<*>)
                    ?.firstOrNull() as? Number
                    ?: return null

            val snow =
                (daily["snowfall_sum"] as? List<*>)
                    ?.firstOrNull() as? Number
                    ?: return null

            WeatherForecast(
                rainExpected = rain.toDouble() > 0,
                snowExpected = snow.toDouble() > 0
            )

        } catch (exception: Exception) {
            null
        }
    }
}


