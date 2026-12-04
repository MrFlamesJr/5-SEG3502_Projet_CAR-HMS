package seg3502.carhms.domain.hikers.events

import seg3502.carhms.domain.common.DomainEvent

// TODO point 6 : émis par update (statut d'adhésion)
// écrire class MembershipStatusUpdated(val id: UUID, val occurredOn: Date, val hikerId: String) : DomainEvent
// comme UserAccountUpdated dans l'exemple, renommer si le diagramme utilise un autre nom
class MembershipStatusUpdated : DomainEvent
