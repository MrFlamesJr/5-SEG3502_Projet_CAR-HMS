package seg3502.carhms.adapters.factories

import org.springframework.stereotype.Component
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.factories.SignUpFactory
import java.time.LocalDateTime
import java.util.UUID

@Component
class SignUpDtoFactory : SignUpFactory {
    override fun createSignUp(signUpInfo: SignUpForHikeDto, signUpStatus: SignUpStatus): SignUp {
        return SignUp(
            id = UUID.randomUUID().toString(),
            hikerId = signUpInfo.hikerId,
            hikeId = signUpInfo.hikeId,
            signedUpAt = LocalDateTime.now(),
            signUpStatus = signUpStatus
        )
    }
}
