package seg3502.carhms.domain.hikeregistration.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

data class SignUpCancelled(val id: UUID, val occurredOn: Date, val signUpId: String) : DomainEvent
