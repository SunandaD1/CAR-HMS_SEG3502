package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.CancelSignUp
import CARS_HMS.classproject.application.dtos.queries.CancelSignUpRequest
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.domain.registration.RegistrationRepository
import CARS_HMS.classproject.application.services.PromotionNotificationService

class CancelSignUpImpl(
    private val hikeRepository: HikeRepository,
    private val registrationRepository: RegistrationRepository,
    private val notificationService: PromotionNotificationService
) : CancelSignUp {

    override fun cancelSignUp(request: CancelSignUpRequest) {
        TODO("CancelSignUp not implemented yet")
    }
}