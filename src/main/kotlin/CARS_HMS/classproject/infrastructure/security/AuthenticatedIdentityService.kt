package CARS_HMS.classproject.infrastructure.security

import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaUserCredentialRepository
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service

@Service
class AuthenticatedIdentityService(
    private val credentials: JpaUserCredentialRepository
) {

    fun getUserId(authentication: Authentication): String {

        val account = credentials.findByEmailIgnoreCase(
            authentication.name
        ) ?: throw AccessDeniedException("Account not found")

        return account.userId
    }
}
