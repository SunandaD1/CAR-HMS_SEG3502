package CARS_HMS.classproject.application.services

interface CancellationNotificationService {

    fun notifyCancellation(
        hikerId: String,
        hikeId: String,
        reason: String
    )
}