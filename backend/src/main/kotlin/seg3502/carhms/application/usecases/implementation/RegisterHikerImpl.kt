package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.application.usecases.RegisterHiker
import seg3502.carhms.domain.hikers.facade.HikerFacade

class RegisterHikerImpl(
    private val hikerFacade: HikerFacade
) : RegisterHiker {
    override fun registerHiker(hikerInfo: RegisterHikerDto): String =
        hikerFacade.registerHiker(hikerInfo)
}
