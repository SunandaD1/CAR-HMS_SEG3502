package CARS_HMS.classproject.domain.trailmanagement

import java.time.LocalDate

class Trail(
    val trailId: String,
    val name: String,
    val startingPoint: String,
    val difficulty: TrailDifficulty,
    val hikingAllowed: Boolean,
    val openingSeason: OpeningSeason
) {
    fun isOpenOn(date: LocalDate): Boolean {
        return openingSeason.contains(date)
    }
}