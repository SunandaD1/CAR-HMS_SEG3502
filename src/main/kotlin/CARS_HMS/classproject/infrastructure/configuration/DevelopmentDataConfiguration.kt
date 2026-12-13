package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.infrastructure.persistence.entities.InvitationCodeEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaInvitationCodeRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

@Configuration
@Profile("dev", "docker")
class DevelopmentDataConfiguration {

    @Bean
    fun initializeDevelopmentData(
        invitations: JpaInvitationCodeRepository
    ): CommandLineRunner {
        return CommandLineRunner {

            val codes = listOf(
                "DEV-INVITE-001",
                "DEV-INVITE-002",
                "DEV-INVITE-003",
                "DEV-INVITE-004",
                "DEV-INVITE-005"
            )

            codes.forEach { code ->
                if (!invitations.existsById(code)) {
                    invitations.save(
                        InvitationCodeEntity(
                            code = code,
                            used = false
                        )
                    )
                }
            }
        }
    }
}
