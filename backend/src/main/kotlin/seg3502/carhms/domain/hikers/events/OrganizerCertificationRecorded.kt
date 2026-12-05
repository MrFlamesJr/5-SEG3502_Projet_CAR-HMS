package seg3502.carhms.domain.hikers.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

// TODO point 6 : émis par update (certification)
// écrire class OrganizerCertificationRecorded(val id: UUID, val occurredOn: Date, val hikerId: String) : DomainEvent
// comme UserAccountUpdated dans l'exemple, renommer si le diagramme utilise un autre nom
data class OrganizerCertificationRecorded(
    val id: UUID,
    val occurredOn: Date,
    val hikerId: String
) : DomainEvent
