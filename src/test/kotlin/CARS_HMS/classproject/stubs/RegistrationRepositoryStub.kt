package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.registration.*

class RegistrationRepositoryStub : RegistrationRepository {

    private val registrations = mutableListOf<Registration>()

    override fun findById(registrationId: String): Registration? {
        return registrations.find {
            it.registrationId == registrationId
        }
    }

    override fun findByHikeId(hikeId: String): List<Registration> {
        return registrations.filter { it.hikeId == hikeId }
    }

    override fun findActiveRegistration(
        hikerId: String,
        hikeId: String
    ): Registration? {
        return registrations.find {
            it.hikerId == hikerId &&
            it.hikeId == hikeId &&
            it.status != RegistrationStatus.CANCELLED
        }
    }

    override fun countConfirmed(hikeId: String): Int {
        return registrations.count {
            it.hikeId == hikeId &&
            it.status == RegistrationStatus.CONFIRMED
        }
    }

    override fun findFirstWaitlisted(hikeId: String): Registration? {
        return registrations.filter {
            it.hikeId == hikeId &&
            it.status == RegistrationStatus.WAITLISTED
        }.minByOrNull { it.registeredAt }
    }

    override fun save(registration: Registration) {
        registrations.removeAll {
            it.registrationId == registration.registrationId
        }
        registrations.add(registration)
    }

    fun clear() {
        registrations.clear()
    }
    
    override fun findByHikerId(
        hikerId: String
    ): List<Registration> {
        return registrations.filter {
            it.hikerId == hikerId
        }
    }
}