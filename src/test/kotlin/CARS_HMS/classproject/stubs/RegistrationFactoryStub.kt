package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.registration.*
import java.time.LocalDateTime
import java.util.UUID

class RegistrationFactoryStub : RegistrationFactory {

    override fun createConfirmed(
        hikerId: String,
        hikeId: String
    ): Registration {
        return Registration(
            UUID.randomUUID().toString(),
            hikerId,
            hikeId,
            LocalDateTime.now(),
            RegistrationStatus.CONFIRMED
        )
    }

    override fun createWaitlisted(
        hikerId: String,
        hikeId: String
    ): Registration {
        return Registration(
            UUID.randomUUID().toString(),
            hikerId,
            hikeId,
            LocalDateTime.now(),
            RegistrationStatus.WAITLISTED
        )
    }
}