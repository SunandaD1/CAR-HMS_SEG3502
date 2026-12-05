package CARS_HMS.classproject.infrastructure.persistence.entities

import jakarta.persistence.*

@Entity
@Table(name = "invitation_codes")
open class InvitationCodeEntity(
    @Id
    open var code: String = "",
    open var used: Boolean = false
)
