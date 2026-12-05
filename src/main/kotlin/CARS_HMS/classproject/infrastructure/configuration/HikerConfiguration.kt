package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.services.*
import CARS_HMS.classproject.application.usecases.RegisterHiker
import CARS_HMS.classproject.application.usecases.implementation.RegisterHikerImpl
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaUserCredentialRepository
import CARS_HMS.classproject.infrastructure.security.TransactionalRegisterHiker
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class HikerConfiguration {

    @Bean
    fun domainEventPublisher(
        publisher: ApplicationEventPublisher
    ): DomainEventPublisher {
        return object : DomainEventPublisher {
            override fun publish(event: Any) {
                publisher.publishEvent(event)
            }
        }
    }

    @Bean
    fun hikerManagementFacade(
        hikerRepository: HikerRepository,
        invitationCodeRepository: InvitationCodeRepository,
        hikerFactory: HikerFactory,
        eventPublisher: DomainEventPublisher,
        credentials: JpaUserCredentialRepository
    ): HikerManagementFacade {
        return HikerManagementFacade(
            hikerRepository,
            invitationCodeRepository,
            hikerFactory,
            eventPublisher,
            { id ->
                credentials.findById(id)
                    .map { it.role == "ADMIN" }
                    .orElse(false)
            }
        )
    }

    @Bean
    fun registerHiker(
        facade: HikerManagementFacade,
        credentialService: CredentialService
    ): RegisterHiker {
        return TransactionalRegisterHiker(
            RegisterHikerImpl(facade),
            credentialService
        )
    }
}
