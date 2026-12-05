package CARS_HMS.classproject.infrastructure.persistence.repositories

import CARS_HMS.classproject.infrastructure.persistence.entities.HikerEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JpaHikerRepository : JpaRepository<HikerEntity, String> {
    fun findByEmailIgnoreCase(email: String): HikerEntity?
}
