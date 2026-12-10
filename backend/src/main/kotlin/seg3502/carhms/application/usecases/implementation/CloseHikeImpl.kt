package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.usecases.CloseHike
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
class CloseHikeImpl(
    private val hikeManagementFacade: HikeManagementFacade
) : CloseHike {
    override fun closeHike(closeInfo: CloseHikeDto) {
        hikeManagementFacade.closeHike(closeInfo)
    }
}
