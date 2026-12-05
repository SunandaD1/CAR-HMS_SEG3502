package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.RegisterHiker
import CARS_HMS.classproject.application.dtos.queries.RegisterHikerRequest
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.domain.hikermanagement.*
import java.time.LocalDate

class RegisterHikerImpl(
    private val repository: HikerRepository,
    private val invitations: InvitationCodeRepository,
    private val factory: HikerFactory
) : RegisterHiker {

    override fun registerHiker(request: RegisterHikerRequest): HikerDto {

        val invitation = invitations.findByCode(request.invitationCode)
            ?: throw IllegalArgumentException("Invalid invitation code")

        require(!invitation.used) {
            "Invitation code already used"
        }

        require(repository.findByEmail(request.email) == null) {
            "Email already registered"
        }

        require(
            listOf(
                request.email,
                request.password,
                request.firstNames,
                request.lastName,
                request.phone,
                request.address,
                request.emergencyContactName,
                request.emergencyContactPhone
            ).all { it.isNotBlank() }
        ) {
            "Incomplete hiker information"
        }

        require(request.waiverAccepted) {
            "Waiver must be accepted"
        }

        val today = LocalDate.now()

        require(!request.birthDate.isAfter(today)) {
            "Invalid birth date"
        }

        val isMinor = request.birthDate.isAfter(today.minusYears(18))

        require(!isMinor || !request.guardianName.isNullOrBlank()) {
            "A legal guardian is required for minors"
        }

        val skill = SkillLevel.valueOf(request.skillLevel.uppercase())

        val hiker = factory.create(
            request.email,
            request.firstNames,
            request.lastName,
            request.phone,
            request.address,
            request.birthDate,
            EmergencyContact(
                request.emergencyContactName,
                request.emergencyContactPhone
            ),
            skill,
            LiabilityWaiver(
                request.waiverAccepted,
                request.guardianName
            )
        )

        repository.save(hiker)

        invitation.used = true
        invitations.save(invitation)

        return HikerDto(
            hiker.hikerId,
            hiker.email,
            hiker.firstNames + " " + hiker.lastName,
            hiker.skillLevel.name,
            hiker.membershipStatus.name,
            hiker.isOrganizer
        )
    }
}
