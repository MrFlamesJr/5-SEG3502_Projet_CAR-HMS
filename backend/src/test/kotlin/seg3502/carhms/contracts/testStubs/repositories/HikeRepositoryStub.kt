package seg3502.carhms.contracts.testStubs.repositories

import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository

class HikeRepositoryStub : HikeRepository {
    private val hikes: MutableMap<String, Hike> = HashMap()

    override fun save(hike: Hike): Hike {
        hikes[hike.id] = hike
        return hike
    }

    override fun find(id: String): Hike? = hikes[id]

    override fun findAll(): List<Hike> {
        TODO("point 6")
    }
}
