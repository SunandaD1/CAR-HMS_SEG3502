package CARS_HMS.classproject.domain.registration

interface RegistrationFacade {

    fun findRegistration(
        registrationId: String
    ): Registration?

    fun findConfirmedRegistrations(
        hikeId: String
    ): List<Registration>

    fun countConfirmed(hikeId: String): Int

    fun register(
        hikerId: String,
        hikeId: String,
        capacity: Int
    ): Registration

    fun cancelRegistration(
        registrationId: String
    )

    fun cancelAllRegistrations(
        hikeId: String
    ): List<Registration>

    fun findFirstWaitlisted(
        hikeId: String
    ): Registration?

    fun promoteRegistration(
        registrationId: String
    )
}