package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.application.services.RegistrationNotificationService

class RegistrationNotificationServiceStub :
    RegistrationNotificationService {

    val confirmedHikers = mutableListOf<String>()

    val waitingListPositions =
        mutableMapOf<String, Int>()

    override fun sendConfirmation(
        hikerId: String,
        hikeId: String
    ) {
        confirmedHikers.add(hikerId)
    }

    override fun sendWaitingListPosition(
        hikerId: String,
        hikeId: String,
        position: Int
    ) {
        waitingListPositions[hikerId] = position
    }
}