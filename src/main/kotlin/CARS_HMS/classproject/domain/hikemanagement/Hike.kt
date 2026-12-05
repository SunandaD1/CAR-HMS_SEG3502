package CARS_HMS.classproject.domain.hikemanagement

import java.time.LocalDateTime

class Hike(
    val hikeId: String,
    val organizerId: String,
    val trailId: String,
    val title: String,
    val description: String,
    val capacity: Int,
    val schedule: HikeSchedule,
    var status: HikeStatus = HikeStatus.OPEN
) {
    var cancellationDetails: CancellationDetails? = null

    fun cancel(cancelledBy: String, reason: String) {
        TODO()
    }

    fun close() {
        if (status == HikeStatus.OPEN || status == HikeStatus.FULL) {
            status = HikeStatus.CLOSED
        }
    }

    fun reopen() {
        TODO()
    }

    fun checkRegistrationDeadline(currentTime: LocalDateTime): Boolean {
        return !currentTime.isBefore(schedule.registrationDeadline)
    }
}