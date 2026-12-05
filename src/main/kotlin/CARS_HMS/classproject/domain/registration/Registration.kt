package CARS_HMS.classproject.domain.registration

import java.time.LocalDateTime

class Registration(
    val registrationId: String,
    val hikerId: String,
    val hikeId: String,
    val registeredAt: LocalDateTime,
    var status: RegistrationStatus
) {
    fun cancel() {
        check(status != RegistrationStatus.CANCELLED)
        status = RegistrationStatus.CANCELLED
    }

    fun confirm() {
        check(status == RegistrationStatus.WAITLISTED)
        status = RegistrationStatus.CONFIRMED
    }
}