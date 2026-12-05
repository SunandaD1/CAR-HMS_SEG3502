package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.RegisterHiker
import CARS_HMS.classproject.application.dtos.queries.RegisterHikerRequest
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.domain.hikermanagement.*

class RegisterHikerImpl(
    private val repository: HikerRepository,
    private val invitations: InvitationCodeRepository,
    private val factory: HikerFactory
) : RegisterHiker {

    override fun registerHiker(request: RegisterHikerRequest): HikerDto {
        TODO("RegisterHiker not implemented yet")
    }
}
