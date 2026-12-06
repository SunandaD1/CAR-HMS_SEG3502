package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.application.dtos.queries.*
import CARS_HMS.classproject.application.dtos.responses.RegistrationDto
import CARS_HMS.classproject.application.usecases.*
import CARS_HMS.classproject.infrastructure.security.AuthenticatedIdentityService
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
class RegistrationController(
    private val signUpForHike: SignUpForHike,
    private val cancelSignUp: CancelSignUp,
    private val listMyRegistrations: ListMyRegistrations,
    private val identityService: AuthenticatedIdentityService
) {

    // Retrieve current user's registrations
    @GetMapping("/registrations/me")
    fun myRegistrations(
        authentication: Authentication
    ): List<RegistrationDto> {

        val hikerId =
            identityService.getUserId(authentication)

        return listMyRegistrations.listRegistrations(hikerId)
    }

    // CU05 - Sign Up for Hike
    @PostMapping("/hikes/{hikeId}/registrations")
    fun signUp(
        @PathVariable hikeId: String,
        authentication: Authentication
    ): RegistrationDto {

        val hikerId =
            identityService.getUserId(authentication)

        return signUpForHike.signUp(
            SignUpForHikeRequest(
                hikerId = hikerId,
                hikeId = hikeId
            )
        )
    }

    // CU06 - Cancel Sign-Up
    @DeleteMapping("/registrations/{registrationId}")
    fun cancel(
        @PathVariable registrationId: String,
        authentication: Authentication
    ) {

        val hikerId =
            identityService.getUserId(authentication)

        cancelSignUp.cancelSignUp(
            CancelSignUpRequest(
                registrationId = registrationId,
                hikerId = hikerId
            )
        )
    }
}