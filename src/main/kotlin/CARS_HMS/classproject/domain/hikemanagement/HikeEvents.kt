package CARS_HMS.classproject.domain.hikemanagement

import java.time.LocalDateTime

data class HikeCreated(
    val hikeId: String,
    val organizerId: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class HikeCancelled(
    val hikeId: String,
    val cancelledBy: String,
    val reason: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class HikeClosed(
    val hikeId: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class HikeFilled(
    val hikeId: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)

data class HikeReopened(
    val hikeId: String,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)