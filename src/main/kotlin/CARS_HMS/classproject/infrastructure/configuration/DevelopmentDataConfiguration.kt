package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.infrastructure.persistence.entities.InvitationCodeEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaInvitationCodeRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

@Configuration
@Profile("dev")
class DevelopmentDataConfiguration {

    @Bean
    fun initializeDevelopmentData(
        invitations: JpaInvitationCodeRepository
    ): CommandLineRunner {
        return CommandLineRunner {
            if (!invitations.existsById("DEV-INVITE-001")) {
                invitations.save(
                    InvitationCodeEntity(
                        code = "DEV-INVITE-001",
                        used = false
                    )
                )
            }
        }
    }
}
