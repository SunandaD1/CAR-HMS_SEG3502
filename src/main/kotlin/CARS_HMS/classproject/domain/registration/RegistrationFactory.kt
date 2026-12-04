package CARS_HMS.classproject.domain.registration

interface RegistrationFactory {

    fun createConfirmed(
        hikerId: String,
        hikeId: String
    ): Registration

    fun createWaitlisted(
        hikerId: String,
        hikeId: String
    ): Registration
}