package CARS_HMS.classproject.infrastructure.persistence.adapters

import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.infrastructure.persistence.entities.RegistrationEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaRegistrationRepository
import org.springframework.stereotype.Repository

@Repository
class RegistrationRepositoryAdapter(
    private val repository: JpaRegistrationRepository
) : RegistrationRepository {

    override fun findById(
        registrationId: String
    ): Registration? {
        return repository.findById(registrationId)
            .map { toDomain(it) }
            .orElse(null)
    }

    override fun findByHikeId(
        hikeId: String
    ): List<Registration> {
        return repository.findByHikeId(hikeId)
            .map { toDomain(it) }
    }

    override fun findActiveRegistration(
        hikerId: String,
        hikeId: String
    ): Registration? {
        return repository
            .findFirstByHikerIdAndHikeIdAndStatusNot(
                hikerId,
                hikeId,
                RegistrationStatus.CANCELLED.name
            )?.let { toDomain(it) }
    }

    override fun countConfirmed(hikeId: String): Int {
        return repository.countByHikeIdAndStatus(
            hikeId,
            RegistrationStatus.CONFIRMED.name
        ).toInt()
    }

    override fun findFirstWaitlisted(
        hikeId: String
    ): Registration? {
        return repository
            .findFirstByHikeIdAndStatusOrderByRegisteredAtAsc(
                hikeId,
                RegistrationStatus.WAITLISTED.name
            )?.let { toDomain(it) }
    }

    override fun save(registration: Registration) {
        repository.save(toEntity(registration))
    }

    private fun toDomain(
        entity: RegistrationEntity
    ): Registration {
        return Registration(
            registrationId = entity.registrationId,
            hikerId = entity.hikerId,
            hikeId = entity.hikeId,
            registeredAt = entity.registeredAt,
            status = RegistrationStatus.valueOf(entity.status)
        )
    }

    private fun toEntity(
        registration: Registration
    ): RegistrationEntity {
        return RegistrationEntity(
            registrationId = registration.registrationId,
            hikerId = registration.hikerId,
            hikeId = registration.hikeId,
            registeredAt = registration.registeredAt,
            status = registration.status.name
        )
    }
    
    override fun findByHikerId(
        hikerId: String
    ): List<Registration> {
        return repository.findByHikerId(hikerId)
            .map { toDomain(it) }
    }
}
