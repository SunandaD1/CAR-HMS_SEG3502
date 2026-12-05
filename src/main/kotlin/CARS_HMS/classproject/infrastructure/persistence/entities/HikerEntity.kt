package CARS_HMS.classproject.infrastructure.persistence.entities

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "hikers")
open class HikerEntity(
    @Id
    open var hikerId: String = "",

    @Column(nullable = false, unique = true)
    open var email: String = "",

    open var firstNames: String = "",
    open var lastName: String = "",
    open var phone: String = "",
    open var address: String = "",
    open var birthDate: LocalDate = LocalDate.of(2000, 1, 1),
    open var emergencyContactName: String = "",
    open var emergencyContactPhone: String = "",
    open var skillLevel: String = "",
    open var membershipStatus: String = "",
    open var waiverAccepted: Boolean = false,
    open var guardianName: String? = null,
    open var certificateNumber: String? = null,
    open var certificationIssueDate: LocalDate? = null,
    open var certificationExpiryDate: LocalDate? = null,
    open var organizerLevel: String? = null
)
