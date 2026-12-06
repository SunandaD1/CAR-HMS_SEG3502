package CARS_HMS.classproject.application.dtos.responses

data class TrailDto(
    val trailId: String,
    val name: String,
    val startingPoint: String,
    val difficulty: String,
    val hikingAllowed: Boolean,
    val openingDate: String,
    val closingDate: String
)