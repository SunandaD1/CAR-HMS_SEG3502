package CARS_HMS.classproject.infrastructure.services

import CARS_HMS.classproject.application.services.EmailService
import CARS_HMS.classproject.domain.communication.ReminderMessage
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import org.springframework.beans.factory.annotation.Value

@Service
class EmailServiceImpl(
    private val mailSender: JavaMailSender,
    @Value("\${app.mail.from:no-reply@example.com}")
    private val sender: String
) : EmailService {

    override fun send(message: ReminderMessage): Boolean {
        return try {
            val email = SimpleMailMessage()

            email.setFrom(sender)
            email.setTo(message.recipientEmail)
            email.setSubject("Cairn - Upcoming hike reminder")

            email.setText(
                buildString {
                    appendLine("Reminder: your hike is tomorrow.")
                    appendLine("Trail: ${message.trailName}")
                    appendLine("Date: ${message.date}")
                    appendLine("Time: ${message.startTime}")
                    appendLine("Meeting point: ${message.startingPoint}")

                    message.weatherWarning?.let {
                        appendLine("Weather warning: $it")
                    }
                }
            )

            mailSender.send(email)
            true
        } catch (exception: Exception) {
            false
        }
    }
}
