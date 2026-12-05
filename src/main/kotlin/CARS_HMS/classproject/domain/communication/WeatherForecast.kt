package CARS_HMS.classproject.domain.communication

data class WeatherForecast(
    val rainExpected: Boolean,
    val snowExpected: Boolean
) {
    fun hasWeatherWarning(): Boolean {
        return rainExpected || snowExpected
    }
}
