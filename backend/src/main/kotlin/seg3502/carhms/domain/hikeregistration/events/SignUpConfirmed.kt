package seg3502.carhms.domain.hikeregistration.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

// TODO point 6 : émis par cancel sign up (1er en attente confirmé)
// écrire class SignUpConfirmed(val id: UUID, val occurredOn: Date, val signUpId: String) : DomainEvent
// comme NewBidCreated dans l'exemple, renommer si le diagramme utilise un autre nom
data class SignUpConfirmed(val id: UUID, val occurredOn: Date, val signUpId: String) : DomainEvent
