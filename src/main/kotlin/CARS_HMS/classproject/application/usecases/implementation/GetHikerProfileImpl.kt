package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.dtos.responses.HikerProfileDto
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.application.usecases.GetHikerProfile
import CARS_HMS.classproject.domain.hikermanagement.HikerRepository

class GetHikerProfileImpl(
    private val hikerRepository: HikerRepository
) : GetHikerProfile {

    override fun getProfile(hikerId: String): HikerProfileDto {

        val hiker = requireNotNull(
            hikerRepository.findById(hikerId)
        ) { "Hiker not found" }

        return HikerProfileDto(
            hiker.hikerId,
            hiker.email,
            hiker.firstNames,
            hiker.lastName,
            hiker.phone,
            hiker.address,
            hiker.emergencyContact.name,
            hiker.emergencyContact.phone,
            hiker.skillLevel.name,
            hiker.membershipStatus.name,
            hiker.isOrganizer
        )
    }

    override fun getAllHikers(): List<HikerDto> {

        return hikerRepository.findAll().map { hiker ->
            HikerDto(
                hiker.hikerId,
                hiker.email,
                "${hiker.firstNames} ${hiker.lastName}",
                hiker.skillLevel.name,
                hiker.membershipStatus.name,
                hiker.isOrganizer
            )
        }
    }
}
