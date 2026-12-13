package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.usecases.RegisterHiker
import CARS_HMS.classproject.application.usecases.UpdateHiker
import CARS_HMS.classproject.application.dtos.queries.RegisterHikerRequest
import CARS_HMS.classproject.application.dtos.queries.AdminUpdateHikerRequest
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaUserCredentialRepository
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaInvitationCodeRepository
import CARS_HMS.classproject.infrastructure.persistence.entities.InvitationCodeEntity
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.core.annotation.Order
import java.time.LocalDate

@Configuration
@Profile("dev", "docker")
class DevelopmentAccountsConfiguration {

    @Bean
    @Order(100)
    fun initializeDemoAccounts(
        registerHiker: RegisterHiker,
        updateHiker: UpdateHiker,
        credentials: JpaUserCredentialRepository,
        invitations: JpaInvitationCodeRepository
    ): CommandLineRunner {

        return CommandLineRunner {

            fun createAccount(
                email: String,
                code: String,
                firstName: String,
                lastName: String,
                phone: String,
                skill: String
            ): String {

                val existing = credentials.findByEmailIgnoreCase(email)

                if (existing != null) {
                    return existing.userId
                }

                if (!invitations.existsById(code)) {
                    invitations.save(
                        InvitationCodeEntity(
                            code = code,
                            used = false
                        )
                    )
                }

                return registerHiker.registerHiker(
                    RegisterHikerRequest(
                        invitationCode = code,
                        email = email,
                        password = "Demo1234!",
                        firstNames = firstName,
                        lastName = lastName,
                        phone = phone,
                        address = "Ottawa, Ontario",
                        birthDate = LocalDate.of(2000, 5, 15),
                        emergencyContactName = "Demo Contact",
                        emergencyContactPhone = "6135550103",
                        skillLevel = skill,
                        waiverAccepted = true
                    )
                ).hikerId
            }

            val organizerId = createAccount(
                "organizer@example.com",
                "SEED-ORGANIZER",
                "Alex",
                "Martin",
                "6135550101",
                "ADVANCED"
            )

            updateHiker.updateHikerByAdministrator(
                AdminUpdateHikerRequest(
                    administratorId = "DEV-ADMIN",
                    hikerId = organizerId,
                    membershipStatus = "ACTIVE",
                    certificateNumber = "CERT-001",
                    certificationIssueDate = LocalDate.of(2026, 1, 1),
                    certificationExpiryDate = LocalDate.of(2030, 12, 31),
                    organizerLevel = "ADVANCED"
                )
            )

            createAccount(
                "hiker@example.com",
                "SEED-HIKER",
                "Camille",
                "Roy",
                "6135550102",
                "INTERMEDIATE"
            )
        }
    }
}
