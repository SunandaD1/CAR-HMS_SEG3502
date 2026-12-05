package CARS_HMS.classproject.application.services

interface RegistrationNotificationService {

    fun sendConfirmation(
        hikerId: String,
        hikeId: String
    )

    fun sendWaitingListPosition(
        hikerId: String,
        hikeId: String,
        position: Int
    )
}