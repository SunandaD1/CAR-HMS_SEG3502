package CARS_HMS.classproject.domain.trailmanagement

interface TrailRepository {

    fun findById(trailId: String): Trail?

    fun findAll(): List<Trail>
}