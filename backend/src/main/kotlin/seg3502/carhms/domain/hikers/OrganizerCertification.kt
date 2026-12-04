package seg3502.carhms.domain.hikers

import java.time.LocalDate

data class OrganizerCertification(
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expirationDate: LocalDate
)
