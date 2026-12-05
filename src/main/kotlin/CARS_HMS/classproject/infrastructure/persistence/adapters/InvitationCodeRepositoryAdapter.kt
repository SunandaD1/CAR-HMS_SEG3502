package CARS_HMS.classproject.infrastructure.persistence.adapters

import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.infrastructure.persistence.entities.InvitationCodeEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaInvitationCodeRepository
import org.springframework.stereotype.Repository

@Repository
class InvitationCodeRepositoryAdapter(
    private val repository: JpaInvitationCodeRepository
) : InvitationCodeRepository {

    override fun findByCode(code: String): InvitationCode? {
        return java.util.Optional.ofNullable(repository.findForRegistration(code))
            .map { InvitationCode(it.code, it.used) }
            .orElse(null)
    }

    override fun save(invitationCode: InvitationCode) {
        repository.save(
            InvitationCodeEntity(
                code = invitationCode.code,
                used = invitationCode.used
            )
        )
    }
}

