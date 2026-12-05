package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.application.services.ReminderLogger

class ReminderLoggerStub : ReminderLogger {

    val failures = mutableListOf<String>()

    override fun logFailure(email: String) {
        failures.add(email)
    }
}
