package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.application.dtos.queries.AdminUpdateHikerRequest
import CARS_HMS.classproject.application.dtos.queries.UpdateHikerProfileRequest
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.application.usecases.UpdateHiker
import CARS_HMS.classproject.infrastructure.security.AuthenticatedIdentityService
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
class HikerUpdateController(
    private val updateHiker: UpdateHiker,
    private val identityService: AuthenticatedIdentityService
) {

    @PatchMapping("/hikers/profile")
    fun updateProfile(
        @RequestBody request: UpdateHikerProfileRequest,
        authentication: Authentication
    ): HikerDto {

        val actorId = identityService.getUserId(authentication)

        if (request.hikerId != actorId) {
            throw AccessDeniedException(
                "Cannot update another hiker's profile"
            )
        }

        return updateHiker.updateHikerProfile(
            request.copy(actorId = actorId)
        )
    }

    @PatchMapping("/admin/hikers/{hikerId}")
    fun updateByAdministrator(
        @PathVariable hikerId: String,
        @RequestBody request: AdminUpdateHikerRequest,
        authentication: Authentication
    ): HikerDto {

        val administratorId =
            identityService.getUserId(authentication)

        return updateHiker.updateHikerByAdministrator(
            request.copy(
                administratorId = administratorId,
                hikerId = hikerId
            )
        )
    }
}
