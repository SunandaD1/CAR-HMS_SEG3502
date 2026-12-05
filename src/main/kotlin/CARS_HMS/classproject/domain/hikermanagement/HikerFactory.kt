package CARS_HMS.classproject.domain.hikermanagement

import java.time.LocalDate

interface HikerFactory {
    fun create(
        email: String,
        firstNames: String,
        lastName: String,
        phone: String,
        address: String,
        birthDate: LocalDate,
        emergencyContact: EmergencyContact,
        skillLevel: SkillLevel,
        waiver: LiabilityWaiver
    ): Hiker
}
