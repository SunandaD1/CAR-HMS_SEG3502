package CARS_HMS.classproject.infrastructure.services

import CARS_HMS.classproject.application.services.ReminderHistory
import CARS_HMS.classproject.infrastructure.persistence.entities.SentReminderEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaSentReminderRepository
import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory

@Service
class ReminderHistoryImpl(
    private val repository: JpaSentReminderRepository
) : ReminderHistory {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun wasSent(key: String): Boolean {
        return repository.existsById(key)
    }

    override fun markSent(key: String) {
        repository.save(SentReminderEntity(key))
        logger.info("Hike reminder successfully sent")
    }
}
