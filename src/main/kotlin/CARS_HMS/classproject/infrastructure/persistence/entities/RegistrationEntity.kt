package CARS_HMS.classproject.infrastructure.persistence.entities

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "registrations")
open class RegistrationEntity(
    @Id
    open var registrationId: String = "",
    open var hikerId: String = "",
    open var hikeId: String = "",
    open var registeredAt: LocalDateTime = LocalDateTime.now(),
    open var status: String = "CONFIRMED"
)
