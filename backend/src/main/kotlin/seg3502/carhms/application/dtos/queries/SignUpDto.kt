package seg3502.carhms.application.dtos.queries

import java.time.LocalDateTime

data class SignUpDto(
    val signUpId: String,
    val hikeId: String,
    val hikeTitle: String?,
    val signedUpAt: LocalDateTime,
    val signUpStatus: String
)
