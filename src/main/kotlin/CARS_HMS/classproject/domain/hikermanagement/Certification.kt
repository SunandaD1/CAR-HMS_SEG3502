package CARS_HMS.classproject.domain.hikermanagement

import java.time.LocalDate

data class Certification(
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expiryDate: LocalDate,
    val organizerLevel: SkillLevel
)
