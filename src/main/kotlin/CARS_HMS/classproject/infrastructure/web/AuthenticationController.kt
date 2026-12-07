package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.infrastructure.security.AuthenticatedIdentityService
import org.springframework.security.core.Authentication
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthenticationController(
    private val identityService: AuthenticatedIdentityService
) {

    @GetMapping("/csrf")
    fun csrf(token: CsrfToken): CsrfToken {
        return token
    }

    @GetMapping("/me")
    fun currentUser(
        authentication: Authentication
    ): Map<String, Any> {
        return mapOf(
            "userId" to identityService.getUserId(authentication),
            "email" to authentication.name,
            "roles" to authentication.authorities.map {
                it.authority
            }
        )
    }
}
