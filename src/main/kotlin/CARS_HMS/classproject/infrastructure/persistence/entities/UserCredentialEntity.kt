package CARS_HMS.classproject.infrastructure.persistence.entities

import jakarta.persistence.*

@Entity
@Table(name = "user_credentials")
open class UserCredentialEntity(
    @Id
    open var userId: String = "",

    @Column(nullable = false, unique = true)
    open var email: String = "",

    @Column(nullable = false)
    open var passwordHash: String = "",

    @Column(nullable = false)
    open var role: String = "HIKER"
)
