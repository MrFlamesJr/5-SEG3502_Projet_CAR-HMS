package seg3502.carhms.domain.trails.repositories

import seg3502.carhms.domain.trails.entities.Trail

interface TrailRepository {
    fun save(trail: Trail): Trail
    fun find(id: String): Trail?

    // create hike et browse hikes donnent trailName, pas l'id
    fun findByName(name: String): Trail?
}
