package seg3502.carhms.domain.hikeregistration.facade

import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.SignUpDto
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto

interface HikeRegistrationFacade {
    fun signUpForHike(signUpInfo: SignUpForHikeDto)
    fun cancelSignUp(cancelInfo: CancelSignUpDto)
    fun getSignUps(hikerId: String): List<SignUpDto>
}
