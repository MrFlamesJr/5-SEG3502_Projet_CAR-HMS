package seg3502.carhms.domain.hikers.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

// TODO point 6 : émis par register
// écrire class InvitationCodeUsed(val id: UUID, val occurredOn: Date, val code: String, val hikerId: String) : DomainEvent
// comme UserCreditCardSet dans l'exemple, renommer si le diagramme utilise un autre nom
data class InvitationCodeUsed(
    val id: UUID,
    val occurredOn: Date,
    val code: String,
    val hikerId: String
) : DomainEvent
