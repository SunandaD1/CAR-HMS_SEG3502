package CARS_HMS.classproject.domain.hikermanagement

interface HikerRepository {
    fun findAll(): List<Hiker>
    fun findById(hikerId: String): Hiker?
    fun findByEmail(email: String): Hiker?
    fun save(hiker: Hiker)
}
