package seg3502.carhms.domain.hikeregistration.events

import seg3502.carhms.domain.common.DomainEvent
import java.util.Date
import java.util.UUID

// TODO point 6 : émis par sign up
// écrire class SignUpCreated(val id: UUID, val occurredOn: Date, val signUpId: String, val hikerId: String, val hikeId: String) : DomainEvent
// comme NewBidCreated dans l'exemple, renommer si le diagramme utilise un autre nom
data class SignUpCreated(
    val id: UUID,
    val occurredOn: Date,
    val signUpId: String,
    val hikerId: String,
    val hikeId: String
) : DomainEvent
