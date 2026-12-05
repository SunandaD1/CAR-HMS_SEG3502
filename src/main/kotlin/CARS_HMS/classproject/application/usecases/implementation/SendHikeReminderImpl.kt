package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.SendHikeReminder
import CARS_HMS.classproject.application.dtos.queries.SendHikeRemindersRequest
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.domain.hikermanagement.HikerRepository
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository
import CARS_HMS.classproject.domain.communication.CommunicationFacade

class SendHikeReminderImpl(
    private val registrationRepository: CARS_HMS.classproject.domain.registration.RegistrationRepository,
    private val hikeRepository: HikeRepository,
    private val hikerRepository: HikerRepository,
    private val trailRepository: TrailRepository,
    private val communicationFacade: CommunicationFacade
) : SendHikeReminder {

    override fun sendHikeReminders(request: SendHikeRemindersRequest): Int {
        TODO("SendHikeReminder not implemented yet")
    }
}

