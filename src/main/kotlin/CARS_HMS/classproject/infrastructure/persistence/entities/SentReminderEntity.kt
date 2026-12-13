package CARS_HMS.classproject.infrastructure.persistence.entities

import jakarta.persistence.*

@Entity
@Table(name = "sent_reminders")
open class SentReminderEntity(
    @Id
    open var reminderKey: String = ""
)
