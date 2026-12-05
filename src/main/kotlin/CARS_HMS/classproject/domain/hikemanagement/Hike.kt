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
        require(cancelledBy.isNotBlank())
        require(reason.isNotBlank())
        check(status != HikeStatus.CANCELLED)
        check(schedule.startDateTime.isAfter(LocalDateTime.now()))

        cancellationDetails = CancellationDetails(
            cancelledBy,
            reason
        )

        status = HikeStatus.CANCELLED
    }

    fun close() {
        if (status == HikeStatus.OPEN || status == HikeStatus.FULL) {
            status = HikeStatus.CLOSED
        }
    }

    fun reopen() {
        check(status == HikeStatus.FULL)
        status = HikeStatus.OPEN
    }

    fun checkRegistrationDeadline(currentTime: LocalDateTime): Boolean {
        return !currentTime.isBefore(schedule.registrationDeadline)
    }
    
    fun markFull() {
    check(status == HikeStatus.OPEN)
    status = HikeStatus.FULL
    }
}