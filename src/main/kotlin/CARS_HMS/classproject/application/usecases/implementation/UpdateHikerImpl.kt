package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.UpdateHiker
import CARS_HMS.classproject.application.dtos.queries.*
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.domain.hikermanagement.*

class UpdateHikerImpl(
    private val facade: HikerManagementFacade
) : UpdateHiker {

    override fun updateHikerProfile(
        request: UpdateHikerProfileRequest
    ): HikerDto {
        return toDto(facade.updateProfile(request))
    }

    override fun updateHikerByAdministrator(
        request: AdminUpdateHikerRequest
    ): HikerDto {
        return toDto(facade.updateByAdministrator(request))
    }

    private fun toDto(hiker: Hiker): HikerDto {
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
