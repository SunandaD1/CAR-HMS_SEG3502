package CARS_HMS.classproject.infrastructure.persistence.repositories

import CARS_HMS.classproject.infrastructure.persistence.entities.RegistrationEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JpaRegistrationRepository :
    JpaRepository<RegistrationEntity, String> {

    fun findByHikeId(
        hikeId: String
    ): List<RegistrationEntity>

    fun findFirstByHikerIdAndHikeIdAndStatusNot(
        hikerId: String,
        hikeId: String,
        status: String
    ): RegistrationEntity?

    fun countByHikeIdAndStatus(
        hikeId: String,
        status: String
    ): Long

    fun findFirstByHikeIdAndStatusOrderByRegisteredAtAsc(
        hikeId: String,
        status: String
    ): RegistrationEntity?
        
    fun findByHikerId(hikerId: String): List<RegistrationEntity>
}
