package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.hikermanagement.*
import java.time.LocalDate

object TestHikers {

    fun create(
        id: String = "hiker-1",
        skill: SkillLevel = SkillLevel.INTERMEDIATE,
        membership: MembershipStatus = MembershipStatus.ACTIVE,
        certification: Certification? = null
    ): Hiker {

        return Hiker(
            hikerId = id,
            email = "$id@example.com",
            firstNames = "Test",
            lastName = "Hiker",
            phone = "6135550100",
            address = "Ottawa",
            birthDate = LocalDate.of(1995, 1, 1),
            emergencyContact = EmergencyContact(
                "Emergency Contact",
                "6135550101"
            ),
            skillLevel = skill,
            membershipStatus = membership,
            waiver = LiabilityWaiver(true),
            certification = certification
        )
    }
}