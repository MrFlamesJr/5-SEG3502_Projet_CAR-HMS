package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.usecases.CancelHike
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade

class CancelHikeImpl(
    private val hikeManagementFacade: HikeManagementFacade
) : CancelHike {
    override fun cancelHike(cancelInfo: CancelHikeDto) {
        hikeManagementFacade.cancelHike(cancelInfo)
    }
}
