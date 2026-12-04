package seg3502.carhms.domain.hikers.repositories

import seg3502.carhms.domain.hikers.entities.InvitationCode

// TODO point 6 : save et find(code) suffisent pour register, ajouter une recherche seulement si le diagramme en demande une
interface InvitationCodeRepository {
    fun save(invitationCode: InvitationCode): InvitationCode
    fun find(code: String): InvitationCode?
}
