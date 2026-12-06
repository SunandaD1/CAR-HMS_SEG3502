package CARS_HMS.classproject.application.usecases

import CARS_HMS.classproject.application.dtos.responses.RegistrationDto

interface ListMyRegistrations {

    fun listRegistrations(
        hikerId: String
    ): List<RegistrationDto>
}