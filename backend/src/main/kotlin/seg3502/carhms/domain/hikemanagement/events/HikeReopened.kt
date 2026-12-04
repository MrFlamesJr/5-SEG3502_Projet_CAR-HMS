package seg3502.carhms.domain.hikemanagement.events

import seg3502.carhms.domain.common.DomainEvent

// TODO point 6 : émis par cancel sign up (rando réouverte)
// écrire class HikeReopened(val id: UUID, val occurredOn: Date, val hikeId: String) : DomainEvent
// comme AuctionClosed dans l'exemple, renommer si le diagramme utilise un autre nom
class HikeReopened : DomainEvent
