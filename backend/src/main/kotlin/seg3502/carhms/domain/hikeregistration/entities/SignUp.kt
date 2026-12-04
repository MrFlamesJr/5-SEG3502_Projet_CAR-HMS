package seg3502.carhms.domain.hikeregistration.entities

import java.time.LocalDateTime

// TODO point 6 : coder les méthodes, les renommer ou en ajouter selon les diagrammes de séquence
class SignUp(
    val id: String,
    val hikerId: String,
    val hikeId: String,
    val signedUpAt: LocalDateTime,
    var signUpStatus: SignUpStatus
) {
    // cancel sign up et cancel hike
    fun cancel() {
        TODO("point 6")
    }

    // cancel sign up : le premier en attente reçoit la place
    fun confirm() {
        TODO("point 6")
    }
}
