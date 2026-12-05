package seg3502.carhms.domain.hikers.entities

class InvitationCode(
    val code: String,
    var used: Boolean
) {
    fun markAsUsed() {
        used = true
    }
}
