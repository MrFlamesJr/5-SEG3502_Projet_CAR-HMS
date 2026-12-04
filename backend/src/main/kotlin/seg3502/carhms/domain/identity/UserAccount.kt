package seg3502.carhms.domain.identity

class UserAccount(
    val id: String,
    val email: String,
    val password: String,
    val role: Role
)
