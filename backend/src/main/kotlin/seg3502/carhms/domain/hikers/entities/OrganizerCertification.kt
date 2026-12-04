package seg3502.carhms.domain.hikers.entities

import java.time.LocalDate

data class OrganizerCertification(
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expirationDate: LocalDate
)
