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
        TODO()
    }

    fun confirm() {
        TODO()
    }
}