package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.SignUpDto
import seg3502.carhms.application.usecases.CancelSignUp
import seg3502.carhms.domain.hikeregistration.facade.HikeRegistrationFacade

class CancelSignUpImpl(
    private val hikeRegistrationFacade: HikeRegistrationFacade
) : CancelSignUp {
    override fun cancelSignUp(cancelInfo: CancelSignUpDto) {
        hikeRegistrationFacade.cancelSignUp(cancelInfo)
    }

    override fun getSignUps(hikerId: String): List<SignUpDto> = hikeRegistrationFacade.getSignUps(hikerId)
}
