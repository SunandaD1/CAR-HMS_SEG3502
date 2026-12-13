package CARS_HMS.classproject.infrastructure.persistence.repositories

import CARS_HMS.classproject.infrastructure.persistence.entities.SentReminderEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JpaSentReminderRepository :
    JpaRepository<SentReminderEntity, String>
