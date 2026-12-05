package CARS_HMS.classproject.domain.hikermanagement

import java.time.LocalDate

class Hiker(
    val hikerId: String,
    val email: String,
    var firstNames: String,
    var lastName: String,
    var phone: String,
    var address: String,
    val birthDate: LocalDate,
    var emergencyContact: EmergencyContact,
    var skillLevel: SkillLevel,
    var membershipStatus: MembershipStatus,
    val waiver: LiabilityWaiver,
    var certification: Certification? = null
) {
    val isOrganizer: Boolean
        get() = certification != null
}
