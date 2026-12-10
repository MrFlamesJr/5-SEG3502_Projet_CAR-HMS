package seg3502.carhms.domain.trails.facade

import seg3502.carhms.domain.trails.entities.Trail

// TODO point 6 : une fonction par opération que les Impl appellent dans les diagrammes, comme AuctionFacade dans l'exemple
interface TrailFacade {
    fun findTrail(trailId: String): Trail?
    fun findTrailByName(name: String): Trail?
}
