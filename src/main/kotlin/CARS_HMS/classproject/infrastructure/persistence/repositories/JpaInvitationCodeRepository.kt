package CARS_HMS.classproject.infrastructure.persistence.repositories

import CARS_HMS.classproject.infrastructure.persistence.entities.InvitationCodeEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JpaInvitationCodeRepository :
    JpaRepository<InvitationCodeEntity, String>
