package seg3502.carhms.domain.hikeregistration.entities

import java.time.LocalDateTime

class SignUp(
    val id: String,
    val hikerId: String,
    val hikeId: String,
    val signedUpAt: LocalDateTime,
    var signUpStatus: SignUpStatus
) {
    // cancel sign up et cancel hike
    fun cancel() {
        signUpStatus = SignUpStatus.CANCELLED
    }

    // cancel sign up : le premier en attente reçoit la place
    fun confirm() {
        signUpStatus = SignUpStatus.CONFIRMED
    }
}
