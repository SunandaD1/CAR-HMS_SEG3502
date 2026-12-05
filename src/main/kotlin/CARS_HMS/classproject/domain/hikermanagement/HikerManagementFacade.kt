package CARS_HMS.classproject.domain.hikermanagement

import CARS_HMS.classproject.application.dtos.queries.*
import CARS_HMS.classproject.application.services.DomainEventPublisher

class HikerManagementFacade(
    private val hikerRepository: HikerRepository,
    private val invitationCodeRepository: InvitationCodeRepository,
    private val hikerFactory: HikerFactory,
    private val eventPublisher: DomainEventPublisher
) {
    fun findHiker(hikerId: String): Hiker? {
        return hikerRepository.findById(hikerId)
    }

    fun registerHiker(request: RegisterHikerRequest): Hiker {
        TODO("Register hiker")
    }

    fun updateProfile(request: UpdateHikerProfileRequest): Hiker {
        TODO("Update hiker profile")
    }

    fun updateByAdministrator(request: AdminUpdateHikerRequest): Hiker {
        TODO("Administrator update")
    }
}
