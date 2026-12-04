package seg3502.carhms.domain.hikers.events

import seg3502.carhms.domain.common.DomainEvent

// TODO point 6 : émis par register
// écrire class HikerCreated(val id: UUID, val occurredOn: Date, val hikerId: String) : DomainEvent
// comme UserAccountCreated dans l'exemple, renommer si le diagramme utilise un autre nom
class HikerCreated : DomainEvent
