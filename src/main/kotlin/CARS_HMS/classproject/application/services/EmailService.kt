package CARS_HMS.classproject.application.services

import CARS_HMS.classproject.domain.communication.ReminderMessage

interface EmailService {
    fun send(message: ReminderMessage): Boolean
}
