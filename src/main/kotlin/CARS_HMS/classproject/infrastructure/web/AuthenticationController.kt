package CARS_HMS.classproject.infrastructure.web

import org.springframework.security.core.Authentication
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthenticationController {

    @GetMapping("/csrf")
    fun csrf(token: CsrfToken): CsrfToken {
        return token
    }

    @GetMapping("/me")
    fun currentUser(
        authentication: Authentication
    ): Map<String, Any> {
        return mapOf(
            "email" to authentication.name,
            "roles" to authentication.authorities.map {
                it.authority
            }
        )
    }
}
