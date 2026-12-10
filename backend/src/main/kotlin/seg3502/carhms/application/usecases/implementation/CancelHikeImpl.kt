package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.usecases.CancelHike
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
class CancelHikeImpl(
    private val hikeManagementFacade: HikeManagementFacade
) : CancelHike {
    override fun cancelHike(cancelInfo: CancelHikeDto) {
        hikeManagementFacade.cancelHike(cancelInfo)
    }
}
