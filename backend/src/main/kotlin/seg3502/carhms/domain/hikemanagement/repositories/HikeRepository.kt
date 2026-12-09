package seg3502.carhms.domain.hikemanagement.repositories

import seg3502.carhms.domain.hikemanagement.entities.Hike

interface HikeRepository {
    fun save(hike: Hike): Hike
    fun find(id: String): Hike?

    // browse hikes et browse hikes for hiker
    fun findAll(): List<Hike>
}
