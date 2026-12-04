package seg3502.carhms.domain.hikeregistration.factories

import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus

// TODO point 6 : ajuster les paramètres selon le diagramme de sign up
// signUpStatus : CONFIRMED s'il reste une place, sinon WAITLISTED
interface SignUpFactory {
    fun createSignUp(signUpInfo: SignUpForHikeDto, signUpStatus: SignUpStatus): SignUp
}
