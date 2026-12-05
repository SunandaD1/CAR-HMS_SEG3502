package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.RegisterHiker
import CARS_HMS.classproject.application.dtos.queries.RegisterHikerRequest
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.domain.hikermanagement.HikerManagementFacade

class RegisterHikerImpl(
    private val facade: HikerManagementFacade
) : RegisterHiker {

    override fun registerHiker(request: RegisterHikerRequest): HikerDto {
        val hiker = facade.registerHiker(request)

        return HikerDto(
            hiker.hikerId,
            hiker.email,
            hiker.firstNames + " " + hiker.lastName,
            hiker.skillLevel.name,
            hiker.membershipStatus.name,
            hiker.isOrganizer
        )
    }
}
