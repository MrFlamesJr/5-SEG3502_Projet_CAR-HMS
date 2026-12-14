package seg3502.carhms.application.usecases

import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.SignUpDto

interface CancelSignUp {
    fun cancelSignUp(cancelInfo: CancelSignUpDto)
    fun getSignUps(hikerId: String): List<SignUpDto>
}
