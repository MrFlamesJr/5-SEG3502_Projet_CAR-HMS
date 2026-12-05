package seg3502.carhms.domain.identity.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

// TODO point 6 : émis par register (compte créé)
// écrire class UserAccountCreated(val id: UUID, val occurredOn: Date, val userId: String) : DomainEvent
// comme UserAccountCreated dans l'exemple, renommer si le diagramme utilise un autre nom
data class UserAccountCreated(val id: UUID, val occurredOn: Date, val userId: String) : DomainEvent
