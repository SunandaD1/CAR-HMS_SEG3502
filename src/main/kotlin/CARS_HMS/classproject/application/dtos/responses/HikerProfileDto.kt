package CARS_HMS.classproject.application.dtos.responses

data class HikerProfileDto(
    val hikerId: String,
    val email: String,
    val firstNames: String,
    val lastName: String,
    val phone: String,
    val address: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val skillLevel: String,
    val membershipStatus: String,
    val isOrganizer: Boolean
)
