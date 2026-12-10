package seg3502.carhms.domain.hikeregistration.facade

import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto

// TODO point 6 : une fonction par opération que les Impl appellent dans les diagrammes, comme AuctionFacade dans l'exemple
interface HikeRegistrationFacade {
    fun signUpForHike(signUpInfo: SignUpForHikeDto)
    fun cancelSignUp(cancelInfo: CancelSignUpDto)
}
