package seg3502.carhms.contracts.testStubs.factories

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.factories.HikerFactory

// TODO point 6 : construire le Hiker comme AuctionFactoryStub dans l'exemple (id = UUID.randomUUID().toString())
class HikerFactoryStub : HikerFactory {
    override fun createHiker(hikerInfo: RegisterHikerDto, userId: String): Hiker {
        TODO("point 6")
    }
}
