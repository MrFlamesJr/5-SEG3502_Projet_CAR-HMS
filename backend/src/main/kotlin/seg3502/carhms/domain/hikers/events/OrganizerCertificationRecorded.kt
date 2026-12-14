package seg3502.carhms.domain.hikers.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

data class OrganizerCertificationRecorded(
    val id: UUID,
    val occurredOn: Date,
    val hikerId: String
) : DomainEvent
