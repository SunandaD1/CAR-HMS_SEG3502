package CARS_HMS.classproject.domain.registration

interface RegistrationRepository {

    fun findById(registrationId: String): Registration?

    fun findByHikeId(hikeId: String): List<Registration>

    fun findActiveRegistration(
        hikerId: String,
        hikeId: String
    ): Registration?

    fun countConfirmed(hikeId: String): Int

    fun findFirstWaitlisted(hikeId: String): Registration?

    fun save(registration: Registration)
    
    fun findByHikerId(hikerId: String): List<Registration>
    
}