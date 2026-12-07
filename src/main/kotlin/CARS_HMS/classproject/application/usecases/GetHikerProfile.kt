package CARS_HMS.classproject.application.usecases

import CARS_HMS.classproject.application.dtos.responses.HikerProfileDto
import CARS_HMS.classproject.application.dtos.responses.HikerDto

interface GetHikerProfile {

    fun getProfile(hikerId: String): HikerProfileDto

    fun getAllHikers(): List<HikerDto>
}
