package CARS_HMS.classproject.infrastructure.services

import CARS_HMS.classproject.application.services.ReminderLogger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class ReminderLoggerImpl : ReminderLogger {

    private val logger =
        LoggerFactory.getLogger(ReminderLoggerImpl::class.java)

    override fun logFailure(email: String) {
        logger.warn("A hike reminder could not be delivered")
    }
}
