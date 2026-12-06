package CARS_HMS.classproject.infrastructure.persistence.repositories

import CARS_HMS.classproject.infrastructure.persistence.entities.TrailEntity
import org.springframework.data.jpa.repository.JpaRepository

interface JpaTrailRepository : JpaRepository<TrailEntity, String>