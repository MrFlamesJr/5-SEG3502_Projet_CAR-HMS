package seg3502.carhms.domain.hikeregistration

import java.time.LocalDateTime

class SignUp(
    val id: String,
    val hikerId: String,
    val hikeId: String,
    val signedUpAt: LocalDateTime,
    var signUpStatus: SignUpStatus
)
