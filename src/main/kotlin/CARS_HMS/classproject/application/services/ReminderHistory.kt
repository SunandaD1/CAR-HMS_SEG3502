package CARS_HMS.classproject.application.services

interface ReminderHistory {
    fun wasSent(key: String): Boolean
    fun markSent(key: String)
}
