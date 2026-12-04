package seg3502.carhms.domain.hikemanagement.events

import seg3502.carhms.domain.common.DomainEvent

// TODO point 6 : émis par create hike
// écrire class HikeCreated(val id: UUID, val occurredOn: Date, val hikeId: String) : DomainEvent
// comme NewAuctionAdded dans l'exemple, renommer si le diagramme utilise un autre nom
class HikeCreated : DomainEvent
