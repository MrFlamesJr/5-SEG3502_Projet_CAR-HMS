package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.application.usecases.SignUpForHike
import seg3502.carhms.domain.hikeregistration.facade.HikeRegistrationFacade

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
class SignUpForHikeImpl(
    private val hikeRegistrationFacade: HikeRegistrationFacade
) : SignUpForHike {
    override fun signUpForHike(signUpInfo: SignUpForHikeDto) {
        hikeRegistrationFacade.signUpForHike(signUpInfo)
    }
}
