package seg3502.carhms.domain.identity.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

data class UserAccountCreated(val id: UUID, val occurredOn: Date, val userId: String) : DomainEvent
