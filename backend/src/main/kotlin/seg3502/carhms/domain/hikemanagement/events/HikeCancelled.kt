package seg3502.carhms.domain.hikemanagement.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

data class HikeCancelled(val id: UUID, val occurredOn: Date, val hikeId: String) : DomainEvent
