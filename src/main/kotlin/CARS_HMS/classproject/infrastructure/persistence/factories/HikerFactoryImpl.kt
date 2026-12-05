package CARS_HMS.classproject.infrastructure.persistence.factories

import CARS_HMS.classproject.domain.hikermanagement.*
import java.time.LocalDate
import java.util.UUID
import org.springframework.stereotype.Component

@Component
class HikerFactoryImpl : HikerFactory {

    override fun create(
        email: String,
        firstNames: String,
        lastName: String,
        phone: String,
        address: String,
        birthDate: LocalDate,
        emergencyContact: EmergencyContact,
        skillLevel: SkillLevel,
        waiver: LiabilityWaiver
    ): Hiker {
        return Hiker(
            hikerId = UUID.randomUUID().toString(),
            email = email,
            firstNames = firstNames,
            lastName = lastName,
            phone = phone,
            address = address,
            birthDate = birthDate,
            emergencyContact = emergencyContact,
            skillLevel = skillLevel,
            membershipStatus = MembershipStatus.ACTIVE,
            waiver = waiver
        )
    }
}
