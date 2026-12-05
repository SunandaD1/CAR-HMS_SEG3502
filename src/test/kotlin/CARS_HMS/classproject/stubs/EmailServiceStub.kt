package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.application.services.EmailService
import CARS_HMS.classproject.domain.communication.ReminderMessage

class EmailServiceStub : EmailService {

    val sentMessages = mutableListOf<ReminderMessage>()
    val failingEmails = mutableSetOf<String>()

    override fun send(message: ReminderMessage): Boolean {
        if (message.recipientEmail in failingEmails) {
            return false
        }

        sentMessages.add(message)
        return true
    }
}
