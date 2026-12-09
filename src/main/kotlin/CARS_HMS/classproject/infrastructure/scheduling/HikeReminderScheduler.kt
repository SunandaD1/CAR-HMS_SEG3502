package CARS_HMS.classproject.infrastructure.scheduling

import CARS_HMS.classproject.application.dtos.queries.SendHikeRemindersRequest
import CARS_HMS.classproject.application.usecases.SendHikeReminder
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.slf4j.LoggerFactory
import java.time.LocalDateTime
import java.time.ZoneId

@Component
class HikeReminderScheduler(
    private val sendHikeReminder: SendHikeReminder
) {

    private val logger =
        LoggerFactory.getLogger(HikeReminderScheduler::class.java)

    @Scheduled(
        cron = "\${app.reminders.cron:0 0 9 * * *}",
        zone = "America/Toronto"
    )
    fun sendDailyReminders() {

        val count = sendHikeReminder.sendHikeReminders(
            SendHikeRemindersRequest(
                currentTime = LocalDateTime.now(
                    ZoneId.of("America/Toronto")
                )
            )
        )

        logger.info("Sent {} hike reminders", count)
    }
}
