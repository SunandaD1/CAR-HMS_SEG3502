package CARS_HMS.classproject.infrastructure.persistence.adapters

import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.infrastructure.persistence.entities.HikerEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaHikerRepository
import org.springframework.stereotype.Repository
import java.util.Locale

@Repository
class HikerRepositoryAdapter(
    private val repository: JpaHikerRepository
) : HikerRepository {

    override fun findAll(): List<Hiker> {
        return repository.findAll().map { toDomain(it) }
    }

    override fun findById(hikerId: String): Hiker? {
        return repository.findById(hikerId)
            .map { toDomain(it) }
            .orElse(null)
    }

    override fun findByEmail(email: String): Hiker? {
        return repository.findByEmailIgnoreCase(email.trim())
            ?.let { toDomain(it) }
    }

    override fun save(hiker: Hiker) {
        repository.save(toEntity(hiker))
    }

    private fun toEntity(hiker: Hiker): HikerEntity {
        return HikerEntity(
            hikerId = hiker.hikerId,
            email = hiker.email.trim().lowercase(Locale.ROOT),
            firstNames = hiker.firstNames,
            lastName = hiker.lastName,
            phone = hiker.phone,
            address = hiker.address,
            birthDate = hiker.birthDate,
            emergencyContactName = hiker.emergencyContact.name,
            emergencyContactPhone = hiker.emergencyContact.phone,
            skillLevel = hiker.skillLevel.name,
            membershipStatus = hiker.membershipStatus.name,
            waiverAccepted = hiker.waiver.accepted,
            guardianName = hiker.waiver.guardianName,
            certificateNumber = hiker.certification?.certificateNumber,
            certificationIssueDate = hiker.certification?.issueDate,
            certificationExpiryDate = hiker.certification?.expiryDate,
            organizerLevel = hiker.certification?.organizerLevel?.name
        )
    }

    private fun toDomain(entity: HikerEntity): Hiker {
        val certification = entity.certificateNumber?.let {
            Certification(
                certificateNumber = it,
                issueDate = requireNotNull(entity.certificationIssueDate),
                expiryDate = requireNotNull(entity.certificationExpiryDate),
                organizerLevel = SkillLevel.valueOf(
                    requireNotNull(entity.organizerLevel)
                )
            )
        }

        return Hiker(
            hikerId = entity.hikerId,
            email = entity.email,
            firstNames = entity.firstNames,
            lastName = entity.lastName,
            phone = entity.phone,
            address = entity.address,
            birthDate = entity.birthDate,
            emergencyContact = EmergencyContact(
                entity.emergencyContactName,
                entity.emergencyContactPhone
            ),
            skillLevel = SkillLevel.valueOf(entity.skillLevel),
            membershipStatus = MembershipStatus.valueOf(
                entity.membershipStatus
            ),
            waiver = LiabilityWaiver(
                entity.waiverAccepted,
                entity.guardianName
            ),
            certification = certification
        )
    }
}
