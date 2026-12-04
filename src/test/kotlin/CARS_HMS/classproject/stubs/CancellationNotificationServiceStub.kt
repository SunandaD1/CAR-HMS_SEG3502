package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.application.services.CancellationNotificationService

class CancellationNotificationServiceStub :
    CancellationNotificationService {

    data class Notification(
        val hikerId: String,
        val hikeId: String,
        val reason: String
    )

    val notifications = mutableListOf<Notification>()

    override fun notifyCancellation(
        hikerId: String,
        hikeId: String,
        reason: String
    ) {
        notifications.add(
            Notification(hikerId, hikeId, reason)
        )
    }
}