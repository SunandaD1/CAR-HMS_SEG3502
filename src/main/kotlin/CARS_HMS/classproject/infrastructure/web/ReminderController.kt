package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.application.dtos.queries.SendHikeRemindersRequest
import CARS_HMS.classproject.application.usecases.SendHikeReminder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime
import java.time.ZoneId

@RestController
@RequestMapping("/api/admin/reminders")
class ReminderController(
    private val sendHikeReminder: SendHikeReminder
) {

    @PostMapping("/run")
    fun runReminders(): Map<String, Int> {

        val count = sendHikeReminder.sendHikeReminders(
            SendHikeRemindersRequest(
                currentTime = LocalDateTime.now(
                    ZoneId.of("America/Toronto")
                )
            )
        )

        return mapOf("sentCount" to count)
    }
}
