package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.domain.hikermanagement.*

class HikerRepositoryStub : HikerRepository {
    private val hikers = mutableMapOf<String, Hiker>()

    override fun findAll(): List<Hiker> {
        return hikers.values.toList()
    }

    override fun findById(hikerId: String): Hiker? {
        return hikers[hikerId]
    }

    override fun findByEmail(email: String): Hiker? {
        return hikers.values.find {
            it.email.equals(email, ignoreCase = true)
        }
    }

    override fun save(hiker: Hiker) {
        hikers[hiker.hikerId] = hiker
    }

    fun clear() {
        hikers.clear()
    }
}
