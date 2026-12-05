package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.usecases.UpdateHiker
import CARS_HMS.classproject.application.usecases.implementation.UpdateHikerImpl
import CARS_HMS.classproject.application.dtos.queries.*
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.domain.hikermanagement.HikerManagementFacade
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.annotation.Transactional

@Configuration
class UpdateHikerConfiguration {

    @Bean
    fun updateHiker(
        facade: HikerManagementFacade
    ): UpdateHiker {
        return TransactionalUpdateHiker(UpdateHikerImpl(facade))
    }
}

open class TransactionalUpdateHiker(
    private val delegate: UpdateHiker
) : UpdateHiker {

    @Transactional
    override fun updateHikerProfile(
        request: UpdateHikerProfileRequest
    ): HikerDto {
        return delegate.updateHikerProfile(request)
    }

    @Transactional
    override fun updateHikerByAdministrator(
        request: AdminUpdateHikerRequest
    ): HikerDto {
        return delegate.updateHikerByAdministrator(request)
    }
}
