package seg3502.carhms.domain.trails.facade.implementation

import seg3502.carhms.domain.trails.entities.Trail
import seg3502.carhms.domain.trails.facade.TrailFacade
import seg3502.carhms.domain.trails.repositories.TrailRepository

// TODO point 6 : implémenter les opérations de la façade
// repositories, factories, services et eventEmitter dont elle a besoin en private var dans le constructeur, comme AuctionFacadeImpl dans l'exemple
class TrailFacadeImpl(
    private val trailRepository: TrailRepository
) : TrailFacade {
    override fun findTrail(trailId: String): Trail? = trailRepository.find(trailId)

    override fun findTrailByName(name: String): Trail? = trailRepository.findByName(name)
}
