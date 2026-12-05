package CARS_HMS.classproject.application.services

interface CredentialService {

    fun createCredentials(
        userId: String,
        email: String,
        password: String
    )
}
