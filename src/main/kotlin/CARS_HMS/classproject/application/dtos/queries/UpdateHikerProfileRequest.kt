package CARS_HMS.classproject.application.dtos.queries

data class UpdateHikerProfileRequest(
    val hikerId: String,
    val firstNames: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val skillLevel: String? = null,
    val actorId: String? = null,
    val email: String? = null
)
