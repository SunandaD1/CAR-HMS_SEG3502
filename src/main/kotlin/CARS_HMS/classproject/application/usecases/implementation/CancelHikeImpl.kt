package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.CancelHike
import CARS_HMS.classproject.application.dtos.queries.CancelHikeRequest
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.domain.registration.RegistrationRepository
import CARS_HMS.classproject.application.services.CancellationNotificationService

class CancelHikeImpl(
    private val hikeRepository: HikeRepository,
    private val registrationRepository: RegistrationRepository,
    private val notificationService: CancellationNotificationService
) : CancelHike {

    override fun cancelHike(request: CancelHikeRequest) {
        TODO("CancelHike not implemented yet")
    }
}