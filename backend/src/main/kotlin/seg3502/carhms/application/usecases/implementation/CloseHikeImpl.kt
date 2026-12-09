package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.usecases.CloseHike
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade

class CloseHikeImpl(
    private val hikeManagementFacade: HikeManagementFacade
) : CloseHike {
    override fun closeHike(closeInfo: CloseHikeDto) {
        hikeManagementFacade.closeHike(closeInfo)
    }
}
