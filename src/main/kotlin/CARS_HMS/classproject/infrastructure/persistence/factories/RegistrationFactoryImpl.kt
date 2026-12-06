package CARS_HMS.classproject.infrastructure.persistence.factories

import CARS_HMS.classproject.domain.registration.*
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.UUID

@Component
class RegistrationFactoryImpl : RegistrationFactory {

    override fun createConfirmed(
        hikerId: String,
        hikeId: String
    ): Registration {
        return Registration(
            registrationId = UUID.randomUUID().toString(),
            hikerId = hikerId,
            hikeId = hikeId,
            registeredAt = LocalDateTime.now(),
            status = RegistrationStatus.CONFIRMED
        )
    }

    override fun createWaitlisted(
        hikerId: String,
        hikeId: String
    ): Registration {
        return Registration(
            registrationId = UUID.randomUUID().toString(),
            hikerId = hikerId,
            hikeId = hikeId,
            registeredAt = LocalDateTime.now(),
            status = RegistrationStatus.WAITLISTED
        )
    }
}
