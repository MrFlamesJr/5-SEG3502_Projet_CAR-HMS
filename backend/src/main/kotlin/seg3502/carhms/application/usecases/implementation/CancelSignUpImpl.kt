package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.usecases.CancelSignUp
import seg3502.carhms.domain.hikeregistration.facade.HikeRegistrationFacade

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
class CancelSignUpImpl(
    private val hikeRegistrationFacade: HikeRegistrationFacade
) : CancelSignUp {
    override fun cancelSignUp(cancelInfo: CancelSignUpDto) {
        hikeRegistrationFacade.cancelSignUp(cancelInfo)
    }
}
