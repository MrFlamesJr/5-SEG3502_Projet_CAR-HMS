package seg3502.carhms.domain.hikers.repositories

import seg3502.carhms.domain.hikers.entities.InvitationCode

interface InvitationCodeRepository {
    fun save(invitationCode: InvitationCode): InvitationCode
    fun find(code: String): InvitationCode?
}
