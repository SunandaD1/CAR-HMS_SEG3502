package CARS_HMS.classproject.infrastructure.security

import CARS_HMS.classproject.application.services.CredentialService
import CARS_HMS.classproject.infrastructure.persistence.entities.UserCredentialEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaUserCredentialRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.util.Locale

@Service
class CredentialServiceImpl(
    private val repository: JpaUserCredentialRepository,
    private val passwordEncoder: PasswordEncoder
) : CredentialService {

    override fun createCredentials(
        userId: String,
        email: String,
        password: String
    ) {
        require(password.isNotBlank()) {
            "Password is required"
        }

        require(password.toByteArray(Charsets.UTF_8).size <= 72) {
            "Password exceeds supported length"
        }

        val normalizedEmail = email.trim().lowercase(Locale.ROOT)

        require(repository.findByEmailIgnoreCase(normalizedEmail) == null) {
            "Account already exists"
        }

        repository.save(
            UserCredentialEntity(
                userId = userId,
                email = normalizedEmail,
                passwordHash = requireNotNull(passwordEncoder.encode(password)),
                role = "HIKER"
            )
        )
    }
}

