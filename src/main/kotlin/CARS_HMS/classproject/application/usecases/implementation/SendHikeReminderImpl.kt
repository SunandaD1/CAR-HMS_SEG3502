package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.SendHikeReminder
import CARS_HMS.classproject.application.dtos.queries.SendHikeRemindersRequest
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.domain.hikemanagement.HikeStatus
import CARS_HMS.classproject.domain.hikermanagement.HikerRepository
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository
import CARS_HMS.classproject.domain.communication.CommunicationFacade
import CARS_HMS.classproject.domain.registration.RegistrationStatus

class SendHikeReminderImpl(
    private val registrationRepository: CARS_HMS.classproject.domain.registration.RegistrationRepository,
    private val hikeRepository: HikeRepository,
    private val hikerRepository: HikerRepository,
    private val trailRepository: TrailRepository,
    private val communicationFacade: CommunicationFacade,
    private val reminderHistory: CARS_HMS.classproject.application.services.ReminderHistory? = null
) : SendHikeReminder {

    @Synchronized
    override fun sendHikeReminders(
        request: SendHikeRemindersRequest
    ): Int {

        val tomorrow = request.currentTime
            .toLocalDate()
            .plusDays(1)

        var sentCount = 0

        val hikes = hikeRepository.findAll().filter {
            it.schedule.startDateTime.toLocalDate() == tomorrow &&
                it.status != HikeStatus.CANCELLED
        }

        for (hike in hikes) {

            val trail = trailRepository.findById(hike.trailId)
                ?: continue

            val registrations = registrationRepository
                .findByHikeId(hike.hikeId)
                .filter {
                    it.status == RegistrationStatus.CONFIRMED
                }

            if (registrations.isEmpty()) {
                continue
            }

            val forecast = communicationFacade.getWeatherForecast(
                trail.startingPoint,
                tomorrow
            )

            for (registration in registrations) {

                val hiker = hikerRepository
                    .findById(registration.hikerId)
                    ?: continue

                val reminderKey = "${hike.hikeId}:${hiker.hikerId}:$tomorrow"
                if (reminderHistory?.wasSent(reminderKey) == true) continue

                val sent = communicationFacade.sendReminder(
                    hiker,
                    hike,
                    trail,
                    forecast
                )

                if (sent) {
                    reminderHistory?.markSent(reminderKey)
                    sentCount++
                }
            }
        }

        return sentCount
    }
}

