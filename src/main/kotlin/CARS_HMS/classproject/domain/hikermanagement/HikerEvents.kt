package CARS_HMS.classproject.domain.hikermanagement

data class HikerRegistered(val hikerId: String)

data class InvitationCodeUsed(val code: String)

data class HikerProfileUpdated(val hikerId: String)

data class MembershipStatusChanged(
    val hikerId: String,
    val status: MembershipStatus
)

data class CertificationAssigned(
    val hikerId: String,
    val certification: Certification
)
