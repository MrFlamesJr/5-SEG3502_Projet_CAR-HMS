package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.application.usecases.CreateHike
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
class CreateHikeImpl(
    private val hikeManagementFacade: HikeManagementFacade
) : CreateHike {
    override fun createHike(hikeInfo: CreateHikeDto): String =
        hikeManagementFacade.createHike(hikeInfo)
}
