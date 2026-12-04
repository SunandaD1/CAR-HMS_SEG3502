package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.UpdateHiker
import CARS_HMS.classproject.application.dtos.queries.AdminUpdateHikerRequest
import CARS_HMS.classproject.application.dtos.queries.UpdateHikerProfileRequest
import CARS_HMS.classproject.application.dtos.responses.HikerDto

class UpdateHikerImpl : UpdateHiker {
    override fun updateHikerProfile(request: UpdateHikerProfileRequest): HikerDto {
        TODO("UpdateHiker not implemented yet")
    }

    override fun updateHikerByAdministrator(request: AdminUpdateHikerRequest): HikerDto {
        TODO("UpdateHiker not implemented yet")
    }

}

