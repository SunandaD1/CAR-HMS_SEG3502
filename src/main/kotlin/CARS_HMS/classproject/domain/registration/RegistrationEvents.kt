package CARS_HMS.classproject.domain.registration

import java.time.LocalDateTime

data class RegistrationConfirmed(
    val registrationId: String,
    val hikerId: String,
    val hikeId: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class RegistrationWaitlisted(
    val registrationId: String,
    val hikerId: String,
    val hikeId: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class RegistrationCancelled(
    val registrationId: String,
    val hikerId: String,
    val hikeId: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class RegistrationPromoted(
    val registrationId: String,
    val hikerId: String,
    val hikeId: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)