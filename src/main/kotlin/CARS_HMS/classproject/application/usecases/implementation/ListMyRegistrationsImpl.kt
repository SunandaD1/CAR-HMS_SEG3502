package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.ListMyRegistrations
import CARS_HMS.classproject.application.dtos.responses.RegistrationDto
import CARS_HMS.classproject.domain.registration.*

class ListMyRegistrationsImpl(
    private val registrationRepository: RegistrationRepository
) : ListMyRegistrations {

    override fun listRegistrations(
        hikerId: String
    ): List<RegistrationDto> {

        return registrationRepository.findByHikerId(hikerId)
            .filter {
                it.status != RegistrationStatus.CANCELLED
            }
            .map {
                RegistrationDto(
                    registrationId = it.registrationId,
                    hikerId = it.hikerId,
                    hikeId = it.hikeId,
                    registeredAt = it.registeredAt,
                    status = it.status.name
                )
            }
    }
}