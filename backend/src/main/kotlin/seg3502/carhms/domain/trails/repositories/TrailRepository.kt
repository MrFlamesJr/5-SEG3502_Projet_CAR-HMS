package seg3502.carhms.domain.trails.repositories

import seg3502.carhms.domain.trails.entities.Trail

// TODO point 6 : renommer ou ajouter des recherches selon les diagrammes de séquence
interface TrailRepository {
    fun save(trail: Trail): Trail
    fun find(id: String): Trail?

    // create hike et browse hikes donnent trailName, pas l'id
    fun findByName(name: String): Trail?
}
