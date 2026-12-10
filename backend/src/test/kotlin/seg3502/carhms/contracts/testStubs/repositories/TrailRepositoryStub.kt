package seg3502.carhms.contracts.testStubs.repositories

import seg3502.carhms.domain.trails.entities.Trail
import seg3502.carhms.domain.trails.repositories.TrailRepository

class TrailRepositoryStub : TrailRepository {
    private val trails: MutableMap<String, Trail> = HashMap()

    override fun save(trail: Trail): Trail {
        trails[trail.id] = trail
        return trail
    }

    override fun find(id: String): Trail? = trails[id]

    override fun findByName(name: String): Trail? = trails.values.firstOrNull {
        it.name.equals(name, ignoreCase = true)
    }
}
