package seg3502.carhms.contracts.testStubs.factories

import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.factories.HikeFactory
import seg3502.carhms.domain.trails.entities.Difficulty

// TODO point 6 : construire le Hike comme AuctionFactoryStub dans l'exemple (id = UUID.randomUUID().toString())
class HikeFactoryStub : HikeFactory {
    override fun createHike(hikeInfo: CreateHikeDto, trailId: String, difficulty: Difficulty): Hike {
        TODO("point 6")
    }
}
