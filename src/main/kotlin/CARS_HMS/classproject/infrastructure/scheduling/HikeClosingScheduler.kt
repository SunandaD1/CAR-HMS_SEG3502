package CARS_HMS.classproject.infrastructure.scheduling

import CARS_HMS.classproject.application.dtos.queries.CloseHikesRequest
import CARS_HMS.classproject.application.usecases.CloseHike
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.slf4j.LoggerFactory
import java.time.LocalDateTime

@Component
class HikeClosingScheduler(
    private val closeHike: CloseHike
) {

    private val logger =
        LoggerFactory.getLogger(HikeClosingScheduler::class.java)

    @Scheduled(fixedDelay = 60000)
    fun closeExpiredHikes() {
        val count = closeHike.closeExpiredRegistrations(
            CloseHikesRequest(
                currentTime = LocalDateTime.now()
            )
        )

        if (count > 0) {
            logger.info("Automatically closed {} hikes", count)
        }
    }
}