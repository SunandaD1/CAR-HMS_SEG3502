package CARS_HMS.classproject.infrastructure.persistence.repositories

import CARS_HMS.classproject.infrastructure.persistence.entities.UserCredentialEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JpaUserCredentialRepository :
    JpaRepository<UserCredentialEntity, String> {

    fun findByEmailIgnoreCase(email: String): UserCredentialEntity?
}
