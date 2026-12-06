package CARS_HMS.classproject.infrastructure.persistence.repositories

import CARS_HMS.classproject.infrastructure.persistence.entities.HikeEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JpaHikeRepository : JpaRepository<HikeEntity, String>