package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.infrastructure.persistence.entities.UserCredentialEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaUserCredentialRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
@Profile("dev", "docker")
class DevelopmentAdminConfiguration {

    @Bean
    @org.springframework.core.annotation.Order(10)
    fun initializeDevelopmentAdmin(
        credentials: JpaUserCredentialRepository,
        encoder: PasswordEncoder
    ): CommandLineRunner {
        return CommandLineRunner {
            if (!credentials.existsById("DEV-ADMIN")) {
                credentials.save(
                    UserCredentialEntity(
                        userId = "DEV-ADMIN",
                        email = "admin@example.com",
                        passwordHash = requireNotNull(
                            encoder.encode("DevAdmin123!")
                        ),
                        role = "ADMIN"
                    )
                )
            }
        }
    }
}


