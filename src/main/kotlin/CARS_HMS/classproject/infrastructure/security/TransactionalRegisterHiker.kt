package CARS_HMS.classproject.infrastructure.security

import CARS_HMS.classproject.application.dtos.queries.RegisterHikerRequest
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.application.services.CredentialService
import CARS_HMS.classproject.application.usecases.RegisterHiker
import org.springframework.transaction.annotation.Transactional

open class TransactionalRegisterHiker(
    private val delegate: RegisterHiker,
    private val credentialService: CredentialService
) : RegisterHiker {

    @Transactional
    override fun registerHiker(
        request: RegisterHikerRequest
    ): HikerDto {

        val hiker = delegate.registerHiker(request)

        credentialService.createCredentials(
            hiker.hikerId,
            hiker.email,
            request.password
        )

        return hiker
    }
}
