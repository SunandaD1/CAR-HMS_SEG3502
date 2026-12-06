package CARS_HMS.classproject.infrastructure.persistence.entities

import jakarta.persistence.*

@Entity
@Table(name = "trails")
open class TrailEntity(
    @Id
    open var trailId: String = "",
    open var name: String = "",
    open var startingPoint: String = "",
    open var difficulty: String = "",
    open var hikingAllowed: Boolean = true,
    open var openingDate: String = "",
    open var closingDate: String = ""
)