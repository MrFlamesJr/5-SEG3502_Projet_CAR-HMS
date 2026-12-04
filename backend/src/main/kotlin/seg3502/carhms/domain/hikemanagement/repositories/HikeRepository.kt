package seg3502.carhms.domain.hikemanagement.repositories

import seg3502.carhms.domain.hikemanagement.entities.Hike

// TODO point 6 : renommer ou ajouter des recherches selon les diagrammes de séquence
interface HikeRepository {
    fun save(hike: Hike): Hike
    fun find(id: String): Hike?

    // browse hikes et browse hikes for hiker
    fun findAll(): List<Hike>
}
