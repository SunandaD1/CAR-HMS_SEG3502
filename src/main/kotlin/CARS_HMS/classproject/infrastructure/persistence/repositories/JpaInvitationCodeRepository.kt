package CARS_HMS.classproject.infrastructure.persistence.repositories

import CARS_HMS.classproject.infrastructure.persistence.entities.InvitationCodeEntity
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface JpaInvitationCodeRepository :
    JpaRepository<InvitationCodeEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InvitationCodeEntity i where i.code = :code")
    fun findForRegistration(
        @Param("code") code: String
    ): InvitationCodeEntity?
}
