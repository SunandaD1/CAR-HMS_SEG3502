package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.UpdateHiker
import CARS_HMS.classproject.application.dtos.queries.*
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.domain.hikermanagement.*

class UpdateHikerImpl(
    private val repository: HikerRepository
) : UpdateHiker {

    override fun updateHikerProfile(
        request: UpdateHikerProfileRequest
    ): HikerDto {

        require(!request.actorId.isNullOrBlank()) {
            "Authentication required"
        }

        require(request.actorId == request.hikerId) {
            "Unauthorized profile update"
        }

        require(request.email == null) {
            "Email cannot be changed"
        }

        val hiker = repository.findById(request.hikerId)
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

        repository.save(hiker)

        return toDto(hiker)
    }

    override fun updateHikerByAdministrator(
        request: AdminUpdateHikerRequest
    ): HikerDto {

        require(request.administratorId == "ADMIN1") {
            "Administrator authorization required"
        }

        val hiker = repository.findById(request.hikerId)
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

        repository.save(hiker)

        return toDto(hiker)
    }

    private fun toDto(hiker: Hiker): HikerDto {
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
