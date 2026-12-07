package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.application.dtos.responses.HikerProfileDto
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.application.usecases.GetHikerProfile
import CARS_HMS.classproject.infrastructure.security.AuthenticatedIdentityService
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
class HikerProfileController(
    private val getHikerProfile: GetHikerProfile,
    private val identityService: AuthenticatedIdentityService
) {

    @GetMapping("/hikers/profile")
    fun getProfile(
        authentication: Authentication
    ): HikerProfileDto {

        val hikerId = identityService.getUserId(authentication)

        return getHikerProfile.getProfile(hikerId)
    }

    @GetMapping("/admin/hikers")
    fun getAllHikers(): List<HikerDto> {
        return getHikerProfile.getAllHikers()
    }
}
