package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.application.usecases.SignUpForHike
import seg3502.carhms.domain.hikeregistration.facade.HikeRegistrationFacade

class SignUpForHikeImpl(
    private val hikeRegistrationFacade: HikeRegistrationFacade
) : SignUpForHike {
    override fun signUpForHike(signUpInfo: SignUpForHikeDto) {
        hikeRegistrationFacade.signUpForHike(signUpInfo)
    }
}
