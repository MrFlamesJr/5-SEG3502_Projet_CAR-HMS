package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.application.usecases.CreateHike
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade

class CreateHikeImpl(
    private val hikeManagementFacade: HikeManagementFacade
) : CreateHike {
    override fun createHike(hikeInfo: CreateHikeDto): String =
        hikeManagementFacade.createHike(hikeInfo)
}
