package CARS_HMS.classproject.infrastructure.persistence.entities

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "hikes")
open class HikeEntity(
    @Id
    open var hikeId: String = "",
    open var organizerId: String = "",
    open var trailId: String = "",
    open var title: String = "",

    @Column(length = 4000)
    open var description: String = "",

    open var capacity: Int = 0,
    open var startDateTime: LocalDateTime = LocalDateTime.now(),
    open var durationMinutes: Int = 0,
    open var registrationDeadline: LocalDateTime = LocalDateTime.now(),
    open var status: String = "OPEN",
    open var cancelledBy: String? = null,
    open var cancellationReason: String? = null
)