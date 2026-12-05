package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.SendHikeReminder
import CARS_HMS.classproject.application.dtos.queries.SendHikeRemindersRequest
import CARS_HMS.classproject.application.services.*
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.domain.hikermanagement.HikerRepository
import CARS_HMS.classproject.domain.registration.RegistrationRepository
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository

class SendHikeReminderImpl(
    private val hikeRepository: HikeRepository,
    private val registrationRepository: RegistrationRepository,
    private val hikerRepository: HikerRepository,
    private val trailRepository: TrailRepository,
    private val weatherService: WeatherService,
    private val emailService: EmailService,
    private val reminderLogger: ReminderLogger
) : SendHikeReminder {

    override fun sendHikeReminders(
        request: SendHikeRemindersRequest
    ): Int {
        TODO("SendHikeReminder not implemented yet")
    }
}