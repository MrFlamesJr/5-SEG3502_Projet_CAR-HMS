package seg3502.carhms.contracts.testStubs.repositories

import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.repositories.HikerRepository

class HikerRepositoryStub : HikerRepository {
    private val hikers: MutableMap<String, Hiker> = HashMap()

    override fun save(hiker: Hiker): Hiker {
        hikers[hiker.id] = hiker
        return hiker
    }

    override fun find(id: String): Hiker? = hikers[id]

    override fun findByEmail(email: String): Hiker? = hikers.values.firstOrNull {
        it.email.equals(email, ignoreCase = true)
    }

    override fun findAll(): List<Hiker> = hikers.values.toList()
}
