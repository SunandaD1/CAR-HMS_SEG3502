package CARS_HMS.classproject.domain.hikermanagement

import CARS_HMS.classproject.application.dtos.queries.*
import CARS_HMS.classproject.application.services.DomainEventPublisher
import java.time.LocalDate

class HikerManagementFacade(
    private val hikerRepository: HikerRepository,
    private val invitationCodeRepository: InvitationCodeRepository,
    private val hikerFactory: HikerFactory,
    private val eventPublisher: DomainEventPublisher,
    private val isAdministrator: (String) -> Boolean
) {
    fun findHiker(hikerId: String): Hiker? {
        return hikerRepository.findById(hikerId)
    }

    fun registerHiker(request: RegisterHikerRequest): Hiker {
        val invitation = invitationCodeRepository.findByCode(request.invitationCode)
            ?: throw IllegalArgumentException("Invalid invitation code")

        require(!invitation.used) {
            "Invitation code already used"
        }

        require(hikerRepository.findByEmail(request.email) == null) {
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

        val hiker = hikerFactory.create(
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

        hikerRepository.save(hiker)

        invitation.used = true
        invitationCodeRepository.save(invitation)


        eventPublisher.publish(HikerRegistered(hiker.hikerId))
        eventPublisher.publish(InvitationCodeUsed(invitation.code))

        return hiker
    }

    fun updateProfile(request: UpdateHikerProfileRequest): Hiker {
        require(!request.actorId.isNullOrBlank()) {
            "Authentication required"
        }

        require(request.actorId == request.hikerId) {
            "Unauthorized profile update"
        }

        require(request.email == null) {
            "Email cannot be changed"
        }

        val hiker = hikerRepository.findById(request.hikerId)
            ?: throw IllegalArgumentException("Hiker not found")

        request.phone?.let {
            require(it.matches(Regex("[0-9]{10}"))) {
                "Invalid phone number"
            }
        }

        request.emergencyContactPhone?.let {
            require(it.matches(Regex("[0-9]{10}"))) {
                "Invalid emergency contact phone"
            }
        }

        val skill = request.skillLevel?.let {
            SkillLevel.valueOf(it.uppercase())
        }

        listOfNotNull(
            request.firstNames,
            request.lastName,
            request.address,
            request.emergencyContactName
        ).forEach {
            require(it.isNotBlank()) {
                "Information cannot be empty"
            }
        }

        request.firstNames?.let { hiker.firstNames = it }
        request.lastName?.let { hiker.lastName = it }
        request.phone?.let { hiker.phone = it }
        request.address?.let { hiker.address = it }
        skill?.let { hiker.skillLevel = it }

        hiker.emergencyContact = EmergencyContact(
            request.emergencyContactName
                ?: hiker.emergencyContact.name,
            request.emergencyContactPhone
                ?: hiker.emergencyContact.phone
        )

        hikerRepository.save(hiker)


        eventPublisher.publish(HikerProfileUpdated(hiker.hikerId))

        return hiker
    }

    fun updateByAdministrator(request: AdminUpdateHikerRequest): Hiker {
        require(isAdministrator(request.administratorId)) {
            "Administrator authorization required"
        }

        val hiker = hikerRepository.findById(request.hikerId)
            ?: throw IllegalArgumentException("Hiker not found")

        val status = request.membershipStatus?.let {
            MembershipStatus.valueOf(it.uppercase())
        }

        val hasCertification =
            request.certificateNumber != null ||
            request.certificationIssueDate != null ||
            request.certificationExpiryDate != null ||
            request.organizerLevel != null

        val certification = if (hasCertification) {

            val number = requireNotNull(request.certificateNumber)
            val issue = requireNotNull(request.certificationIssueDate)
            val expiry = requireNotNull(request.certificationExpiryDate)
            val level = requireNotNull(request.organizerLevel)

            require(number.isNotBlank()) {
                "Certificate number required"
            }

            require(!expiry.isBefore(issue)) {
                "Invalid certification dates"
            }

            Certification(
                number,
                issue,
                expiry,
                SkillLevel.valueOf(level.uppercase())
            )

        } else null

        status?.let { hiker.membershipStatus = it }
        certification?.let { hiker.certification = it }

        hikerRepository.save(hiker)


        status?.let {
            eventPublisher.publish(MembershipStatusChanged(hiker.hikerId, it))
        }

        certification?.let {
            eventPublisher.publish(CertificationAssigned(hiker.hikerId, it))
        }

        return hiker
    }
}


